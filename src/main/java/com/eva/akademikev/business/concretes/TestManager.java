package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.TestService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.*;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.services.concretes.MockExamService;
import com.eva.akademikev.types.dtos.input.CreateQuestionInput;
import com.eva.akademikev.types.dtos.input.StudentMockExamQuestionInput;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.*;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.eva.akademikev.config.CacheConstants.*;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TestManager implements TestService {
    private final TestDao testDao;
    private final QuestionDao questionDao;
    private final TeacherLessonSubjectDao teacherLessonSubjectDao;
    private final CurrentUserService currentUserService;
    private final StudentTeacherDao studentTeacherDao;
    private final UserDao userDao;
    private final StudentTestDao studentTestDao;
    private final StudentQuestionDao studentQuestionDao;
    private final MockExamService mockExamService;
    private final MockExamDao mockExamDao;
    private final MockExamQuestionDao mockExamQuestionDao;
    private final StudentMockExamDao studentMockExamDao;
    private final ShoppingCartDao shoppingCartDao;
    private final StudentMockExamQuestionDao studentMockExamQuestionDao;
    private final SubExamDao subExamDao;
    private final StudentMockExamScoresDao studentMockExamScoresDao;
    private final StudentGeneralScoreDao studentGeneralScoreDao;
    private final TeacherLessonDao teacherLessonDao;
    private final StudentTestScoresDao studentTestScoresDao;
    @Transactional
    @Override
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER}, allEntries = true)
    public Result<?> create(CreateTestRequest createTestRequest) {
        if (!userDao.getUserById(currentUserService.getCurrentUserId()).getSuperActivate())
            return new Result<>(false, 5005, "Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        if (!createTestRequest.isDraft()) {
            int questionCount = createTestRequest.getQuestions().size();
            if (questionCount < 10 || questionCount > 20) {
                return new Result<>(false, 5006, "Testi yayınlayabilmek için en az 10 en fazla 20 soru eklemelisiniz.");
            }
        }
        Test test = new Test();
        test.setDraft(createTestRequest.isDraft());
        test.setDescription(createTestRequest.getDescription().trim());
        test.setTeacherLessonSubjectId(teacherLessonSubjectDao.getById(createTestRequest.getSubjectId()));
        test.setTitle(createTestRequest.getTitle().trim());
        testDao.save(test);

        List<CreateQuestionInput> questionRequests = createTestRequest.getQuestions();
        for (CreateQuestionInput questionRequest : questionRequests) {
            if (questionRequest.getQuestion() == null && questionRequest.getQuestion().isEmpty()) {
                return new Result<>(false, 5005, questionRequest.getIndex() + ". soruyu kontrol ediniz.");
            } else {
                Question question = new Question();
                question.setTest(test);
                question.setCorrectOption(CorrectOption.valueOf(questionRequest.getCorrectOption().toUpperCase().trim()));
                question.setIndex(questionRequest.getIndex());
                question.setQuestion(questionRequest.getQuestion().trim());
                question.setOptionA(questionRequest.getOptionA().trim());
                question.setOptionB(questionRequest.getOptionB().trim());
                question.setOptionC(questionRequest.getOptionC().trim());
                question.setOptionD(questionRequest.getOptionD().trim());
                question.setOptionE(questionRequest.getOptionE().trim());
                question.setTypeA(questionRequest.getTypeA().trim());
                question.setTypeB(questionRequest.getTypeB().trim());
                question.setTypeC(questionRequest.getTypeC().trim());
                question.setTypeD(questionRequest.getTypeD().trim());
                question.setTypeE(questionRequest.getTypeE().trim());
                question.setTypeQuestion(questionRequest.getQuestionType().trim());
                questionDao.save(question);
            }
        }
        return new Result<>(true, 200);
    }
    @Override
    public DataResult<?> getTests(GetTeacherTestRequest request) {
        UUID requestID = currentUserService.getCurrentUserId();
        final Boolean subscription = studentTeacherDao.findByStudentAndTeacher(requestID, request.getId()) != null
                || requestID.equals(request.getId());

        User teacher = userDao.getUserById(request.getId());

        // Temel öğretmen yanıtını oluşturalım
        TeacherTestOutput response = new TeacherTestOutput();
        response.setNickName(teacher.getNickName());
        response.setExamNames(new HashSet<>());
        response.setTests(new ArrayList<>());
        response.setSubscription(subscription);
        response.setTestCount(0);

        // Öğretmenin testleri varsa ekleyelim
        List<Object[]> tests = testDao.getTeacherAllTest(request.getId(), request.isDraft());

        if (tests != null && !tests.isEmpty()) {
            for (Object[] test : tests) {
                String examName = (String) test[8];
                int testId = (int) test[0];
                String title = (String) test[1];
                boolean draft = (boolean) test[2];
                long questionCount = (long) test[4];
                String subject = (String) test[7];
                int subjectId = (int) test[9];

                // Sınav adını ekle
                response.getExamNames().add(examName);
                boolean status = false;
                if(studentTestDao.findByTestId(testId).isPresent())
                    status = true;
                // Testi ekle
                response.getTests().add(new TeacherTestParameterOutput(
                        testId, title, draft, questionCount, subject, subjectId,status
                ));
            }

            // Test sayısını güncelle
            response.setTestCount(response.getTests().size());
        }

        List<TeacherTestOutput> teacherTestResponse = new ArrayList<>();
        teacherTestResponse.add(response);

        return new DataResult<>(teacherTestResponse, true, 200);
    }
    @Transactional
    @Override
    public Result<String> updateTest(UpdateTestRequest updateTestRequest) {
        if (!userDao.getUserById(currentUserService.getCurrentUserId()).getSuperActivate())
            return new Result<>(false, 5005, "Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        List<StudentTest> studentTests = studentTestDao.findAllByTestId(updateTestRequest.getId());
        Optional<Test> test = testDao.findById(updateTestRequest.getId());
        if(test.isEmpty())
            return new Result<>(false,5005,"Geçersiz test!");
        test.get().setTitle(updateTestRequest.getTitle().trim());
        test.get().setDescription(updateTestRequest.getDescription());
        test.get().setDraft(!test.get().isDraft());
        test.get().setTeacherLessonSubjectId(teacherLessonSubjectDao.findById(updateTestRequest.getSubjectId()).get());
        testDao.save(test.get());
        if(!studentTests.isEmpty()){
            return new Result<>(true,200,"Bu testin sorularını güncelleyemezsiniz! Bu testi tamamlamış kullanıcılar mevcut! Testin açıklama, başlık, konusu ve yayın durumunu değiştirilebilir.");
        }

        if (!updateTestRequest.isDraft()) {
            int questionCount = updateTestRequest.getQuestions().size();
            if (questionCount < 10 || questionCount > 20) {
                return new Result<>(false, 5005, "Testi yayınlayabilmek için en az 10 en fazla 20 soru eklemelisiniz.");
            }
        }
        questionDao.deleteAllByTestId(test.get().getId());

        for (CreateQuestionInput index : updateTestRequest.getQuestions()) {
            Question question = new Question();
            question.setQuestion(index.getQuestion().trim());
            question.setTest(test.get());
            question.setQuestion(index.getQuestion().trim());
            question.setOptionA(index.getOptionA().trim());
            question.setOptionB(index.getOptionB().trim());
            question.setOptionC(index.getOptionC().trim());
            question.setOptionD(index.getOptionD().trim());
            question.setOptionE(index.getOptionE().trim());
            question.setIndex(index.getIndex());
            question.setTypeA(index.getTypeA().trim());
            question.setTypeB(index.getTypeB().trim());
            question.setTypeC(index.getTypeC().trim());
            question.setTypeD(index.getTypeD().trim());
            question.setTypeE(index.getTypeE().trim());
            question.setTypeQuestion(index.getQuestionType().trim());
            question.setCorrectOption(CorrectOption.valueOf(index.getCorrectOption().toUpperCase().trim()));
            questionDao.save(question);
        }
        return new Result<>(true, 200);
    }
    @Override
    public DataResult<?> getTest(int id) {
        if (Roles.STUDENT.toString().equals(currentUserService.getCurrentUserRole())) {
            UUID teacherId = testDao.getById(id).getTeacherLessonSubjectId().getTeacherLesson().getUserTeacher().getId();
            if (studentTeacherDao.findByStudentAndTeacher(currentUserService.getCurrentUserId(), teacherId) == null) {
                return new DataResult<>(null, false, 5005);
            } else {
                return getTestMethod(id);
            }
        } else if (Roles.TEACHER.toString().equals(currentUserService.getCurrentUserRole())) {
            UUID tester = testDao.getById(id).getTeacherLessonSubjectId().getTeacherLesson().getUserTeacher().getId();
            if (!tester.equals(currentUserService.getCurrentUserId())) {
                return new DataResult<Object>(null, false, 5006);
            }
        }
        return getTestMethod(id);
    }
    @Override
    @Transactional
    public Result<String> delete(int id) {
        if (!userDao.getUserById(currentUserService.getCurrentUserId()).getSuperActivate())
            return new Result<>(false, 5005, "Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        Optional<Test> test = testDao.findById(id);
        if (test.isEmpty())
            return new Result<>(false, 5005, "Geçersiz test");
        if (!test.get().isDraft())
            return new Result<>(false, 5005, "Bu test yayınlanmış.");
        if(!studentTestDao.findAllByTestId(id).isEmpty()){
            return new Result<>(false,5005,"Bu testi silemezsiniz. Bu teste abone öğrenciler var!");
        }
        questionDao.deleteAllByTestId(id);
        testDao.delete(test.get());
        return new Result<>(true, 200);
    }
    @Override
    @Transactional
    public Result<String> updateTestDraft(int id) {
        if (!userDao.getUserById(currentUserService.getCurrentUserId()).getSuperActivate())
            return new Result<>(false, 5005, "Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        Optional<Test> test = testDao.findById(id);
        if (test.isEmpty()) {
            return new Result<>(false, 5005, "Test bulunamadı.");
        }
        test.get().setDraft(true);
        testDao.save(test.get());
        return new Result<>(true, 200);
    }
    @Override
    public DataResult<List<AllTestScoresOutput>> studentGetAllTestScores() {
        if(currentUserService.getCurrentUserId() == null || userDao.findById(currentUserService.getCurrentUserId()).isEmpty())
            return new DataResult<>(false,5005,"Geçersiz kullanıcı!");
        List<StudentTestScores> data = studentTestScoresDao.findAllByStudentTestUserStudentId(currentUserService.getCurrentUserId());
        if(data.isEmpty())
            return new DataResult<>(null,true,200);
        List<AllTestScoresOutput> outputs = data.stream().map(
                index->new AllTestScoresOutput(
                        index.getStudentTest().getTest().getId(),
                        index.getStudentTest().getTest().getTitle(),
                        index.getStudentTest().getTest().getDescription(),
                        index.getStudentTest().getTest().getTeacherLessonSubjectId().getTeacherLesson().getUserTeacher().getNickName(),
                        index.getStudentTest().getTest().getTeacherLessonSubjectId().getName(),
                        (double) ((index.getCorrectCount()*100)/(index.getCorrectCount()+ index.getInCorrectCount()+index.getBlankCorrectCount()))
                )
        ).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
    @Override
    public DataResult<List<CheckTestResultOutput>> checkTestResult(Integer id) {
        if(currentUserService.getCurrentUserId() == null || userDao.findById(currentUserService.getCurrentUserId()).isEmpty())
            return new DataResult<>(false,5005,"Geçersiz kullanıcı!");
        if(id == null || studentTestDao.findByTestId(id).isEmpty())
            return new DataResult<>(false,5005,"Geçersiz test!");
        List<StudentQuestion> studentQuestion = studentQuestionDao.findAllByStudentTestTestId(id);
        if(studentQuestion.isEmpty())
            return new DataResult<>(null,true,5005);
        List<CheckTestResultOutput> outputs = studentQuestionDao.findAllByStudentTestUserStudentIdAndStudentTestTestId(currentUserService.getCurrentUserId(),id).stream()
                .map(index->new CheckTestResultOutput(
                        index.getQuestion().getId(),
                        index.getQuestion().getIndex(),
                        index.getQuestion().getCorrectOption(),
                        index.getAnswer().toString()
                )).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
    @Override
    public DataResult<List<StudentGetAllTestResponse>> studentGetAllTest() {
        if(currentUserService.getCurrentUserId() == null || userDao.findById(currentUserService.getCurrentUserId()).isEmpty())
            return new DataResult<>(false, 5005, "Geçersiz kullanıcı bilgisi.");

        UUID userId = currentUserService.getCurrentUserId();

        List<StudentTeacher> studentTeachers = studentTeacherDao.findLatestActiveSubscriptionsPerTeacher(userId);

        List<StudentGetAllTestResponse> testResponses = new ArrayList<>();

        for (StudentTeacher studentTeacher : studentTeachers) {
            UUID teacherId = studentTeacher.getUserTeacher().getId();
            String nickName = studentTeacher.getUserTeacher().getNickName();

            long testCount = testDao.countTestsByTeacherIdAndDraft(teacherId);

            String lessonName = "";
            List<TeacherLesson> teacherLessons = teacherLessonDao.findAllByUserTeacherId(teacherId);
            if (!teacherLessons.isEmpty()) {
                lessonName = teacherLessons.get(0).getLessonExam().getLesson().getName();
            }

            StudentGetAllTestResponse response = StudentGetAllTestResponse.builder()
                    .teacherId(teacherId)
                    .nickName(nickName)
                    .lessonName(lessonName)
                    .testCount(testCount)
                    .build();

            testResponses.add(response);
        }

        return new DataResult<>(testResponses, true, 200);
    }
    //
    // Mock Exam
    //
    @Override
    public Result<String> createTesting(MockExamRequest request) {
        if (request.getAcademicTrackType() != null && !request.getAcademicTrackType().isEmpty() && !AcademicTrackTypeEnum.contains(request.getAcademicTrackType()))
            return new Result<>(false, 5005, "Geçersiz alan bilgisi.");

        if (request.getFile().isEmpty()) {
            return new Result<>(false, 5005, "Dosya yüklenmedi.");
        }

        if (!Objects.requireNonNull(request.getFile().getOriginalFilename()).endsWith(".json")) {
            return new Result<>(false, 5005, "Sadece JSON dosyaları kabul edilir.");
        }
        return mockExamService.createTestingFromJson(request);
    }
    @Override
    public DataResult<List<MockExamOutput>> getMockExams() {
        List<MockExam> mockExams = mockExamDao.findAllByStatus(true);
        if (Roles.ADMIN.toString().equals(currentUserService.getCurrentUserRole()))
            mockExams = mockExamDao.findAll();

        List<MockExamOutput> responses = mockExams.stream()
                .filter(index -> {
                    if (!Roles.STUDENT.toString().equals(currentUserService.getCurrentUserRole())) {
                        return true;
                    }
                    Optional<StudentMockExam> studentMockExam = studentMockExamDao.findByUsersIdAndMockExamId(currentUserService.getCurrentUserId(), index.getId());
                    return studentMockExam.isEmpty() && index.isNewSubscription() || studentMockExam.isPresent();
                })
                .map(index -> {
                    ProductStatusEnum productStatus = ProductStatusEnum.NONE;
                    if (Roles.STUDENT.toString().equals(currentUserService.getCurrentUserRole())) {
                        if (!studentMockExamQuestionDao.findAllByStudentMockExamMockExamIdAndStudentMockExamUsersId(index.getId(), currentUserService.getCurrentUserId()).isEmpty()) {
                            productStatus = ProductStatusEnum.COMPLETED;
                        } else if (studentMockExamDao.findByUsersIdAndMockExamId(currentUserService.getCurrentUserId(), index.getId()).isPresent()) {
                            productStatus = ProductStatusEnum.SUBSCRIPTION;
                        } else if (shoppingCartDao.findByUsersIdAndMockExamId(currentUserService.getCurrentUserId(), index.getId()).isPresent()) {
                            productStatus = ProductStatusEnum.BASKET;
                        }
                    }
                    return new MockExamOutput(
                            index.getId(),
                            index.getName(),
                            index.getDifficulty(),
                            AcademicTrackTypeEnum.valueOf(index.getTargetArea()).getValue(),
                            index.isStatus(),
                            (long) mockExamQuestionDao.findAllByMockExamId(index.getId()).size(),
                            index.getDuration(),
                            productStatus,
                            index.getPrice(),
                            index.isNewSubscription()
                    );
                })
                .collect(Collectors.toList());
        return new DataResult<>(responses, true, 200);
    }
    @Override
    public Result<String> updateMockExamStatus(UUID id) {
        Optional<MockExam> mockExam = mockExamDao.findById(id);
        if (mockExam.isEmpty())
            return new Result<>(false, 5005, "Geçersiz deneme sınavı.");
        if (mockExam.get().isStatus()) {
            List<StudentMockExam> studentMockExams = studentMockExamDao.findAllByMockExamId(id);
            if (studentMockExams.isEmpty()) {
                mockExam.get().setStatus(false);
                mockExamDao.save(mockExam.get());
                return new Result<>(true, 200, "Deneme sınavı yayından kaldırıldı.");
            } else {
                return new Result<>(false, 5005, "Bu deneme sınavını yayından kaldıramazsınız. Bu deneme sınavına abone kullanıcılar mevcut.");
            }
        }
        mockExam.get().setStatus(true);
        mockExamDao.save(mockExam.get());
        return new Result<>(true, 200, "Deneme sınavı başarılı bir şekilde yayınlanmıştır.");
    }
    @Override
    public DataResult<List<MockExamQuestionOutput>> getMockExam(UUID id) {
        List<MockExamQuestion> mockExamQuestions = mockExamQuestionDao.findAllByMockExamIdOrderByIdAsc(id);
        if (id == null || mockExamQuestions.isEmpty()) {
            return new DataResult<>(false, 5005, "Geçersiz deneme sınavı!");
        }
        if (Roles.STUDENT.toString().equals(currentUserService.getCurrentUserRole())) {
            mockExamQuestions = mockExamQuestionDao.findAllByMockExamIdAndMockExamStatusOrderByIdAsc(id, true);
            if (studentMockExamDao.findByMockExamIdAndUsersId(id, currentUserService.getCurrentUserId()).isPresent()) {
                List<MockExamQuestionOutput> responses = mockExamQuestions.stream().map(
                        index -> new MockExamQuestionOutput(
                                index.getId(),
                                index.getQuestion(),
                                index.getOptionA(),
                                index.getOptionB(),
                                index.getOptionC(),
                                index.getOptionD(),
                                index.getOptionE(),
                                null,
                                index.getExplanation(),
                                index.getLesson(),
                                index.getSubjects()
                        )
                ).collect(Collectors.toList());
                return new DataResult<>(responses, true, 200);
            }
            return new DataResult<>(false, 5005, "Bu deneme sınavına abone değilsiniz.");
        } else if (Roles.ADMIN.toString().equals(currentUserService.getCurrentUserRole())) {
            List<MockExamQuestionOutput> responses = mockExamQuestions.stream().map(
                    index -> new MockExamQuestionOutput(
                            index.getId(),
                            index.getQuestion(),
                            index.getOptionA(),
                            index.getOptionB(),
                            index.getOptionC(),
                            index.getOptionD(),
                            index.getOptionE(),
                            index.getCorrectOption().toString(),
                            index.getExplanation(),
                            index.getLesson(),
                            index.getSubjects()
                    )
            ).collect(Collectors.toList());
            return new DataResult<>(responses, true, 200);
        }
        return new DataResult<>(false, 5005, "Geçersiz kullanıcı.");
    }
    @Transactional
    @Override
    public Result<String> mockExamQuestionUpdate(MockExamQuestionRequest request) {
        Optional<MockExamQuestion> mockExamQuestion = mockExamQuestionDao.findById(request.getId());
        if (mockExamQuestion.isEmpty())
            return new Result<>(false, 5005, "Geçersiz soru.");
        mockExamQuestion.get().setQuestion(request.getQuestion());
        mockExamQuestion.get().setOptionA(request.getOptionA());
        mockExamQuestion.get().setOptionB(request.getOptionB());
        mockExamQuestion.get().setOptionC(request.getOptionC());
        mockExamQuestion.get().setOptionD(request.getOptionD());
        mockExamQuestion.get().setOptionE(request.getOptionE());
        mockExamQuestion.get().setExplanation(request.getExplanation());
        mockExamQuestion.get().setLesson(request.getLesson());
        mockExamQuestion.get().setSubjects(request.getSubjects());
        mockExamQuestion.get().setCorrectOption(CorrectOption.valueOf(request.getCorrectOption()));
        mockExamQuestionDao.save(mockExamQuestion.get());
        return new Result<>(true, 200, "Soru güncellendi.");
    }
    @Override
    @Transactional
    public Result<String> mockExamNewSubscriptionUpdate(UUID id) {
        Optional<MockExam> mockExam = mockExamDao.findById(id);
        if (mockExam.isEmpty())
            return new Result<>(false, 5005, "Geçersiz deneme sınavı.");
        if (mockExam.get().isNewSubscription()) {
            shoppingCartDao.deleteAllByMockExamIdAndStatus(id, true);
            mockExam.get().setNewSubscription(false);
            mockExamDao.save(mockExam.get());
            return new Result<>(true, 200, "Deneme sınavı için yeni abonelikler kapatıldı.");
        }
        mockExam.get().setNewSubscription(true);
        mockExamDao.save(mockExam.get());
        return new Result<>(true, 200, "Deneme sınavı için yeni abonelikler açıldı.");
    }
    @Override
    @Transactional
    public Result<String> mockExamEnd(List<StudentMockExamQuestionInput> input) {
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        List<StudentMockExamQuestion> studentMockExamQuestions = input.stream().map(
                q -> {
                    MockExamQuestion mockExamQuestion = mockExamQuestionDao.findById(q.getQuestionId()).get();
                    return StudentMockExamQuestion.builder()
                            .mockExamQuestion(mockExamQuestion)
                            .studentMockExam(studentMockExamDao.findByMockExamIdAndUsersId(mockExamQuestion.getMockExam().getId(), currentUserService.getCurrentUserId()).get())
                            .correctOption(!q.getAnswer().isEmpty() || !q.getAnswer().isBlank() ? CorrectOption.valueOf(q.getAnswer()) : null)
                            .build();
                }
        ).collect(Collectors.toList());
        studentMockExamQuestionDao.saveAllAndFlush(studentMockExamQuestions);
        MockExamQuestion mockExamQuestion = mockExamQuestionDao.findById(input.get(0).getQuestionId()).get();
        Optional<StudentMockExam> studentMockExam = studentMockExamDao.findByMockExamIdAndUsersId(mockExamQuestion.getMockExam().getId(), currentUserService.getCurrentUserId());
        studentMockExam.get().setStatus(true);
        studentMockExamDao.saveAndFlush(studentMockExam.get());
        ScoreAndNetResponse result = calculateScoreWithWeights(input,ExamPointEnum.valueOf(mockExamQuestion.getMockExam().getSubExam().getExam().getName()));
        StudentMockExamScores studentMockExamScores = StudentMockExamScores.builder()
                .scores(result.score())
                .net(result.net())
                .studentMockExam(studentMockExam.get())
                .build();
        studentMockExamScoresDao.saveAndFlush(studentMockExamScores);
        // Öğrencinin genel skorunu hesapla
        StudentGeneralScores(user.get(),result);
        return new Result<>(true, 200, "Deneme sınavı tamamlandı. Sonuçlarınıza göz atabilirsiniz.");
    }
    @Override
    public DataResult<List<StudentMockExamAnswerOutput>> studentMockExamAnswer(UUID id) {
        if(mockExamDao.findById(id).isEmpty())
            return new DataResult<>(false,5005,"Deneme sınavı bulunamadı.");
        List<StudentMockExamAnswerOutput> studentMockExamQuestions = studentMockExamQuestionDao.findAllByStudentMockExamMockExamIdAndStudentMockExamUsersId(id,currentUserService.getCurrentUserId()).stream().map(
                index -> new StudentMockExamAnswerOutput(
                        index.getMockExamQuestion().getId(),
                        index.getMockExamQuestion().getCorrectOption().toString(),
                        index.getCorrectOption() == null ? null : index.getCorrectOption().toString()
                )
        ).collect(Collectors.toList());
        return new DataResult<>(studentMockExamQuestions,true,200);
    }
    @Override
    public Result<String> mockExamUpdate(MockExamUpdateRequest request) {
        if(request.getSubExamId() == 2 && request.getTargetArea() != null && !AcademicTrackTypeEnum.contains(request.getTargetArea()))
            return new Result<>(false, 5005, "Geçersiz alan bilgisi.");
        Optional<MockExam> mockExam = mockExamDao.findById(request.getId());
        if(mockExam.isPresent()){
            mockExam.get().setName(request.getName());
            mockExam.get().setDifficulty(request.getDifficulty());
            mockExam.get().setTargetArea(request.getTargetArea());
            mockExam.get().setDuration(request.getDuration());
            mockExam.get().setPrice(request.getPrice());
            mockExam.get().setSubExam(subExamDao.findById(request.getSubExamId()).get());
            mockExamDao.save(mockExam.get());
            return new Result<>(true,200,"Deneme sınavı bilgileri güncellendi!");
        }
        return new Result<>(false,5005,"Deneme sınavı bulunamdı!");
    }
    @Override
    public DataResult<StudentPerformanceResponse> studentMockExamPerformance(UUID id) {
        Optional<MockExam> mockExam = mockExamDao.findById(id);
        if (mockExam.isEmpty())
            return new DataResult<>(false, 5005, "Geçersiz deneme sınavı!");

        Optional<StudentMockExam> studentMockExam = studentMockExamDao.findByMockExamIdAndUsersId(id, currentUserService.getCurrentUserId());
        if (studentMockExam.isEmpty())
            return new DataResult<>(false, 5005, "Bu deneme sınavına abone değilsiniz!");

        if (!studentMockExam.get().isStatus())
            return new DataResult<>(false, 5005, "Bu deneme sınavını çözmediniz!");

        List<Object[]> scoresAndRanks = studentMockExamScoresDao.findScoresAndRankByStudentMockExamMockExamId(id);

        Object[] current = scoresAndRanks.stream()
                .filter(r -> ((Long) r[0]).equals(studentMockExam.get().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Öğrenci puanı bulunamadı!"));



        Long studentMockExamId = (Long) current[0];
        double score = ((Number) current[1]).doubleValue();
        double net = ((Number) current[2]).doubleValue();
        int rank = ((Number) current[3]).intValue();
        int totalParticipants = scoresAndRanks.size();
        int correctCount = 0;
        int incorrectCount = 0;
        int blankCount = 0;
        List<MockExamQuestion> questions = mockExamQuestionDao.findAllByMockExamId(studentMockExam.get().getMockExam().getId());
        for(MockExamQuestion question : questions){
            StudentMockExamQuestion studentMockExamQuestion = studentMockExamQuestionDao.findById(question.getId()).get();
            if(studentMockExamQuestion.getCorrectOption() == null)
                blankCount +=1;
             else if(question.getCorrectOption().equals(studentMockExamQuestion.getCorrectOption()))
                correctCount +=1;
            else
                incorrectCount +=1;

        }

        StudentPerformanceResponse response = StudentPerformanceResponse.builder()
                .studentMockExamId(studentMockExamId)
                .examName(mockExam.get().getName())
                .correctCount(correctCount)
                .incorrectCount(incorrectCount)
                .blankCount(blankCount)
                .scaledScore(score)
                .rank(rank)
                .netScore(net)
                .totalParticipants(totalParticipants)
                .build();

        return new DataResult<>(response, true, 200);
    }
    //
    // PRIVATE
    //
    private DataResult<?> getTestMethod(int id) {
        List<Object[]> tests = testDao.getTest(id);
        if (tests == null || tests.isEmpty()) {
            return new DataResult<>(null, false, 5005);
        }
        GetTestResponse response = new GetTestResponse();
        response.setId((Integer) tests.get(0)[0]);
        response.setTitle((String) tests.get(0)[1]);
        response.setDescription((String) tests.get(0)[2]);
        response.setDraft((Boolean) tests.get(0)[3]);
        response.setSubjectId((Integer) tests.get(0)[4]);
        if (tests.get(0)[5] != null) {
            List<GetQuestionOutput> questionResponses = tests.stream()
                    .map(row -> {
                        return new GetQuestionOutput(
                                (int) row[5],
                                (String) row[6],
                                (CorrectOption) row[7],
                                (String) row[8],
                                (String) row[9],
                                (String) row[10],
                                (String) row[11],
                                (String) row[12],
                                (String) row[14],
                                (String) row[15],
                                (String) row[16],
                                (String) row[17],
                                (String) row[18],
                                (String) row[19],
                                (int) row[13]
                        );
                    })
                    .collect(Collectors.toList());
            response.setQuestions(questionResponses);
        }
        return new DataResult<>(response, true, 200);
    }
    private ScoreAndNetResponse calculateScoreWithWeights(List<StudentMockExamQuestionInput> answers, ExamPointEnum examPointEnum) {
        Map<String, Double> weights = examPointEnum.getSubjectWeights();
        double incorrectPenalty = examPointEnum.getIncorrectPenalty();
        int correctCount = 0;
        int inCorrectCount = 0;
        int blankCount = 0;

        Map<String, Integer> correctCounts = new HashMap<>();
        Map<String, Integer> incorrectCounts = new HashMap<>();

        Map<Long, MockExamQuestion> questionMap = answers.stream()
                .map(StudentMockExamQuestionInput::getQuestionId)
                .distinct()
                .map(id -> mockExamQuestionDao.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Soru bulunamadı: " + id)))
                .collect(Collectors.toMap(MockExamQuestion::getId, q -> q));

        for (StudentMockExamQuestionInput answer : answers) {
            MockExamQuestion question = questionMap.get(answer.getQuestionId());
            String lesson = question.getLesson();
            if (lesson == null || !weights.containsKey(lesson)) continue;

            if (answer.getAnswer() == null || answer.getAnswer().isEmpty() || answer.getAnswer().isBlank()) {
                blankCount += 1;
                continue;
            }

            if (question.getCorrectOption().toString().equals(answer.getAnswer())) {
                correctCount += 1;
                correctCounts.merge(lesson, 1, Integer::sum);
            } else {
                inCorrectCount +=1;
                incorrectCounts.merge(lesson, 1, Integer::sum);
            }
        }

        Map<String, Integer> totalQuestions = questionMap.values().stream()
                .collect(Collectors.groupingBy(MockExamQuestion::getLesson, Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));

        Map<String, Double> netCounts = new HashMap<>();
        for (String lesson : weights.keySet()) {
            int correct = correctCounts.getOrDefault(lesson, 0);
            int incorrect = incorrectCounts.getOrDefault(lesson, 0);
            double net = correct - (incorrect * incorrectPenalty);
            netCounts.put(lesson, Math.max(0, net)); // Net kesirli olabilir
        }

        double totalScore = 0.0;
        double totalNet = 0.0;
        for (Map.Entry<String, Double> entry : netCounts.entrySet()) {
            String lesson = entry.getKey();
            double net = entry.getValue();
            double weight = weights.get(lesson);
            totalScore += net * weight;
            totalNet += net;
        }

        double theoreticalMaxScore = 0.0;
        for (Map.Entry<String, Integer> entry : totalQuestions.entrySet()) {
            String lesson = entry.getKey();
            int total = entry.getValue();
            double weight = weights.getOrDefault(lesson, 0.0);
            theoreticalMaxScore += total * weight;
        }

        // Dinamik scale factor hesaplama
        double scaleFactor = (theoreticalMaxScore > 0) ? (examPointEnum.getTotalScore() / theoreticalMaxScore) : 1.0;
        totalScore *= scaleFactor;

        // Toplam puanı sınavın maksimum puanına göre sınırla
        double maxScore = examPointEnum.getTotalScore();
        totalScore = Math.max(0, Math.min(totalScore, maxScore));
        return new ScoreAndNetResponse(totalScore, totalNet,correctCount,inCorrectCount,blankCount);
    }
    private void StudentGeneralScores(User user, ScoreAndNetResponse response){
        Optional<StudentGeneralScores> studentGeneralScores = studentGeneralScoreDao.findByUsersId(currentUserService.getCurrentUserId());
        int questionCount = response.correctCount()+response.inCorrectCount()+response.blankCount();
        double successRate = (double) (response.correctCount() * 100) /questionCount;
        if(studentGeneralScores.isPresent()){
            studentGeneralScores.get().setOverallSuccessRate((studentGeneralScores.get().getOverallSuccessRate() + successRate) / (studentGeneralScores.get().getMockExamCount() + studentGeneralScores.get().getTestCount()));
            studentGeneralScores.get().setMockExamCount(studentGeneralScores.get().getMockExamCount() + 1);
            studentGeneralScores.get().setQuestionCount(studentGeneralScores.get().getQuestionCount() + questionCount);
            studentGeneralScores.get().setCorrectAnswer(studentGeneralScores.get().getCorrectAnswer() + response.correctCount());
            studentGeneralScores.get().setWrongAnswer(studentGeneralScores.get().getWrongAnswer() + response.inCorrectCount());
            studentGeneralScores.get().setBlankAnswer(studentGeneralScores.get().getBlankAnswer() + response.blankCount());
            studentGeneralScoreDao.saveAndFlush(studentGeneralScores.get());
        } else {
            StudentGeneralScores scores = StudentGeneralScores.builder()
                    .users(user)
                    .overallSuccessRate(successRate)
                    .mockExamCount(1L)
                    .questionCount((long) questionCount)
                    .correctAnswer((long) response.correctCount())
                    .wrongAnswer((long) response.inCorrectCount())
                    .blankAnswer((long) response.blankCount())
                    .build();
            studentGeneralScoreDao.saveAndFlush(scores);
        }
    }
}
