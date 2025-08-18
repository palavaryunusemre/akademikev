package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.PaymentService;
import com.eva.akademikev.business.abstracts.StudentService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.concretes.ActivateSubscriptionService;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.services.concretes.JwtService;
import com.eva.akademikev.types.dtos.input.ProductInput;
import com.eva.akademikev.types.dtos.input.StudentQuestionsInput;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.*;
import com.eva.akademikev.enums.CorrectOption;
import com.eva.akademikev.utilities.components.Mask;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import com.nimbusds.jose.jwk.Use;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.eva.akademikev.config.CacheConstants.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentManager implements StudentService {
    private final UserDao userDao;
    private final StudentTeacherDao studentTeacherDao;
    private final TestDao testDao;
    private final StudentTestDao studentTestDao;
    private final QuestionDao questionDao;
    private final StudentQuestionDao studentQuestionDao;
    private final Mask mask;
    private final CurrentUserService currentUserService;
    private final JwtService jwtService;
    private final EntityManager entityManager;
    private final ActivateSubscriptionService activateSubscriptionService;
    private final PaymentService paymentService;
    private final ClassesDao classesDao;
    private final SubscriptionTypeDao subscriptionTypeDao;
    private final TeacherClassTimeDao teacherClassTimeDao;
    private final ShoppingCartDao shoppingCartDao;
    private final MockExamDao mockExamDao;
    private final StudentMockExamDao studentMockExamDao;
    private final TeacherLessonDao teacherLessonDao;
    private final StudentTestScoresDao studentTestScoresDao;
    private final StudentGeneralScoreDao studentGeneralScoreDao;
    private final MeetingDao meetingDao;
    private final EducationPackageDao educationPackageDao;
    private final EducationPackageSubscriptionDao educationPackageSubscriptionDao;

    @Override
    public DataResult<?> getRecommendExamId(GetUserRequest getUserRequest) {
        Optional<User> user = userDao.findById(getUserRequest.getId());
        if(user.isPresent()){
            return new DataResult<>(user.get().getRecommendedExamId(), true, 200);
        }
        return new DataResult<>(false,5005,"Geçersiz kullanıcı!");
    }
    @Transactional
    @Override
    public Result<?> updateRecommentExamId(UpdateRecommenExamIdRequest updateRecommenExamIdRequest) {
        Optional<User> user = userDao.findById(updateRecommenExamIdRequest.getId());
        if(user.isPresent()){
            user.get().setRecommendedExamId(updateRecommenExamIdRequest.getRecommendedExamId());
            userDao.save(user.get());
            return new Result<>(true, 200);
        }
        return new Result<>(false, 5005,"Geçersiz kullanıcı!");
    }
    @Transactional
    @Override
    public Result<?> subcription(StudentSubcriptionRequest request) {
        if (request.getProductInputs() == null || request.getProductInputs().isEmpty()) {
            log.error("Product inputs are null or empty");
            return new Result<>(false, 5005, "Ürün listesi boş veya geçersiz.");
        }
        HashSet<Long> hashControl = new HashSet<>(request.getProductInputs());
        if (hashControl.size() != request.getProductInputs().size()) {
            log.error("Duplicate product inputs detected: {}", request.getProductInputs());
            return new Result<>(false, 5005, "Bir ürünü yalnızca bir kez satın alabilirsiniz.");
        }
        List<ShoppingCart> shoppingCarts = new ArrayList<>();
        double totalAmount = 0;

        for (Long productInput : request.getProductInputs()) {
            Optional<ShoppingCart> shoppingCart = shoppingCartDao.findById(productInput);
            if (shoppingCart.isEmpty()) {
                log.error("Invalid product ID: {}", productInput);
                return new Result<>(false, 5005, "Geçersiz ürün: " + productInput);
            }

            ShoppingCart cartItem = shoppingCart.get();
            shoppingCarts.add(cartItem);

            if (cartItem.getClasses() != null) {
                Result<Double> result = subscriptionClasses(request.getStudentId(), cartItem);
                if (!result.isSuccess()) {
                    log.error("Failed to subscribe to classes for product {}: {}", productInput, result.getMessage());
                    return result;
                }
                totalAmount += result.getAmount();
            } else if (cartItem.getMockExam() != null) {
                Result<Double> result = subscriptionMockExam(request.getStudentId(), cartItem);
                if (!result.isSuccess()) {
                    log.error("Failed to subscribe to mock exam for product {}: {}", productInput, result.getMessage());
                    return result;
                }
                totalAmount += result.getAmount();
            } else if (cartItem.getEducationPackage() != null) {
                Result<Double> result = subscriptionEducationPackage(request.getStudentId(), cartItem);
                if (!result.isSuccess()) {
                    log.error("Failed to subscribe to education package for product {}: {}", productInput, result.getMessage());
                    return result;
                }
                totalAmount += result.getAmount();
            } else {
                log.error("Product {} has no valid associated entity (Classes, MockExam, or EducationPackage)", productInput);
                return new Result<>(false, 5005, "Ürün için geçerli bir içerik bulunamadı: " + productInput);
            }
        }
        try {
            if (totalAmount == 0) {
                for (ShoppingCart cartItem : shoppingCarts) {
                    activateSubscriptionService.activateSubscription(request.getStudentId(), cartItem, "free");
                }
                return new Result<>(true, 2000, "İşlem başarılı.");
            }
            return paymentService.generatePaymentToken(request, shoppingCarts, totalAmount);
        } catch (Exception e) {
            log.error("Payment processing error for student {}: {}", request.getStudentId(), e.getMessage(), e);
            return new Result<>(false, 5005, "Ödeme işlemi sırasında hata oluştu: " + e.getMessage());
        }
    }
    @Override
    public DataResult<?> getTest(GetUserRequest request) {
        List<Integer> tests = studentTestDao.getStudentTest(request.getId());
        if (tests == null || tests.isEmpty()) {
            return new DataResult<>(null, false, 5005);
        }
        return new DataResult<>(tests, true, 200);
    }
    @Transactional
    @Override
    public Result<?> completeTheTest(StudentTestRequest studentTestRequest) {
        StudentTest studentTest = studentTestDao.findByStudentAndTest(
                studentTestRequest.getStudentId(),
                studentTestRequest.getTestId());

        if (studentTest == null) {
            studentTest = new StudentTest();
            studentTest.setTest(testDao.getById(studentTestRequest.getTestId()));
            studentTest.setUserStudent(userDao.getUserById(studentTestRequest.getStudentId()));
            studentTest = studentTestDao.save(studentTest);
        }
        for (StudentQuestionsInput answer : studentTestRequest.getAnswers()) {
            StudentQuestion existingQuestion = studentQuestionDao.findByStudentAndQuestion(
                    studentTestRequest.getStudentId(),
                    answer.getQuestionId());
            if (existingQuestion != null) {
                studentQuestionDao.deleteById(existingQuestion.getId());
            }
            StudentQuestion studentQuestion = new StudentQuestion();
            studentQuestion.setQuestion(questionDao.getById(answer.getQuestionId()));
            studentQuestion.setAnswer(CorrectOption.valueOf(answer.getAnswer().toUpperCase()));
            studentQuestion.setStudentTest(studentTest);
            studentQuestionDao.save(studentQuestion);
        }
        studentTestScores(studentTestRequest);
        return new Result<>(true, 200);
    }
    @Override
    @Cacheable(value = STUDENTS)
    public DataResult<?> getStudents() {
        List<User> students = userDao.findAllByRole(Roles.STUDENT);
        if (students.isEmpty())
            return new DataResult<>(null, true, 200);
        List<GetAllStudents> responses = students.stream().map(
                student -> GetAllStudents.builder()
                        .id(student.getId())
                        .firstName(student.getFirstName())
                        .lastName(student.getLastName())
                        .email(student.getEmail())
                        .pictureUrl(student.getPictureUrl())
                        .createdDate(student.getCreatedAt())
                        .build()
        ).collect(Collectors.toList());
        return new DataResult<>(responses, true, 200);
    }
    @Override
    public DataResult<List<Map<String, Object>>> getSubscriptionTests(GetUserRequest request) {
        List<Map<String, Object>> rawData = studentTeacherDao.getTeacherTestsByStudentId(request.getId());

        // Group by teacherId
        Map<UUID, Map<String, Object>> teacherMap = new HashMap<>();

        for (Map<String, Object> row : rawData) {
            UUID teacherId = (UUID) row.get("teacherId");

            teacherMap.computeIfAbsent(teacherId, k -> {
                Map<String, Object> teacherData = new HashMap<>();
                teacherData.put("teacherId", teacherId);
                teacherData.put("nickName", row.get("nickName"));
                teacherData.put("exams", new HashSet<>());
                teacherData.put("tests", new ArrayList<Map<String, Object>>());
                teacherData.put("testCount", 0);
                return teacherData;
            });

            Map<String, Object> teacherData = teacherMap.get(teacherId);

            // Add exam name
            ((Set<String>) teacherData.get("exams")).add((String) row.get("examName"));

            if (row.get("testId") != null && !(Boolean) row.get("draft")) {
                // Add test data
                Map<String, Object> testData = new HashMap<>();
                testData.put("id", row.get("testId"));
                testData.put("title", row.get("title"));
                testData.put("draft", row.get("draft"));
                testData.put("questionCount", row.get("questionCount"));
                testData.put("subject", row.get("subject"));

                List<Map<String, Object>> tests = (List<Map<String, Object>>) teacherData.get("tests");
                if (tests.stream().noneMatch(t -> t.get("id").equals(testData.get("id")))) {
                    tests.add(testData);
                    teacherData.put("testCount", ((Integer) teacherData.get("testCount")) + 1);
                }
            }
        }
        return new DataResult<>(teacherMap.values().stream()
                .map(teacherData -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("teacherId", teacherData.get("teacherId"));
                    response.put("testCount", teacherData.get("testCount"));
                    response.put("nickName", teacherData.get("nickName"));
                    response.put("exams", new ArrayList<>((Set<String>) teacherData.get("exams")));
                    response.put("tests", teacherData.get("tests"));
                    return response;
                })
                .collect(Collectors.toList()), true, 200);
    }
    @Override
    public DataResult<List<StudentSubscriptions>> getAllSubscriptions(GetUserRequest request) {
        List<StudentTeacher> data = studentTeacherDao.findAllByUserStudentIdAndSubscriptionStatus(request.getId(),true);

        List<StudentSubscriptions> response = data.stream().map(
                subscription -> {
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime earlier = now.isBefore(subscription.getSubscription().getEndDate()) ? now : subscription.getSubscription().getEndDate();
                    LocalDateTime later = now.isBefore(subscription.getSubscription().getEndDate()) ? subscription.getSubscription().getEndDate() : now;
                    long days = ChronoUnit.DAYS.between(earlier, later);
                    long hours = ChronoUnit.HOURS.between(earlier.plusDays(days), later);
                    long minutes = ChronoUnit.MINUTES.between(earlier.plusDays(days).plusHours(hours), later);
                    LocalDateTime currentTimestamp = now.minusHours(1);
                    String durationDay = (days == 0 ? "" : days + " gün ") +
                            (hours == 0 ? "" : hours + " saat ") +
                            (minutes == 0 && (days > 0 || hours > 0) ? "" : minutes + " dakika");


                    List<StudentMeetingTimeOutput> meetingTimes = teacherClassTimeDao
                            .findByClassesId(subscription.getSubscription().getClasses().getId(), currentTimestamp)
                            .stream()
                            .map(classTime -> {
                                Optional<Meeting> meetingOpt = meetingDao.findByTeacherClassTimesId(classTime.getId());
                                boolean isActive = meetingOpt.isPresent() && meetingOpt.get().isActive();
                                Integer meetingId = null;

                                if (isActive) {
                                    meetingId = Math.toIntExact(meetingOpt.get().getId());
                                }

                                return StudentMeetingTimeOutput.builder()
                                        .id(classTime.getId())
                                        .time(classTime.getDate())
                                        .meetingStatus(isActive)
                                        .meetingId(meetingId)
                                        .build();
                            })
                            .toList();

                    return new StudentSubscriptions(
                            subscription.getId(),
                            subscription.getUserTeacher().getId(),
                            subscription.getUserTeacher().getNickName(),
                            subscription.getSubscription().getSubscriptionType().getName(),
                            subscription.getSubscription().getSubscriptionType().getDescription(),
                            durationDay,
                            subscription.getUserTeacher().getPictureUrl(),
                            subscription.getSubscription().getStartDate(),
                            subscription.getSubscription().getEndDate(),
                            subscription.getSubscription().getClasses().getClassName(),
                            subscription.getSubscription().getClasses().getSubExam().getName(),
                            teacherLessonDao.findFirstByUserTeacherId(subscription.getUserTeacher().getId()).get().getLessonExam().getLesson().getName(),
                            meetingTimes
                            );
                }).collect(Collectors.toList());

        return new DataResult<>(response, true, 200);
    }
    public String getClientIp(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        // Birden fazla IP adresi varsa ilkini al
        if (ipAddress != null && ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        return ipAddress;
    }
    @CacheEvict(value = STUDENTS, allEntries = true)
    @Transactional
    @Override
    public Result<String> updateInformation(UpdateStudentInformationRequest request) {
        Optional<User> user = userDao.findById(request.getId());
        if(user.isEmpty())
            return new Result<>(false, 5005, "Geçersiz kullanıcı!");
        if (userDao.controlEmail(request.getId(), request.getEmail()) != null) {
            return new Result<>(false, 5005, "Bu email adresi başka bir kullanıcıya ait.");
        }
        user.get().setFirstName(request.getFirstName().trim());
        user.get().setLastName(request.getLastName().trim());
        user.get().setEmail(request.getEmail().trim());
        user.get().setAddress(request.getAddress().trim());
        userDao.save(user.get());
        entityManager.flush();
        entityManager.clear();

        User updatedUser = userDao.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
        UserResponseDto userResponseDto = UserResponseDto.builder()
                .nickName(updatedUser.getNickName())
                .email(updatedUser.getEmail())
                .firstName(updatedUser.getFirstName())
                .lastName(updatedUser.getLastName())
                .id(updatedUser.getId())
                .role(updatedUser.getRole().toString())
                .build();
        String newToken = jwtService.generateToken(userResponseDto);
        return new Result<>(true, 200, newToken);
    }
    @Override
    public DataResult<StudentInformationResponse> getInformation(GetUserRequest request) {
        StudentInformationResponse response = userDao.studentInformation(request.getId());
        return new DataResult<>(new StudentInformationResponse(
                response.firstName(),
                response.lastName(),
                response.email(),
                mask.maskPhone(response.phoneNumber()),
                response.address()
        ), true, 200);
    }
    @Override
    @Transactional
    public Result<String> updatePhoneNumber(UpdatePhoneNumberRequest request) {
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        user.get().setPhoneNumber(request.getPhoneNumber().trim());
        userDao.save(user.get());
        return new Result<>(true, 200);
    }
    @Override
    public DataResult<StudentGeneralScoresResponse> generalScore() {
        if(currentUserService.getCurrentUserId() == null)
            return new DataResult<>(false,5005,"Geçersiz kullanıcı!");

        Optional<StudentGeneralScores> studentGeneralScore = studentGeneralScoreDao.findByUsersId(currentUserService.getCurrentUserId());
        if(studentGeneralScore.isEmpty())
            return new DataResult<>(null,true,200);
        StudentGeneralScoresResponse response = StudentGeneralScoresResponse.builder()
                .overallSuccessRate(studentGeneralScore.get().getOverallSuccessRate())
                .generalRank(studentGeneralScoreDao.findStudentRankingByUserId(currentUserService.getCurrentUserId()).get())
                .usersCount((long) studentGeneralScoreDao.findAll().size())
                .testCount(studentGeneralScore.get().getTestCount())
                .mockExamCount(studentGeneralScore.get().getMockExamCount())
                .questionCount(studentGeneralScore.get().getQuestionCount())
                .correctAnswer(studentGeneralScore.get().getCorrectAnswer())
                .wrongAnswer(studentGeneralScore.get().getWrongAnswer())
                .blankAnswer(studentGeneralScore.get().getBlankAnswer())
                .build();
        return new DataResult<>(response,true,200);
    }
    private Result<Double> subscriptionClasses(UUID studentId, ShoppingCart shoppingCart) {
        Optional<Classes> classes = classesDao.findById(shoppingCart.getClasses().getId());
        if(classes.isEmpty())
            return new Result<>(false, 5005, "Geçersiz sınıf.");

        SubscriptionType subscriptionType = subscriptionTypeDao.findByClassType(classes.get().getClassType()).get();
        if (!classes.get().isNewSubscriptions())
            return new Result<>(false, 5005, String.format("%s sınıfına yeni kayıt alınmamaktadır.", classes.get().getClassName()));

        StudentTeacher existingSubscription = studentTeacherDao.control(studentId, classes.get().getUser().getId(), classes.get().getId());
        if (existingSubscription != null && existingSubscription.getSubscription().isStatus())
            return new Result<>(false, 5005, "Bu sınıfa ait aktif aboneliğiniz bulunmaktadır");

        if (ClassType.INDIVIDUAL.equals(classes.get().getClassType())) {
            if (shoppingCart.getNotes().isEmpty() || shoppingCart.getNotes().isBlank())
                return new Result<>(false, 5005, "Bireysel sınıflara başvuru yaparken öğretmene eğitim içeriği için not bırakmalısınız.");
        } else if (ClassType.GROUP.equals(classes.get().getClassType())) {
            shoppingCart.setNotes("");
        }

        double price = subscriptionType.getPrice() * teacherClassTimeDao.findAllByClassesId(classes.get().getId()).size();

        if (subscriptionType.getDiscounts() != null && shoppingCart.getCoupons() == null) {
            price = price - (price * subscriptionType.getDiscounts().getProportion() / 100);
        } else if (shoppingCart.getCoupons() != null) {
            price = 0;
        }
        return new Result<>(true, 200, "Başarılı", price);
    }
    private Result<Double> subscriptionMockExam(UUID studentId, ShoppingCart shoppingCart) {
        Optional<MockExam> mockExam = mockExamDao.findById(shoppingCart.getMockExam().getId());
        if(mockExam.isEmpty())
            return new Result<>(false, 5005, "Geçersiz deneme sınavı.");

        if (!mockExam.get().isNewSubscription())
            return new Result<>(false, 5005, String.format("%s deneme sınavına yeni kayıt alınmamaktadır.", mockExam.get().getName()));

        Optional<StudentMockExam> studentMockExam = studentMockExamDao.findByUsersIdAndMockExamId(studentId,mockExam.get().getId());
        if (studentMockExam.isPresent())
            return new Result<>(false, 5005, "Bu deneme sınavına aktif aboneliğiniz bulunmaktadır");

        double price = mockExam.get().getPrice();

        return new Result<>(true, 200, "Başarılı", price);
    }
    private Result<Double> subscriptionEducationPackage(UUID studentId, ShoppingCart shoppingCart) {
        Optional<EducationPackage> educationPackage = educationPackageDao.findById(shoppingCart.getEducationPackage().getId());
        if(educationPackage.isEmpty())
            return new Result<>(false, 5005, "Geçersiz eğitim paketi.");

        if (educationPackage.get().getQuota() <= educationPackageSubscriptionDao.findAllByEducationPackageId(educationPackage.get().getId()).size())
            return new Result<>(false, 5005, String.format("%s eğitim paketine yeni kayıt alınmamaktadır.", educationPackage.get().getPackageName()));

        Optional<EducationPackageSubscription> educationPackageSubscription = educationPackageSubscriptionDao.findByUsersIdAndEducationPackageId(studentId,educationPackage.get().getId());
        if (educationPackageSubscription.isPresent())
            return new Result<>(false, 5005, String.format("%s eğitim paketine aktif aboneliğiniz bulunmaktadır",educationPackage.get().getPackageName()));

        double price = educationPackage.get().getPrice();

        return new Result<>(true, 200, "Başarılı", price);
    }
    private void studentTestScores(StudentTestRequest request){
        int correctCount=0;
        int inCorrectCount=0;
        int blankCorrectCount=0;
        List<Question> questions = questionDao.findAllByTestId(request.getTestId());
        Map<Integer, CorrectOption> studentAnswers = request.getAnswers().stream()
                .collect(Collectors.toMap(
                        StudentQuestionsInput::getQuestionId,
                        answer -> {
                            try {
                                return CorrectOption.valueOf(answer.getAnswer().toUpperCase());
                            } catch (IllegalArgumentException e) {
                                return null;
                            }
                        }
                ));
        for(Question question : questions){
            CorrectOption answer = studentAnswers.get(question.getId());

            if(answer == null) {
                blankCorrectCount += 1;
            } else if(question.getCorrectOption() == answer) {
                correctCount += 1;
            } else {
                inCorrectCount += 1;
            }
        }
        StudentTestScores studentTestScores = StudentTestScores.builder()
                .studentTest(studentTestDao.findByTestId(request.getTestId()).get())
                .correctCount((long)correctCount)
                .inCorrectCount((long)inCorrectCount)
                .blankCorrectCount((long)blankCorrectCount)
                .build();
        studentTestScoresDao.save(studentTestScores);
        double successRate = (double) (correctCount * 100) / (correctCount+inCorrectCount+blankCorrectCount);
        ScoreAndNetResponse scoreAndNetResponse = new ScoreAndNetResponse(successRate,0,correctCount,inCorrectCount,blankCorrectCount);
        studentGeneralScores(userDao.getUserById(request.getStudentId()),scoreAndNetResponse);

    }
    private void studentGeneralScores(User user, ScoreAndNetResponse response){
        Optional<StudentGeneralScores> studentGeneralScores = studentGeneralScoreDao.findByUsersId(currentUserService.getCurrentUserId());
        int questionCount = response.correctCount()+response.inCorrectCount()+response.blankCount();
        double successRate = (double) (response.correctCount() * 100) /questionCount;
        if(studentGeneralScores.isPresent()){
            studentGeneralScores.get().setOverallSuccessRate((studentGeneralScores.get().getOverallSuccessRate() + successRate) / (studentGeneralScores.get().getMockExamCount() + studentGeneralScores.get().getTestCount()));
            studentGeneralScores.get().setTestCount(studentGeneralScores.get().getTestCount() + 1);
            studentGeneralScores.get().setQuestionCount(studentGeneralScores.get().getQuestionCount() + questionCount);
            studentGeneralScores.get().setCorrectAnswer(studentGeneralScores.get().getCorrectAnswer() + response.correctCount());
            studentGeneralScores.get().setWrongAnswer(studentGeneralScores.get().getWrongAnswer() + response.inCorrectCount());
            studentGeneralScores.get().setBlankAnswer(studentGeneralScores.get().getBlankAnswer() + response.blankCount());
            studentGeneralScoreDao.saveAndFlush(studentGeneralScores.get());
        } else {
            StudentGeneralScores scores = StudentGeneralScores.builder()
                    .users(user)
                    .overallSuccessRate(successRate)
                    .testCount(1L)
                    .questionCount(questionCount)
                    .correctAnswer(response.correctCount())
                    .wrongAnswer(response.inCorrectCount())
                    .blankAnswer(response.blankCount())
                    .build();
            studentGeneralScoreDao.saveAndFlush(scores);
        }
    }
}
