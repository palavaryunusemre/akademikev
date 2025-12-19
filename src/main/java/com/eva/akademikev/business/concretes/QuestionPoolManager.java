package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.QuestionPoolService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.CorrectOption;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.jsonOutput.MockExamOutput;
import com.eva.akademikev.types.request.GenerateCustomTestRequest;
import com.eva.akademikev.types.request.QuestionPoolRequest;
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
    private Result<String> createFunction(QuestionPoolRequest request){
        String jsonContent = null;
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
        List<QuestionPool> candidateQuestions = allQuestions.stream()
                .filter(q -> wrongAnsweredIds.contains(q.getId()) || !solvedIds.contains(q.getId()))
                .collect(Collectors.toList());
        return candidateQuestions;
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
                .status(true)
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
}
