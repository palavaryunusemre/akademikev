package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.TeacherService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.services.concretes.FileStorageService;
import com.eva.akademikev.services.concretes.JwtService;
import com.eva.akademikev.types.dtos.input.AddLessonInput;
import com.eva.akademikev.types.dtos.input.ClassInput;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.PageInfoResponse;
import com.eva.akademikev.types.response.TeacherCvResponse;
import com.eva.akademikev.types.response.UserResponseDto;
import com.eva.akademikev.utilities.components.Mask;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.eva.akademikev.config.CacheConstants.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherManager implements TeacherService {
    private final UserDao userDao;
    private final TeacherLessonDao teacherLessonDao;
    private final TeacherLessonSubjectDao teacherLessonSubjectDao;
    private final ExamDao examDao;
    private final TeacherClassTimeDao teacherClassTimeDao;
    private final CurrentUserService currentUserService;
    private final ClassesDao classesDao;
    private final SubExamDao subExamDao;
    private final TeacherCvDao teacherCvDao;
    private final TeacherContractDao teacherContractDao;
    private final StudentNotesDao studentNotesDao;
    private final Mask mask;
    private final JwtService jwtService;
    private final EntityManager entityManager;
    private final BankInformationDao bankInformationDao;
    private final FileStorageService fileStorageService;
    private final LessonExamDao lessonExamDao;
    private final StudentTeacherDao studentTeacherDao;
    private final LessonDao lessonDao;
    private final EducationPackageLessonTimeDao educationPackageLessonTimeDao;
    @Override
    @Transactional
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER}, allEntries = true)
    public Result<?> accountVisibleUpdate(TeacherAccountVisibleRequest teacherAccountVisibleRequest) {
        Optional<User> user = userDao.findById(teacherAccountVisibleRequest.getId());
        if(user.isPresent()){
            user.get().setVisibleAccount(teacherAccountVisibleRequest.isStatus());
            userDao.save(user.get());
            return new Result<>(true, 200);
        }
        return new Result<>(false, 5005,"Bir sorun oluştu!");
    }
    @Override
    public DataResult<?> getLessons(GetTeacherLessonRequest getTeacherLessonRequest) {
        return new DataResult<>(teacherLessonDao.getLesson(getTeacherLessonRequest.getId()), true, 200);
    }
    @Override
    public DataResult<?> recommendTeachers(RecommendedTeacherRequest recommendedTeacherRequest) {
        List<Object[]> recommendTeachers = teacherLessonDao.getRecommendTeachers(recommendedTeacherRequest.getId());
        Map<UUID, RecommendedTeacherOutput> teacherMap = new HashMap<>();

        for (Object[] recommendTeacher : recommendTeachers) {
            UUID teacherId = (UUID) recommendTeacher[0];
            String nickName = (String) recommendTeacher[1];
            String imgUrl = (String) recommendTeacher[2];
            String examName = (String) recommendTeacher[3];
            String lessonName = (String) recommendTeacher[5];
            String subExamName = (String) recommendTeacher[6];

            RecommendedTeacherOutput teacher = teacherMap.computeIfAbsent(teacherId,
                    k -> new RecommendedTeacherOutput(teacherId, nickName, imgUrl, new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));

            if (!teacher.getLesson().contains(lessonName)) {
                teacher.getLesson().add(lessonName);
            }
            if (!teacher.getExams().contains(examName)) {
                teacher.getExams().add(examName);
            }
            if (!teacher.getSubExams().contains(subExamName)) {
                teacher.getSubExams().add(subExamName);
            }
        }

        List<RecommendedTeacherOutput> recommendedTeacherResponses = new ArrayList<>(teacherMap.values());
        return new DataResult<>(recommendedTeacherResponses, true, 200);
    }
    @Override
    public DataResult<?> getTeacherInformation(GetUserRequest request) {
        Optional<TeacherInformationOutput> originalInfo = userDao.getTeacherInformation(request.getId());
        if (originalInfo.isPresent()) {
            String maskedPhone = originalInfo.get().phone().isEmpty() ? "" : mask.maskPhone(originalInfo.get().phone());
            String maskedIdentity = originalInfo.get().identityNumber().isEmpty() ? "" : mask.maskIdentity(originalInfo.get().identityNumber());

            return new DataResult<>(new TeacherInformationOutput(
                    originalInfo.get().firstName(),
                    originalInfo.get().lastName(),
                    originalInfo.get().email(),
                    maskedPhone,
                    originalInfo.get().visibleAccount(),
                    originalInfo.get().testCount(),
                    originalInfo.get().subscriptionCount(),
                    originalInfo.get().questionCount(),
                    originalInfo.get().nickName(),
                    maskedIdentity,
                    originalInfo.get().address()
            ), true, 200);
        }
        return new DataResult<Object>(false, 5005, "Kullanıcı bulunamadı");

    }
    @Override
    public DataResult<?> getSubjects(UUID id) {
        return new DataResult<>(teacherLessonSubjectDao.getSubjects(id), true, 200);
    }
    @Override
    public DataResult<List<GetTeacherOutput>> getTeachers() {
        return new DataResult<>(userDao.getTeachers(), true, 200);
    }
    @Override
    @Transactional
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER, LANDING_PAGE_TEACHERS}, allEntries = true)
    public Result<String> updateTeacherActivate(UpdateTeacherActivateRequest request) {
        Optional<User> users = userDao.findById(request.getId());
        users.get().setSuperActivate(request.isStatus());
        userDao.save(users.get());
        return new Result<>(true, 200);
    }
    @Cacheable(TEACHERS)
    @Override
    public DataResult<List<ActiveTeacherOutput>> getActiveTeacher() {
        List<TeacherProjectionOutput> projections = userDao.getAllTeachers();
        List<ActiveTeacherOutput> records = projections.stream()
                .collect(Collectors.groupingBy(
                        TeacherProjectionOutput::getTeacherId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    TeacherProjectionOutput first = list.get(0);
                                    return new ActiveTeacherOutput(
                                            first.getTeacherId(),
                                            first.getNickName(),
                                            first.getPictureUrl(),
                                            list.stream()
                                                    .map(TeacherProjectionOutput::getExamName)
                                                    .distinct()
                                                    .collect(Collectors.toList()),
                                            first.getTestCount(),
                                            first.getQuestionCount(),
                                            first.getIban(),
                                            first.getPhoneNumber(),
                                            first.getIdentityNumber(),
                                            first.getEmail(),
                                            first.getFirstName(),
                                            first.getLastName(),
                                            studentTeacherDao.findByUserTeacherId(first.getTeacherId()).size(),
                                            first.getVideoUrl(),
                                            first.getCouponCode()
                                    );
                                }
                        )
                ))
                .values()
                .stream()
                .collect(Collectors.toList());
        return new DataResult<>(records, true, 200);
    }
    @Override
    @Cacheable(value = SEARCH_TEACHER,
            key = "#request.nickName + '_' + #request.examId + '_' + #request.lessonId + '_' + @currentUserService.getCurrentUserId() + '_' + #request.page + '_' + #request.size")
    public DataResult<List<TeacherSearchOutput>> searchTeachers(TeacherSearchRequest request) {
        int page = Math.max(0, request.getPage());
        int size = Math.max(1, Math.min(100, request.getSize()));

        Integer examId = request.getExamId();
        if (examId != null && examDao.getExamById(examId) == null) {
            return new DataResult<>(null, false, 5005);
        }

        Integer lessonId = request.getLessonId();
        if (lessonId != null && lessonDao.findById(lessonId).isEmpty()) {
            return new DataResult<>(null, false, 5005); // Lesson not found error code
        }

        List<TeacherProjectionOutput> teachers = userDao.searchTeachers(
                request.getNickName(),
                request.getExamId(),
                request.getLessonId(), // lessonId parametresini ekledik
                currentUserService.getCurrentUserId(),
                size,
                page * size
        );
        long totalElements = userDao.getTotalTeacherCount(
                request.getNickName(),
                request.getExamId(),
                request.getLessonId() // lessonId parametresini ekledik
        );
        List<TeacherSearchOutput> teacherOutputs = teachers.stream()
                .map(teacher -> new TeacherSearchOutput(
                        teacher.getTeacherId(),
                        teacher.getNickName(),
                        teacher.getPictureUrl(),
                        new HashSet<>(Arrays.asList(teacher.getExamName().split(","))),
                        teacher.getTestCount(),
                        teacher.getQuestionCount(),
                        teacher.getLessonName(),
                        teacher.getStudentCount(),
                        teacher.getClassCount(),
                        teacher.getVideoUrl()
                ))
                .collect(Collectors.toList());

        // Sayfalama bilgilerini hesapla
        int totalPages = (int) Math.ceil((double) totalElements / size);
        boolean hasNext = (page + 1) * size < totalElements;

        PageInfoResponse pageInfo = PageInfoResponse.builder()
                .currentPage(page)
                .totalPages(totalPages)
                .totalElements(totalElements)
                .hasNext(hasNext)
                .build();

        return new DataResult<>(teacherOutputs, true, 200, pageInfo);
    }
    @Override
    public DataResult<List<TeacherClassTimesForCurrentWeekOutput>> teacherClassTimesForCurrentWeekOutput() {
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if (user.isEmpty()) {
            return new DataResult<>(false, 5005, "Kullanıcı bulunamadı.");
        }
        LocalDateTime now = LocalDateTime.now();

        LocalDateTime oneHoursAgo = now.minusHours(1);

        List<TeacherClassTimes> tct = teacherClassTimeDao.findTeacherClassTimesForCurrentWeek(
                user.get().getId(),
                oneHoursAgo
        );

        List<TeacherClassTimesForCurrentWeekOutput> existingData = tct.stream()
                .map(index -> TeacherClassTimesForCurrentWeekOutput.builder()
                        .id(index.getId())
                        .classId(index.getClasses().getId())
                        .date(index.getDate())
                        .className(index.getClasses().getClassName())
                        .educationPackageLessonTimeId(null)
                        .build())
                .toList();

        List<TeacherClassTimesForCurrentWeekOutput> response = new ArrayList<>(existingData);

        List<EducationPackageLessonTime> lessonTimes = educationPackageLessonTimeDao
                .findTeacherLessonTimesForCurrentWeek(user.get().getId(), oneHoursAgo);

        List<TeacherClassTimesForCurrentWeekOutput> packageData = lessonTimes.stream()
                .map(lessonTime -> TeacherClassTimesForCurrentWeekOutput.builder()
                        .id(lessonTime.getId().intValue())
                        .classId(null)
                        .date(lessonTime.getTime())
                        .className(lessonTime.getEducationPackageClasses().getEducationPackage().getPackageName() +
                                " - " + lessonTime.getEducationPackageClasses().getName())
                        .educationPackageLessonTimeId(lessonTime.getEducationPackageClasses().getId())
                        .build())
                .toList();
        response.addAll(packageData);

        response.sort(Comparator.comparing(TeacherClassTimesForCurrentWeekOutput::getDate));

        return new DataResult<>(response, true);
    }
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER}, allEntries = true)
    @Override
    public Result<String> createClass(ClassInput request) {
        User user = userDao.getUserById(currentUserService.getCurrentUserId());
        if (user == null || user.getRole() != Roles.TEACHER) {
            return new Result<>(false, 5005, "Geçersiz kullanıcı.");
        }
        if (!user.getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Sınıf oluşturamazsınız.");
        Result<String> examValidationResult = validateExamSubExam(request.getSubExamId(), user.getId());
        if (!examValidationResult.isSuccess()) {
            return examValidationResult;
        }
        Result<String> classValidationResult = validateClassInputs(request, user.getId());
        if (!classValidationResult.isSuccess()) {
            return classValidationResult;
        }
        createClassesAndTimeSlots(request, user);
        return new Result<>(true, 200, "Sınıf oluşturuldu.");
    }
    @Override
    public DataResult<List<TeacherSubExamOutput>> getTeacherSubExam(UUID id) {
        User user = userDao.getUserById(id);
        if (user == null || user.getRole() != Roles.TEACHER) {
            return new DataResult<>(false, 5005, "Geçersiz kullanıcı!");
        }
        return new DataResult<>(teacherLessonDao.getSubExam(id), true, 200);
    }
    @Override
    public DataResult<List<TeacherClassOutput>> getTeacherAllClasses(GetUserRequest request) {
        LocalDateTime twoDayAgo = LocalDateTime.now().minusDays(3);
        return new DataResult<>(classesDao.getTeacherAllClasses(request.getId(), twoDayAgo), true, 200);
    }
    @Transactional
    @Override
    public Result<String> updateSubject(UpdateSubjectRequest request) {
        if (!userDao.getUserById(currentUserService.getCurrentUserId()).getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        if (teacherLessonSubjectDao.updateSubject(request.getId(), request.getName().trim()) == 0)
            return new Result<>(false, 5005, "Konu ismi değiştirlirken bir hata oluştu.");
        return new Result<>(true, 200);
    }
    @Override
    public Result<String> createCv(CreateCvRequest request) {
        if (!userDao.getUserById(request.getId()).getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Cv oluşturamazsınız.");
        if (teacherCvDao.existsByUsersId(request.getId()))
            return new Result<>(false, 5005, "Sistemde yüklü özgeçmişiniz var.");
        TeacherCv teacherCv = TeacherCv.builder()
                .users(userDao.getUserById(request.getId()))
                .cv(request.getText().trim())
                .build();
        teacherCvDao.save(teacherCv);
        return new Result<>(true, 200);
    }
    @Transactional
    @Override
    public Result<String> updateCv(UpdateCvRequest request) {
        if (!teacherCvDao.findById(request.getId()).get().getUsers().getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Cv oluşturamazsınız.");
        if (teacherCvDao.update(request.getId(), request.getText().trim()) == 0)
            return new Result<>(false, 5005, "Güncelleme esnasında sorun oluştu.");
        return new Result<>(true, 200);
    }
    @Override
    public DataResult<TeacherCvResponse> getCv(GetUserRequest request) {
        return new DataResult<>(teacherCvDao.findByUserId(request.getId()), true, 200);
    }
    @Override
    public Result<String> uploadContract(TeacherContractRequest request) {
        if (!userDao.getUserById(request.getId()).getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        if (teacherContractDao.existsByUsersId(request.getId()))
            return new Result<>(false, 5005, "Daha önceden yüklenmiş sözleşmeniz mevcut.");
        TeacherContract teacherContract = TeacherContract.builder()
                .contract(request.getContract())
                .users(userDao.getUserById(request.getId()))
                .build();
        teacherContractDao.save(teacherContract);
        return new Result<>(true, 200);
    }
    @Override
    public DataResult<List<TeacherContractOutput>> getTeacherContract() {
        return new DataResult<>(teacherContractDao.getTeacherContract(), true, 200);
    }
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER}, allEntries = true)
    @Transactional
    @Override
    public Result<String> update(UpdateTeacherRequest request) {
        Optional<User> user = userDao.findById(request.getId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        if (!user.get().getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        if (userDao.controlEmail(request.getId(), request.getEmail()) != null) {
            return new Result<>(false, 5005, "Bu email adresi başka bir kullanıcıya ait.");
        } else if (userDao.controlNickname(request.getId(), request.getNickName()) != null) {
            return new Result<>(false, 5005, "Bu kullanıcı adı başka bir kullanıcı tarafından kullanılmaktadır.");
        }
        user.get().setFirstName(request.getFirstName().trim());
        user.get().setLastName(request.getLastName().trim());
        user.get().setEmail(request.getEmail().trim());
        user.get().setAddress(request.getAddress().trim());
        user.get().setNickName(request.getNickName().trim());
        userDao.save(user.get());
        entityManager.flush();
        entityManager.clear();
        User updatedUser = userDao.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        UserResponseDto userResponseDto = UserResponseDto.builder()
                .nickName(updatedUser.getNickName().trim())
                .email(updatedUser.getEmail().trim())
                .firstName(updatedUser.getFirstName().trim())
                .lastName(updatedUser.getLastName().toUpperCase().trim())
                .id(updatedUser.getId())
                .role(updatedUser.getRole().toString())
                .build();

        String newToken = jwtService.generateToken(userResponseDto);

        return new Result<>(true, 200, newToken);
    }
    @Override
    public DataResult<List<StudentNotesOutput>> getStudentNotes() {
        User user = userDao.getUserById(currentUserService.getCurrentUserId());
        return new DataResult<>(studentNotesDao.findByClassesUserId(user.getId()), true, 200);
    }
    @Override
    public Result<String> updateStudentNotesStatus(Long id) {
        if (!userDao.getUserById(currentUserService.getCurrentUserId()).getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        Optional<StudentNotes> studentNotes = studentNotesDao.findById(id);
        if (studentNotes.isEmpty())
            return new Result<>(false, 5005, "Öğrenci notu bulunamadı.");
        studentNotes.get().setStatus(true);
        studentNotesDao.save(studentNotes.get());
        return new Result<>(true, 200);
    }
    @Cacheable(LANDING_PAGE_TEACHERS)
    @Override
    public DataResult<List<TeachersOutput>> teachers() {
        List<Object[]> results = userDao.findByTeachers();

        return new DataResult<>(results.stream()
                .map(row -> {
                    String firstName = (String) row[1];
                    String lastName = (String) row[2];
                    String subExams = (String) row[3];
                    String lessonName = (String) row[4];
                    String pictureUrl = (String) row[5];
                    String videoUrl = (String) row[6];
                    return new TeachersOutput(null,firstName, lastName, subExams, lessonName, pictureUrl,videoUrl);
                })
                .collect(Collectors.toList()), true, 200);
    }
    @Transactional
    @Override
    public Result<String> updateIdentityNumber(UpdateIdentityNumberRequest request) {
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        if (!user.get().getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz!");
        user.get().setIdentityNumber(request.getIdentityNumber());
        userDao.save(user.get());
        return new Result<>(true, 200);
    }
    @CacheEvict(value = TEACHERS, allEntries = true)
    @Override
    public Result<String> createBankInformation(BankInformationRequest request) {
        Optional<BankInformation> bankInformation = bankInformationDao.findByUsersId(request.getId());
        if(bankInformation.isPresent()){
            bankInformation.get().setIban(request.getIban().replaceAll(" ","").trim());
            bankInformationDao.save(bankInformation.get());
            return new Result<>(true,200,String.format("%s isimli öğretmenin iban bilgisi güncellendi.",bankInformation.get().getUsers().getNickName().replaceAll(" ","").trim()));
        }
        BankInformation entity = BankInformation.builder()
                .iban(request.getIban().toUpperCase().replaceAll(" ","").trim())
                .users(userDao.getUserById(request.getId()))
                .build();
        bankInformationDao.save(entity);
        return new Result<>(true,200,"Iban bilgisi oluşturuldu.");
    }
    @Override
    public DataResult<List<BankInformationOutput>> getBankInformation() {
        List<BankInformation> responses = bankInformationDao.findAll();
        if(responses.isEmpty())
            return new DataResult<>(null,true,200);
        List<BankInformationOutput> output = responses.stream().map(
                information -> {
                    Long id = information.getId();
                    String email = information.getUsers().getEmail();
                    String iban = information.getIban();
                    return new BankInformationOutput(id,email,iban);
                }
        ).collect(Collectors.toList());

        return new DataResult<>(output,true,200);
    }
    @Override
    @Transactional
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER, LANDING_PAGE_TEACHERS}, allEntries = true)
    public Result<String> updateProfilePicture(UpdateImgRequest request) {
        Optional<User> user = userDao.findById(request.getTeacherId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Öğretmen bulunamadı.");
        String imageUrl = null;
        if (request.getProfileImage() != null && !request.getProfileImage().isEmpty()) {
            try {
                if(user.get().getPictureUrl() != null && !user.get().getPictureUrl().isEmpty() && !user.get().getPictureUrl().startsWith("data:"))
                    fileStorageService.deleteFile(user.get().getPictureUrl());
                imageUrl = fileStorageService.storeFile(request.getProfileImage());
                user.get().setPictureUrl(imageUrl);
                userDao.save(user.get());
            } catch (IOException e) {
                return new Result<>(false,5005,e.getMessage());
            }
        }
        return new Result<>(true,200,"Öğretmen profil resmi güncellendi.");
    }
    @Override
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER, LANDING_PAGE_TEACHERS}, allEntries = true)
    public Result<String> assignLesson(AddLessonInput request) {
        Optional<User> user = userDao.findById(request.getTeacherId());
        HashSet<Integer> lessonIds = new HashSet<>();
        for (int lessonExamId : request.getLessonIds()) {
            LessonExam lessonExam = lessonExamDao.getById(lessonExamId);
            lessonIds.add(lessonExam.getLesson().getId());
        }
        if (lessonIds.size() != 1)
            return new Result<>(false, 5005, "Farklı sınavlardan aynı dersleri seçmeniz gerekmektedir.");
        List<TeacherLesson> teacherLessons = teacherLessonDao.findAllByUserTeacherId(request.getTeacherId());
        if(!teacherLessons.isEmpty()){
            String existingLessonName = teacherLessons.iterator().next().getLessonExam().getLesson().getName();
            boolean isSameLesson = true;
            for (int lessonExamId : request.getLessonIds()) {
                LessonExam lessonExam = lessonExamDao.getById(lessonExamId);
                int newLessonId = lessonExam.getLesson().getId();
                boolean foundMatchingLesson = false;
                for (TeacherLesson tl : teacherLessons) {
                    if (tl.getLessonExam().getLesson().getId() == newLessonId) {
                        foundMatchingLesson = true;
                        break;
                    }
                }
                if (!foundMatchingLesson) {
                    isSameLesson = false;
                    break;
                }
            }
            if (!isSameLesson) {
                return new Result<>(false, 5005,
                        String.format("%s öğretmeni için sadece %s dersi için sınav atayabilirsiniz. Öğretmen oluştururken %s dersi için sınavlar atanmıştır",
                                user.get().getNickName(), existingLessonName, existingLessonName));
            }
            for (int lessonExamId : request.getLessonIds()) {
                LessonExam lessonExam = lessonExamDao.getById(lessonExamId);
                if (teacherLessonDao.control(request.getTeacherId(), lessonExamId) != null) {
                    return new Result<>(false, 5005,
                            lessonExam.getLesson().getName() + " dersi " +
                                    lessonExam.getSubExam().getName() + " sınavına daha önceden eklenmiştir.");
                }
                TeacherLesson teacherLesson = new TeacherLesson();
                teacherLesson.setUserTeacher(user.get());
                teacherLesson.setLessonExam(lessonExam);
                teacherLessonDao.save(teacherLesson);
            }

        }
        return new Result<>(true,200,"Sınav atama başarılı.");
    }
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER, LANDING_PAGE_TEACHERS}, allEntries = true)
    @Override
    public Result<String> setVideoUrl(SetVideoUrlRequest request) {
        Optional<User> user = userDao.findById(request.getTeacherId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Geçersiz öğretmen!");
        user.get().setVideoUrl(request.getUrl());
        userDao.save(user.get());
        return new Result<>(true,200);
    }
    @CacheEvict(value = {TEACHERS},allEntries = true )
    @Override
    public Result<String> couponKey(TeacherCouponKeyRequest request) {
        Optional<User> teacher = userDao.findById(request.getTeacherId());
        if(teacher.isEmpty())
            return new Result<>(false,5005,"Öğretmen bilgisi geçersiz!");
        if(userDao.findByCouponCode(request.getKey()).isPresent())
            return new Result<>(false,5005,"Bu kupon anahtarı kullanımdadır!");
        if(teacher.get().getCouponCode() == null || teacher.get().getCouponCode().isBlank()){
            teacher.get().setCouponCode(request.getKey().trim());
            userDao.save(teacher.get());
            return new Result<>(true,200,"Kupon anahtarı eklendi.");
        }
        return new Result<>(false,5005,"Öğretmen için daha önce oluşturulmuş kupon anahtarı mevcut!");
    }
    private Result<String> validateExamSubExam(Integer subExamId, UUID teacherId) {
        if (teacherLessonDao.findBySubExamAndTeacher(subExamId, teacherId) == null) {
            return new Result<>(false, 5005, "Öğretmenin bu alt sınava ait dersi yok!");
        }
        return new Result<>(true, 200);
    }
    private Result<String> validateClassInputs(ClassInput classInputs, UUID userId) {
        // Bireysel sınıflar için 1 ders saati sınırlaması kaldırıldı!
        /*
        if (ClassType.valueOf(classInputs.getClassType()) == ClassType.INDIVIDUAL)
            if (classInputs.getDates().size() > 1)
                return new Result<>(false, 5005, "Bireysel sınıflar için 1 ders saati seçilebilir.");
        */
        if (classesDao.control(classInputs.getClassName(), userId) != null) {
            return new Result<>(false, 5005,
                    classInputs.getClassName() + " ismi ile oluşturulmuş bir sınıf mevcut. Lütfen farklı bir isim ile sınıf oluşturunuz.");
        }
        for (LocalDateTime date : classInputs.getDates()) {
            LocalDateTime oneHourAfter = date.plusHours(1);
            if (!teacherClassTimeDao.control(userId, date, oneHourAfter, 0).isEmpty()) {
                return new Result<>(false, 5005,
                        date + " tarihi için mevcut bir dersiniz var. Lütfen farklı bir tarih ile kayıt oluşturunuz.");
            }
        }
        return new Result<>(true, 200);
    }
    private void createClassesAndTimeSlots(ClassInput classInputs, User user) {
        ClassType classType = ClassType.valueOf(classInputs.getClassType().toUpperCase());
        int quota = 20;
        if (ClassType.INDIVIDUAL == classType) {
            quota = 1;
        }
        Classes classes = Classes.builder()
                .className(classInputs.getClassName().trim())
                .classType(ClassType.valueOf(classInputs.getClassType().toUpperCase()))
                .subExam(subExamDao.getById(classInputs.getSubExamId()))
                .user(user)
                .quota(quota)
                .newSubscriptions(true)
                .paymentReport(false)
                .build();
        classes = classesDao.save(classes);

        for (LocalDateTime date : classInputs.getDates()) {
            TeacherClassTimes teacherClassTimes = TeacherClassTimes.builder()
                    .classes(classes)
                    .date(date)
                    .build();
            teacherClassTimeDao.save(teacherClassTimes);
        }
    }
}
