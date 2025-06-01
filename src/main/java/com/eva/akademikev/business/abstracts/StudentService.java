package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.StudentSubscriptions;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.StudentGeneralScoresResponse;
import com.eva.akademikev.types.response.StudentInformationResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Map;

public interface StudentService {
    DataResult getRecommendExamId(GetUserRequest getUserRequest);
    Result updateRecommentExamId(UpdateRecommenExamIdRequest updateRecommenExamIdRequest);
    Result subcription(StudentSubcriptionRequest studentSubcriptionRequest);
    DataResult getTest(GetUserRequest request);
    Result  completeTheTest(StudentTestRequest studentTestRequest);
    DataResult testScores(GetUserRequest getUserRequest);
    DataResult<?> getStudents();
    DataResult<List<Map<String, Object>>> getSubscriptionTests(GetUserRequest request);
    DataResult<List<StudentSubscriptions>> getAllSubscriptions(GetUserRequest request);
    String getClientIp(HttpServletRequest request);
    Result<String> updateInformation(UpdateStudentInformationRequest request);
    DataResult<StudentInformationResponse> getInformation(GetUserRequest request);
    Result<String> updatePhoneNumber(UpdatePhoneNumberRequest request);
    DataResult<StudentGeneralScoresResponse> generalScore();
}
