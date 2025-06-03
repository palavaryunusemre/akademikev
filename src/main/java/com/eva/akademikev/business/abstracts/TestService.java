package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.input.StudentMockExamQuestionInput;
import com.eva.akademikev.types.dtos.output.MockExamOutput;
import com.eva.akademikev.types.dtos.output.MockExamQuestionOutput;
import com.eva.akademikev.types.dtos.output.StudentMockExamAnswerOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.StudentGetAllTestResponse;
import com.eva.akademikev.types.response.StudentPerformanceResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;
import java.util.UUID;

public interface TestService {
    Result create(CreateTestRequest createTestRequest);
    DataResult getTests(GetTeacherTestRequest getTeacherTestRequest);
    Result updateTest(UpdateTestRequest updateTestRequest);
    DataResult<?> getTest(int id);
    Result<String> delete(int id);
    Result<String> updateTestDraft(int id);
    Result<String> createTesting(MockExamRequest request);
    DataResult<List<MockExamOutput>> getMockExams();
    Result<String> updateMockExamStatus(UUID id);
    DataResult<List<MockExamQuestionOutput>> getMockExam(UUID id);
    Result<String> mockExamQuestionUpdate(MockExamQuestionRequest request);
    Result<String> mockExamNewSubscriptionUpdate(UUID id);
    Result<String> mockExamEnd(List<StudentMockExamQuestionInput> input);
    DataResult<List<StudentMockExamAnswerOutput>> studentMockExamAnswer(UUID id);
    Result<String> mockExamUpdate(MockExamUpdateRequest request);
    DataResult<StudentPerformanceResponse> studentMockExamPerformance(UUID id);
    DataResult<List<StudentGetAllTestResponse>> studentGetAllTest();
}
