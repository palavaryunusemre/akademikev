package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.input.StudentMockExamQuestionInput;
import com.eva.akademikev.types.dtos.output.GetCustomTestOutput;
import com.eva.akademikev.types.dtos.output.MockExamQuestionOutput;
import com.eva.akademikev.types.dtos.output.StudentCustomTestQuestionOutput;
import com.eva.akademikev.types.request.GenerateCustomTestRequest;
import com.eva.akademikev.types.request.QuestionPoolRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface QuestionPoolService {
    Result<String> create(QuestionPoolRequest request);
    Result<String> generateCustomTest(GenerateCustomTestRequest request);
    DataResult<List<GetCustomTestOutput>> getStudentCustomTests();
    DataResult<List<StudentCustomTestQuestionOutput>> getStudentCustomTestQuestions(Long id);
    Result<String> endStudentCustomTest(List<StudentMockExamQuestionInput> inputs);
}
