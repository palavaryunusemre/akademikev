package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.QuestionPoolService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.CorrectOption;
import com.eva.akademikev.enums.ExamPointEnum;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.input.StudentMockExamQuestionInput;
import com.eva.akademikev.types.dtos.jsonOutput.MockExamOutput;
import com.eva.akademikev.types.dtos.output.GetCustomTestOutput;
import com.eva.akademikev.types.dtos.output.StudentCustomTestQuestionOutput;
import com.eva.akademikev.types.request.GenerateCustomTestRequest;
import com.eva.akademikev.types.request.QuestionPoolRequest;
import com.eva.akademikev.types.response.ScoreAndNetResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionPoolManager implements QuestionPoolService {
    private final ObjectMapper objectMapper;
    private final LessonExamDao lessonExamDao;
    private final QuestionPoolDao questionPoolDao;
    private final CurrentUserService currentUserService;
    private final UserDao userDao;
    private final StudentCustomTestQuestionDao studentCustomTestQuestionDao;
    private final StudentCustomTestDao studentCustomTestDao;
    private final StudentGeneralScoreDao studentGeneralScoreDao;
    @Override
    @Transactional
    public Result<String> create(QuestionPoolRequest request) {
        if(request.getFile().isEmpty())
            return new Result<>(false,5005,"Dosya yüklenmedi!");
        if (!Objects.requireNonNull(request.getFile().getOriginalFilename()).endsWith(".json"))
            return new Result<>(false, 5005, "Sadece JSON dosyaları kabul edilir.");
        return createFunction(request);
    }
    @Override
    @Transactional
    public Result<String> generateCustomTest(GenerateCustomTestRequest request) {
        if(currentUserService.getCurrentUserId()==null)
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        Optional<LessonExam> lessonExam = lessonExamDao.findById(request.getLessonExamId());
        if(lessonExam.isEmpty())
            return new Result<>(false,5005,"Geçersiz ders bilgisi!");
        if(request.getQuestionCount() != 10 && request.getQuestionCount() != 20)
            return new Result<>(false,5005,"Soru adeti 10 ya da 20 olabilir!");
        // ──────────────────────── 5 DAKİKA KURALI ────────────────────────
        Optional<StudentCustomTest> lastTest = studentCustomTestDao
                .findTopByUsersIdOrderByCreatedAtDesc(user.get().getId());

        if (lastTest.isPresent()) {
            StudentCustomTest latest = lastTest.get();
            Duration duration = Duration.between(
                    latest.getCreatedAt().toInstant(),
                    Instant.now()
            );
            if (duration.toMinutes() < 5) {
                long minutesLeft = 5 - duration.toMinutes();
                return new Result<>(false, 5005,
                        "Yeni test oluşturabilmek için son testinden en az 5 dakika geçmiş olmalıdır.\n" +
                                "Lütfen " + minutesLeft + " dakika sonra tekrar dene.");
            }
        }
        // ────────────────────────────────────────────────────────────────
        List<QuestionPool> allQuestions = questionPoolDao.findAllByLessonExamId(lessonExam.get().getId());
        if(allQuestions.isEmpty())
            return new Result<>(false,5005,"Belirtilen sınav ve ders için soru bulunamadı!");

        return saveCustomTest(request.getQuestionCount(),lessonExam.get(),user.get(),getQuestions(user.get(),lessonExam.get(),allQuestions));
    }
    @Override
    public DataResult<List<GetCustomTestOutput>> getStudentCustomTests() {
        if (currentUserService.getCurrentUserId() == null)
            return new DataResult<>(false, 5005, "Kullanıcı bilgisi bulunamadı!");
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if (user.isEmpty())
            return new DataResult<>(false, 5005, "Geçersiz kullanıcı bilgisi!");
        List<StudentCustomTest> data = studentCustomTestDao.findByUsersId(user.get().getId());
        if (data.isEmpty())
            return new DataResult<>(false, 5005, "Test bulunamadı!");
        List<GetCustomTestOutput> outputs = data
                .stream().map(
                        index ->
                                new GetCustomTestOutput(
                                        index.getId(),
                                        index.getTestName(),
                                        index.getQuestionCount(),
                                        index.getCorrectAnswerCount(),
                                        index.getWrongAnswerCount(),
                                        index.getBlankAnswerCount(),
                                        index.isStatus(),
                                        index.getLessonExam().getSubExam().getExam().getId(),
                                        index.getLessonExam().getSubExam().getExam().getName(),
                                        index.getLessonExam().getSubExam().getId(),
                                        index.getLessonExam().getSubExam().getName(),
                                        index.getLessonExam().getLesson().getId(),
                                        index.getLessonExam().getLesson().getName(),
                                        index.getCreatedAt()
                                )
                ).collect(Collectors.toList());
        return new DataResult<>(outputs, true, 200);
    }
    @Override
    public DataResult<List<StudentCustomTestQuestionOutput>> getStudentCustomTestQuestions(Long id) {
        if(currentUserService.getCurrentUserId() == null)
            return new DataResult<>(false,5005,"Kullanıcı bilgisi bulunamadı!");
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if(user.isEmpty())
            return new DataResult<>(false,5005,"Geçersiz kullanıcı bilgisi!");
        Optional<StudentCustomTest> studentCustomTest = studentCustomTestDao.findByIdAndUsersId(id,user.get().getId());
        if(studentCustomTest.isEmpty())
            return new DataResult<>(false,5005,"Geçersiz test bilgisi!");
        List<StudentCustomTestQuestion> studentCustomTestQuestions = studentCustomTestQuestionDao.findAllByStudentCustomTestId(studentCustomTest.get().getId());
        if(studentCustomTestQuestions.isEmpty())
            return new DataResult<>(false,5005,"Testte ait soru bulunamadı!");
        List<StudentCustomTestQuestionOutput> outputs = studentCustomTestQuestions.stream().map(
                index -> new StudentCustomTestQuestionOutput(
                        index.getId(),
                        index.getQuestionPool().getQuestion(),
                        index.getQuestionPool().getOptionA(),
                        index.getQuestionPool().getOptionB(),
                        index.getQuestionPool().getOptionC(),
                        index.getQuestionPool().getOptionD(),
                        index.getQuestionPool().getOptionE(),
                        index.getStudentCustomTest().isStatus() ? index.getQuestionPool().getCorrectOption().toString() : null,
                        index.getStudentCustomTest().isStatus() ? index.getAnswer().toString() : null,
                        index.getStudentCustomTest().isStatus() ? index.getQuestionPool().getExplanation() : null,
                        index.getStudentCustomTest().isStatus() ? index.getQuestionPool().getLessonExam().getLesson().getName() : null,
                        index.getStudentCustomTest().isStatus() ? index.getQuestionPool().getSubjects() : null
                )
        ).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
    @Override
    @Transactional
    public Result<String> endStudentCustomTest(List<StudentMockExamQuestionInput> inputs) {
        UUID currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null)
            return new Result<>(false, 5005, "Kullanıcı bilgisi bulunamadı!");

        Optional<User> userOpt = userDao.findById(currentUserId);
        return userOpt.map(user -> endMethod(user, inputs)).orElseGet(() -> new Result<>(false, 5005, "Geçersiz kullanıcı!"));
    }
    private Result<String> createFunction(QuestionPoolRequest request){
        String jsonContent;
        try {
            jsonContent = new String(request.getFile().getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Optional<LessonExam> lessonExam = lessonExamDao.findById(request.getLessonExamId());
        if(lessonExam.isEmpty())
            return new Result<>(false, 5005, "Sınav seçilmedi.");

        try {
            MockExamOutput jsonData = objectMapper.readValue(jsonContent, MockExamOutput.class);

            if (jsonData == null || jsonData.getQuestions() == null || jsonData.getQuestions().isEmpty()) {
                return new Result<>(false, 5005, "Geçersiz JSON formatı.");
            }

            savedQuestionPoolData(lessonExam.get(), jsonData);
            return new Result<>(true, 200, "Test başarıyla oluşturuldu.");
        } catch (JsonProcessingException e) {
            return new Result<>(false, 5005, "JSON parse hatası: " + e.getMessage());
        } catch (Exception e) {
            return new Result<>(false, 5005, "Test oluşturulurken hata: " + e.getMessage());
        }
    }
    private void savedQuestionPoolData(LessonExam lessonExam, MockExamOutput jsonData) {
        List<QuestionPool> questionPools = jsonData.getQuestions().stream()
                .map(q -> QuestionPool.builder()
                        .question(q.getQuestionText())
                        .optionA(q.getOptionA())
                        .optionB(q.getOptionB())
                        .optionC(q.getOptionC())
                        .optionD(q.getOptionD())
                        .optionE(q.getOptionE())
                        .correctOption(CorrectOption.valueOf(q.getCorrectAnswer()))
                        .explanation(q.getExplanation())
                        .subjects(q.getSubjects())
                        .lessonExam(lessonExam)
                        .build())
                .collect(Collectors.toList());

        questionPoolDao.saveAll(questionPools);
    }
    private List<QuestionPool> getQuestions(User user,LessonExam lessonExam, List<QuestionPool> allQuestions){
        List<StudentCustomTestQuestion> previousAnswers = studentCustomTestQuestionDao
                .findAllByStudentCustomTestUsersIdAndQuestionPoolLessonExamId(user.getId(),lessonExam.getId());
        // Yanlış cevaplanan questionPool id'leri (status = false)
        Set<Long> wrongAnsweredIds = previousAnswers.stream()
                .filter(q -> !q.isStatus())
                .map(q -> q.getQuestionPool().getId())
                .collect(Collectors.toSet());
        // Çözülmüş (herhangi bir cevap girişi olan) id'ler
        Set<Long> solvedIds = previousAnswers.stream()
                .map(q -> q.getQuestionPool().getId())
                .collect(Collectors.toSet());
        // Yanlış veya hiç çözülmemiş soruların listesi
        return allQuestions.stream()
                .filter(q -> wrongAnsweredIds.contains(q.getId()) || !solvedIds.contains(q.getId()))
                .collect(Collectors.toList());
    }
    private Result<String> saveCustomTest(Integer questionCount, LessonExam lessonExam, User user, List<QuestionPool> candidateQuestions){
        int availableCount = candidateQuestions.size();
        if(availableCount == 0)
            return new Result<>(false, 5005, "Soru bulunamadı!");
        int selectCount = Math.min(questionCount, availableCount);
        Collections.shuffle(candidateQuestions);  // Rastgele karıştır
        List<QuestionPool> selectedQuestions = candidateQuestions.subList(0, selectCount);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        // Yeni StudentCustomTest oluştur ve kaydet
        StudentCustomTest customTest = StudentCustomTest.builder()
                .testName("Özel Tekrar Testi - " + lessonExam.getLesson() + " - " + LocalDateTime.now().format(formatter))
                .users(user)
                .questionCount(selectCount)
                .correctAnswerCount(0)
                .wrongAnswerCount(0)
                .blankAnswerCount(selectCount)
                .status(false)
                .lessonExam(lessonExam)
                .build();

        // Seçilen sorular için StudentCustomTestQuestion oluştur (cevap henüz yok)
        StudentCustomTest finalCustomTest = studentCustomTestDao.save(customTest);
        List<StudentCustomTestQuestion> testQuestions = selectedQuestions.stream()
                .map(qp -> StudentCustomTestQuestion.builder()
                        .studentCustomTest(finalCustomTest)
                        .questionPool(qp)
                        .answer(null)
                        .status(true)
                        .build())
                .collect(Collectors.toList());

        studentCustomTestQuestionDao.saveAll(testQuestions);
        return new Result<>(true, 200, String.format("%s testiniz başarıyla oluşturuldu. Testlerim ekranından testinize göz atabilir ve çözebilirsiniz.",finalCustomTest.getTestName()));
    }
    private Result<String> endMethod(User user, List<StudentMockExamQuestionInput> inputs){
        int correctCount = 0;
        int wrongCount = 0;
        int blankCount = 0;

        List<StudentCustomTestQuestion> toUpdate = new ArrayList<>();
        StudentCustomTest studentCustomTest = null;

        for (StudentMockExamQuestionInput input : inputs) {
            StudentCustomTestQuestion entity = studentCustomTestQuestionDao
                    .findByIdAndStudentCustomTestUsersId(input.getQuestionId(), user.getId())
                    .orElse(null);
            if (entity == null)
                return new Result<>(false, 5005, "Geçersiz soru: " + input.getQuestionId());


            if (studentCustomTest == null) {
                studentCustomTest = entity.getStudentCustomTest();
                if (studentCustomTest.isStatus())
                    return new Result<>(false, 5005, "Bu test daha önce çözülmüştür!");

                studentCustomTest.setStatus(true);
                studentCustomTestDao.saveAndFlush(studentCustomTest);
            }

            String answerStr = input.getAnswer();
            CorrectOption selectedAnswer = null;
            boolean isCorrect = false;

            if (answerStr != null && !answerStr.isBlank()) {
                try {
                    selectedAnswer = CorrectOption.valueOf(answerStr.trim().toUpperCase());
                    isCorrect = selectedAnswer == entity.getQuestionPool().getCorrectOption();

                    if (isCorrect) {
                        correctCount++;
                    } else {
                        wrongCount++;
                    }
                } catch (IllegalArgumentException e) {
                    return new Result<>(false, 5006, "Geçersiz cevap seçeneği: " + answerStr);
                }
            } else
                blankCount++;

            entity.setAnswer(selectedAnswer);
            entity.setStatus(isCorrect);
            toUpdate.add(entity);
        }

        studentCustomTestQuestionDao.saveAllAndFlush(toUpdate);

        if (studentCustomTest != null) {
            studentCustomTest.setCorrectAnswerCount(correctCount);
            studentCustomTest.setWrongAnswerCount(wrongCount);
            studentCustomTest.setBlankAnswerCount(blankCount);
            studentCustomTestDao.saveAndFlush(studentCustomTest);
        }
        double successRate = (double) (correctCount * 100) / (correctCount+wrongCount+blankCount);
        ScoreAndNetResponse scoreAndNetResponse = new ScoreAndNetResponse(successRate,0,correctCount,wrongCount,blankCount);
        studentGeneralScores(user,scoreAndNetResponse);
        return new Result<>(true, 200, "Sonuçlarınızı kontrol edebilirsiniz.");
    }
    private void studentGeneralScores(User user, ScoreAndNetResponse response){
        Optional<StudentGeneralScores> studentGeneralScores = studentGeneralScoreDao.findByUsersId(user.getId());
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
