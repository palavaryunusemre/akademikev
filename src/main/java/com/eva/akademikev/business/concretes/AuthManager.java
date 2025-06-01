package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.AuthService;
import com.eva.akademikev.config.PasswordEncoderConfig;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.UserType;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.services.concretes.FileStorageService;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.UserResponseDto;
import com.eva.akademikev.services.concretes.JwtService;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import com.eva.akademikev.enums.Roles;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.eva.akademikev.config.CacheConstants.*;
import static com.eva.akademikev.config.RestApis.*;

import java.io.IOException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthManager implements AuthService {
    private final UserDao userDao;
    private final TeacherLessonDao teacherLessonDao;
    private final LessonExamDao lessonExamDao;
    private final PasswordEncoderConfig passwordEncoderConfig;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final GoogleIdTokenVerifier googleIdTokenVerifier;
    private final EmailService emailService;
    private final RePasswordDao rePasswordDao;
    private final ReferenceCodeDao referenceCodeDao;
    private final ClassesDao classesDao;
    private final FileStorageService fileStorageService;
    private final TeacherRecourseDao teacherRecourseDao;
    private final TokenDao tokenDao;
    @Value("${spring.application.base-url}")
    private String baseUrl;
    @Override
    @CacheEvict(value = STUDENTS, allEntries = true)
    public Result signIn(SignInRequest signInRequest) {
        try {
            ReferenceCode referenceCode = null;
            if(!signInRequest.getReferenceCode().isEmpty() && !signInRequest.getReferenceCode().isBlank()) {
                ReferenceCode code = referenceCodeDao.control(signInRequest.getReferenceCode());
                if(code == null) {
                    return new Result(false,5005,"Geçersiz referans kodu");
                }
                referenceCode = code;
            }
            String token = UUID.randomUUID().toString();
            User user = new User();
            user.setEmail(signInRequest.getEmail().trim());
            user.setRole(Roles.STUDENT);
            user.setRecommendedExamId(1);
            user.setFirstName(signInRequest.getFirstName().trim());
            user.setLastName(signInRequest.getLastName().trim().toUpperCase());
            user.setPassword(passwordEncoderConfig.passwordEncoder().encode(signInRequest.getPassword().trim()));
            user.setVerificationToken(token);
            user.setUserType(UserType.PREMIUM);
            user.setEmailVerified(false);
            user.setAddress(signInRequest.getAddress());
            user.setPhoneNumber(signInRequest.getPhoneNumber());
            user.setReferenceCode(referenceCode);
            String verificationUrl = baseUrl + AUTH + VERIFY_EMAIL + "?token=" + token;
            String userName = user.getFirstName() + " " + user.getLastName();
            emailService.sendVerificationEmail(user.getEmail(), userName, verificationUrl);
            userDao.save(user);
            return new Result(true, 200, "Kayıt başarılı. Güvenlik nedeniyle kimliğinizi doğrulamamız gerekiyor. Kayıtlı e-posta adresinize benzersiz bir link gönderildi. Lütfen gelen kutunuzu kontrol edin, linke tıklayın ve akademikev eğitim dünyasına sizde katılın. Bu ek adım, hesabınızın güvende kalmasını sağlar. E-postayı gelen kutunuzda göremiyorsanız lütfen spam veya önemsiz klasörünüzü kontrol edin.");
        } catch (Exception e) {
            return new Result(false, 5000, "Kayıt başarısız. Email gönderilemedi. " + e.getMessage());
        }
    }
    @Override
    public DataResult<String> logIn(LogInRequest logInRequest) {
        Optional<User> users = userDao.findByEmail(logInRequest.getEmail());
        return users
                .map(user -> authenticateAndGenerateToken(user, logInRequest))
                .orElse(new DataResult<>(false, "Kullanıcı bulunamadı"));
    }
    @Override
    public Result<?> validateToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return new Result<>(false, 401);
        }

        String token = authorizationHeader.substring(7);
        String email = jwtService.findEmail(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        if (email != null && jwtService.tokenControl(token, userDetails)) {
            if (isTeacherWithPendingVerification(userDao.findByEmail(email).get())) {
                return new DataResult<>(false, "Öğretmen hesabınız henüz doğrulanmadı!");
            }
            return new Result<>(true, 200);
        } else {
            return new Result<>(false, 403);
        }
    }
    @Override
    public Result<?> createAdmin(SignInRequest signInRequest) {
        User user = new User();
        user.setEmail(signInRequest.getEmail().trim());
        user.setRole(Roles.ADMIN);
        user.setRecommendedExamId(1);
        user.setFirstName(signInRequest.getFirstName().trim());
        user.setLastName(signInRequest.getLastName().trim().toUpperCase());
        user.setPassword(passwordEncoderConfig.passwordEncoder().encode(signInRequest.getPassword().trim()));
        userDao.save(user);
        return new Result<>(true, 200);
    }
    @SneakyThrows
    @Override
    public DataResult<?> processOAuthPostLogin(String idToken) {
        GoogleIdToken tokenInfo = googleIdTokenVerifier.verify(idToken);
        if (tokenInfo != null) {
            GoogleIdToken.Payload payload = tokenInfo.getPayload();

            String email = payload.getEmail();
            String googleId = payload.getSubject();
            String firstName = (String) payload.get("given_name");
            String lastName = (String) payload.get("family_name");
            String pictureUrl = (String) payload.get("picture");
            String password = UUID.randomUUID().toString().replace("-", "");

            Optional<User> userOptional = userDao.findByEmail(email);
            User user = userOptional.orElseGet(() -> {
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setFirstName(firstName);
                newUser.setLastName(lastName);
                newUser.setPictureUrl(pictureUrl);
                newUser.setGoogleId(googleId);
                newUser.setRole(Roles.STUDENT);
                newUser.setPassword(passwordEncoderConfig.passwordEncoder().encode(password));
                newUser.setEmailVerified(true);
                return userDao.save(newUser);
            });

            if (isTeacherWithPendingVerification(user)) {
                return new DataResult<>(false, "Öğretmen hesabınız henüz doğrulanmadı!");
            }

            UserResponseDto userDto = createUserDto(user, email);
            String token = jwtService.generateToken(userDto);
            return new DataResult<>(token, true, 200);
        }
        return new DataResult<>(false, "Invalid ID token");
    }
    @Override
    @Transactional
    public Result<String> passwordReset(EmailRequest request) {
        Optional<User> user = userDao.findByEmail(request.getEmail());

        if (user.isEmpty()) {
            return new Result<>(false, 5005, "Bu email adresine ait kullanıcı bulunamadı!");
        }

        User existingUser = user.get();
        if (existingUser.getGoogleId() != null) {
            return new Result<>(false, 5005, "Lütfen diğer oturum açma yöntemlerini deneyiniz!");
        }

        // Önceki kodları geçersiz kıl
        rePasswordDao.deleteAllByUsers(existingUser);

        SecureRandom secureRandom = new SecureRandom();
        String code = String.valueOf(100000 + secureRandom.nextInt(900000));

        // 5 dakika geçerlilik süresi ekle
        Date expiryDate = new Date(System.currentTimeMillis() + (5 * 60 * 1000));

        RePassword rePassword = RePassword.builder()
                .code(code)
                .users(existingUser)
                .expiryDate(expiryDate)
                .build();

        rePasswordDao.save(rePassword);

        String userName = existingUser.getFirstName() + " " + existingUser.getLastName();
        emailService.sendPasswordResetEmail(request.getEmail(), userName, code);

        return new Result<>(true, 200);
    }
    @Override
    @Transactional
    public Result<String> newPassword(NewPasswordRequest request) {
        Optional<User> user = userDao.findByEmail(request.getEmail());
        if (user.isEmpty()) {
            return new Result<>(false, 5005, "Geçersiz istek!");
        }

        Optional<RePassword> resetPassword = rePasswordDao.findByUsersAndCode(user.get(), request.getCode());
        if (resetPassword.isEmpty()) {
            return new Result<>(false, 5005, "Geçersiz kod!");
        }

        RePassword rePassword = resetPassword.get();
        Date now = new Date();

        if (now.after(rePassword.getExpiryDate())) {
            rePasswordDao.delete(rePassword);  // Süresi geçmiş kodu sil
            return new Result<>(false, 5005, "Kodun süresi dolmuş. Lütfen yeni kod talep edin.");
        }

        if (!request.getPassword().equals(request.getRePassword())) {
            return new Result<>(false, 5005, "Parololar uyuşmuyor.");
        }

        String password = passwordEncoderConfig.passwordEncoder().encode(request.getPassword()).trim();
        userDao.updatePassword(user.get().getId(), password);

        // Kod geçerli, şifre yenileme işlemine devam edilebilir
        return new Result<>(true, 200, "Parola değiştirme başarılı.");
    }
    @Override
    public String verifyEmail(String token) {
        Optional<User> user = userDao.findByVerificationToken(token);

        if (user.isEmpty()) {
            return """
                    <html>
                    <head>
                        <meta charset="UTF-8">
                        <title>Email Doğrulama Hatası</title>
                    </head>
                    <body style="font-family: Arial, sans-serif; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; background-color: #f5f5f5;">
                        <div style="text-align: center; padding: 40px; background-color: white; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); max-width: 400px;">
                            <div style="color: #f44336; font-size: 48px; margin-bottom: 20px;">✗</div>
                            <h1 style="color: #333; margin-bottom: 16px;">Email Doğrulama Hatası</h1>
                            <p style="color: #666; margin-bottom: 24px;">Bu email adresi daha önce doğrulanmış</p>
                            <button onclick="window.close()" style="display: inline-block; padding: 8px 16px; background-color: #4A90E2; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 14px; margin-top: 16px;">Sekmeyi Kapat</button>
                            <p style="color: #666; font-size: 14px; margin-top: 20px;">Bu sayfa <span id="countdown">15</span> saniye sonra otomatik kapanacak</p>
                            <script>
                                let timeLeft = 15;
                                const countdownElement = document.getElementById('countdown');
                                const countdown = setInterval(() => {
                                    timeLeft--;
                                    countdownElement.textContent = timeLeft;
                                    if (timeLeft <= 0) {
                                        clearInterval(countdown);
                                        window.close();
                                    }
                                }, 1000);
                            </script>
                        </div>
                    </body>
                    </html>
                    """;
        }

        User existingUser = user.get();
        existingUser.setEmailVerified(true);
        existingUser.setVerificationToken(null);
        userDao.save(existingUser);

        return """
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Email Doğrulama Başarılı</title>
                </head>
                <body style="font-family: Arial, sans-serif; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; background-color: #f5f5f5;">
                    <div style="text-align: center; padding: 40px; background-color: white; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); max-width: 400px;">
                        <div style="color: #4CAF50; font-size: 48px; margin-bottom: 20px;">✓</div>
                        <h1 style="color: #333; margin-bottom: 16px;">Email Doğrulama Başarılı</h1>
                        <p style="color: #666; margin-bottom: 24px;">Email adresiniz başarıyla doğrulandı. Artık Schkoll kullanmaya başlayabilirsiniz.</p>
                        <button onclick="window.close()" style="display: inline-block; padding: 8px 16px; background-color: #4A90E2; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 14px; margin-top: 16px;">Sekmeyi Kapat</button>
                        <p style="color: #666; font-size: 14px; margin-top: 20px;">Bu sayfa <span id="countdown">15</span> saniye sonra otomatik kapanacak</p>
                        <script>
                            let timeLeft = 15;
                            const countdownElement = document.getElementById('countdown');
                            const countdown = setInterval(() => {
                                timeLeft--;
                                countdownElement.textContent = timeLeft;
                                if (timeLeft <= 0) {
                                    clearInterval(countdown);
                                    window.close();
                                }
                            }, 1000);
                        </script>
                    </div>
                </body>
                </html>
                """;
    }
    @Transactional
    @Override
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER, LANDING_PAGE_TEACHERS}, allEntries = true)
    public Result<String> createTeacher(CreateTeacherRequest request) {
        String imageUrl = null;
        if (request.getProfileImage() != null && !request.getProfileImage().isEmpty()) {
            try {
                imageUrl = fileStorageService.storeFile(request.getProfileImage());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        User user = User.builder()
                .nickName(request.getNickName())
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .emailVerified(true)
                .password(passwordEncoderConfig.passwordEncoder().encode(request.getPassword()))
                .role(Roles.TEACHER)
                .superActivate(true)
                .visibleAccount(true)
                .userType(UserType.PREMIUM)
                .diploma(request.getDiploma())
                .phoneNumber(request.getPhoneNumber())
                .identityNumber(request.getIdentityId())
                .address(request.getAddress())
                .diploma(request.getDiploma())
                .pictureUrl(imageUrl)
                .build();
        userDao.save(user);
        Set<Integer> lessonIds = new HashSet<>();
        for (int lessonExamId : request.getLessonExamId()) {
            LessonExam lessonExam = lessonExamDao.getById(lessonExamId);
            lessonIds.add(lessonExam.getLesson().getId());
        }

        if (lessonIds.size() != 1) {
            userDao.delete(user);
            return new Result<>(false, 5005, "Farklı sınavlardan aynı dersleri seçmeniz gerekmektedir.");
        }
        for (int lessonExamId : request.getLessonExamId()) {
            LessonExam lessonExam = lessonExamDao.getById(lessonExamId);

            if (teacherLessonDao.control(user.getId(), lessonExamId) != null) {
                userDao.delete(user);
                return new Result<>(false, 5005,
                        lessonExam.getLesson().getName() + " dersi " +
                                lessonExam.getSubExam().getName() + " sınavına daha önceden eklenmiştir.");
            }

            TeacherLesson teacherLesson = new TeacherLesson();
            teacherLesson.setUserTeacher(user);
            teacherLesson.setLessonExam(lessonExam);
            teacherLessonDao.save(teacherLesson);
        }
        return new Result<>(true, 200);
    }
    @Override
    public Result<String> updatePassword(UpdatePasswordRequest request) {
        User user = userDao.getUserById(request.getId());
        if (!isPasswordValid(request.getPassword(), user.getPassword())) {
            return new DataResult<>(false, 5005,"Mevcut parolanız hatalı.");
        }
        String newPassword = passwordEncoderConfig.passwordEncoder().encode(request.getNewPassword().trim());
        userDao.updatePassword(request.getId(),newPassword);
        return new Result<>(true,200);
    }
    @Override
    public Result<String> teacherRecourse(TeacherRecourseRequest request) {
        if(teacherRecourseDao.findByEmail(request.getEmail()).isPresent())
            return new Result<>(false,5005,"Yapılmış bir başvurunuz mevcuttur. Lütfen info@akademikev.com email adresi ile ekiplerimiz ile irtibata geçiniz.");
        TeacherRecourse teacherRecourse = TeacherRecourse.builder()
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .build();
        teacherRecourseDao.save(teacherRecourse);
        emailService.sendTeacherRecourse(request.getEmail(),request.getFirstName(),request.getLastName(),request.getPhoneNumber());
        return new Result<>(true,200,"Başvurunuz iletilmiştir.");
    }

    @Override
    public Result<String> logOut() {
        Token token = Token.builder()
                .token(jwtService.getTokenFromContext())
                .build();
        tokenDao.save(token);
        return new Result<>(true,200,"Oturum kapatıldı.");
    }

    private DataResult<String> authenticateAndGenerateToken(User user, LogInRequest logInRequest) {
        if (!user.isEmailVerified() && (user.getRole().equals(Roles.STUDENT) || user.getRole().equals(Roles.TEACHER))) {
            return new DataResult<>(false, "Mail adresi henüz doğrulanmamış. Lütfen mail kutusunuzu kontrol ediniz ve mail adresini doğrulayınız.");
        }
        if (!isPasswordValid(logInRequest.getPassword(), user.getPassword())) {
            return new DataResult<>(false, "Giriş bilgilerini kontrol ediniz.");
        }
        if (isTeacherWithPendingVerification(user)) {
            return new DataResult<>(false, "Öğretmen hesabınız henüz doğrulanmadı!");
        }
        UserResponseDto userDto = createUserDto(user, logInRequest.getEmail());
        String token = jwtService.generateToken(userDto);
        return new DataResult<>(token, true, 200);
    }
    private boolean isPasswordValid(String rawPassword, String encodedPassword) {
        return passwordEncoderConfig.passwordEncoder().matches(rawPassword, encodedPassword);
    }
    private boolean isTeacherWithPendingVerification(User user) {
        LocalDateTime thresholdDate = LocalDateTime.now().minusDays(3);
        return user.getRole() == Roles.TEACHER && !user.getSuperActivate() && classesDao.findTeacherClassesWithRecentLessons(user.getId(),thresholdDate).isEmpty();
    }
    private UserResponseDto createUserDto(User user, String email) {
        UserResponseDto userDto = new UserResponseDto();
        userDto.setId(user.getId());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEmail(email);
        userDto.setRole(user.getRole().toString());

        if (isTeacherWithValidAccount(user)) {
            setTeacherNickname(userDto, user.getId());
        }

        return userDto;
    }
    private boolean isTeacherWithValidAccount(User user) {
        return user.getRole() == Roles.TEACHER && user.getSuperActivate();
    }
    private void setTeacherNickname(UserResponseDto userDto, UUID teacherId) {
        User teacher = userDao.getUserById(teacherId);
        if (teacher != null && teacher.getNickName() != null) {
            userDto.setNickName(teacher.getNickName());
        }
    }
}
