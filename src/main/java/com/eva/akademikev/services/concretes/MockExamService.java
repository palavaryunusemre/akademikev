package com.eva.akademikev.services.concretes;

import com.eva.akademikev.dataAccess.abstracts.MockExamDao;
import com.eva.akademikev.dataAccess.abstracts.MockExamQuestionDao;
import com.eva.akademikev.dataAccess.abstracts.SubExamDao;
import com.eva.akademikev.entities.concretes.MockExam;
import com.eva.akademikev.entities.concretes.MockExamQuestion;
import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.enums.AcademicTrackTypeEnum;
import com.eva.akademikev.enums.CorrectOption;
import com.eva.akademikev.types.dtos.jsonOutput.MockExamOutput;
import com.eva.akademikev.types.request.MockExamRequest;
import com.eva.akademikev.utilities.result.Result;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MockExamService {
    private final SubExamDao subExamDao;
    private final MockExamDao mockExamDao;
    private final MockExamQuestionDao mockExamQuestionDao;
    private final ObjectMapper objectMapper;
    public Result<String> createTestingFromJson(MockExamRequest request) {

        String jsonContent = null;
        try {
            jsonContent = new String(request.getFile().getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Optional<SubExam> subExam = subExamDao.findById(request.getId());
        if(subExam.isEmpty())
            return new Result<>(false, 5005, "Sınav seçilmedi.");

        if(request.getId() == 2 && request.getAcademicTrackType() != null && !AcademicTrackTypeEnum.contains(request.getAcademicTrackType()))
            return new Result<>(false, 5005, "Geçersiz alan bilgisi.");

        try {
            MockExamOutput jsonData = objectMapper.readValue(jsonContent, MockExamOutput.class);

            if (jsonData == null || jsonData.getQuestions() == null || jsonData.getQuestions().isEmpty()) {
                return new Result<>(false, 5005, "Geçersiz JSON formatı.");
            }

            MockExam savedMockExam = saveMockExamData(subExam.get(), request.getAcademicTrackType(), request.getDuration(),request.getPrice(), jsonData);
            return new Result<>(true, 200, "Test başarıyla oluşturuldu. Test ID: " + savedMockExam.getId());
        } catch (JsonProcessingException e) {
            return new Result<>(false, 5005, "JSON parse hatası: " + e.getMessage());
        } catch (Exception e) {
            return new Result<>(false, 5005, "Test oluşturulurken hata: " + e.getMessage());
        }
    }
    @Transactional
    private MockExam saveMockExamData(SubExam subExam, String academicTrackType,Long duration,Double price, MockExamOutput jsonData) {
        MockExam mockExam = MockExam.builder()
                .name(jsonData.getTestName())
                .difficulty(jsonData.getDifficulty())
                .targetArea(academicTrackType != null ? academicTrackType : jsonData.getTargetArea())
                .subExam(subExam)
                .duration(duration)
                .price(price)
                .build();

        MockExam savedMockExam = mockExamDao.save(mockExam);
        List<MockExamQuestion> questions = jsonData.getQuestions().stream()
                .map(q -> MockExamQuestion.builder()
                        .question(q.getQuestionText())
                        .optionA(q.getOptionA())
                        .optionB(q.getOptionB())
                        .optionC(q.getOptionC())
                        .optionD(q.getOptionD())
                        .optionE(q.getOptionE())
                        .correctOption(CorrectOption.valueOf(q.getCorrectAnswer()))
                        .explanation(q.getExplanation())
                        .lesson(q.getLesson())
                        .subjects(q.getSubjects())
                        .mockExam(savedMockExam)
                        .build())
                .collect(Collectors.toList());

        mockExamQuestionDao.saveAll(questions);

        return savedMockExam;
    }
}
