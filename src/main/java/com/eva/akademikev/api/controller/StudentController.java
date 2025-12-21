package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.QuestionPoolService;
import com.eva.akademikev.business.abstracts.StudentService;
import com.eva.akademikev.types.dtos.input.StudentMockExamQuestionInput;
import com.eva.akademikev.types.dtos.output.GetCustomTestOutput;
import com.eva.akademikev.types.dtos.output.MockExamQuestionOutput;
import com.eva.akademikev.types.dtos.output.StudentCustomTestQuestionOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.StudentGeneralScoresResponse;
import com.eva.akademikev.types.response.StudentInformationResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(STUDENT)
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;
    private final QuestionPoolService questionPoolService;
    @PostMapping(GET_RECOMMEND_EXAM)
    public ResponseEntity<?> getRecommendExam(@Valid @RequestBody GetUserRequest getUserRequest){
        return ResponseEntity.ok(this.studentService.getRecommendExamId(getUserRequest));
    }
    @PostMapping(UPDATE_RECOMMEND_EXAM)
    public ResponseEntity<?> updateRecommendExam(@Valid @RequestBody UpdateRecommenExamIdRequest updateRecommenExamIdRequest){
        return ResponseEntity.ok(this.studentService.updateRecommentExamId(updateRecommenExamIdRequest));
    }
    @PostMapping(SUBSCRIPTION)
    public ResponseEntity<?> subscription(@Valid @RequestBody StudentSubcriptionRequest request, HttpServletRequest httpRequest){
        String ipAddress = this.studentService.getClientIp(httpRequest);
        request.setIpAddress(ipAddress);
        return ResponseEntity.ok(this.studentService.subcription(request));
    }
    @PostMapping(STUDENT_GET_TEST)
    public ResponseEntity<?> getTest(@Valid @RequestBody GetUserRequest request){
        return ResponseEntity.ok(this.studentService.getTest(request));
    }
    @PostMapping(COMPLETE_TEST)
    public ResponseEntity<?> completeTheTest(@Valid @RequestBody StudentTestRequest studentTestRequest){
        return ResponseEntity.ok(this.studentService.completeTheTest(studentTestRequest));
    }
    @PostMapping(GET_SUBSCRIPTION_TESTS)
    public ResponseEntity<?> getSubscriptionTests(@Valid @RequestBody GetUserRequest request){
        return ResponseEntity.ok(this.studentService.getSubscriptionTests(request));
    }
    @PostMapping(GET_ALL_SUBSCRIPTIONS)
    public ResponseEntity<?> getAllSubscriptions(@Valid @RequestBody GetUserRequest request){
        return ResponseEntity.ok(this.studentService.getAllSubscriptions(request));
    }
    @PostMapping(UPDATE_STUDENT_INFORMATION)
    public ResponseEntity<Result<String>> updateInformation(@Valid @RequestBody UpdateStudentInformationRequest request){
        return ResponseEntity.ok(this.studentService.updateInformation(request));
    }
    @GetMapping(GET_INFORMATION)
    public ResponseEntity<DataResult<StudentInformationResponse>> getInformation(@Valid GetUserRequest request){
        return ResponseEntity.ok(this.studentService.getInformation(request));
    }
    @PostMapping(UPDATE_PHONE)
    public ResponseEntity<Result<String>> updatePhoneNumber(@Valid @RequestBody UpdatePhoneNumberRequest request){
        return ResponseEntity.ok(this.studentService.updatePhoneNumber(request));
    }
    @GetMapping(GENERAL_SCORES)
    public ResponseEntity<DataResult<StudentGeneralScoresResponse>> generalScore(){
        return ResponseEntity.ok(this.studentService.generalScore());
    }
    @PostMapping(GENERATE_CUSTOM_TEST)
    public ResponseEntity<Result<String>> generateCustomTest(@Valid @RequestBody GenerateCustomTestRequest request){
        return ResponseEntity.ok(this.questionPoolService.generateCustomTest(request));
    }
    @GetMapping(GET_STUDENT_CUSTOM_TESTS)
    public ResponseEntity<DataResult<List<GetCustomTestOutput>>> getStudentCustomTests(){
        return ResponseEntity.ok(this.questionPoolService.getStudentCustomTests());
    }
    @GetMapping(GET_STUDENT_CUSTOM_TEST_QUESTIONS)
    public ResponseEntity<DataResult<List<StudentCustomTestQuestionOutput>>> getStudentCustomTestQuestions(@RequestParam Long id){
        return ResponseEntity.ok(this.questionPoolService.getStudentCustomTestQuestions(id));
    }
    @PostMapping(END_STUDENT_CUSTOM_TEST)
    public ResponseEntity<Result<String>> endStudentCustomTest(@Valid @RequestBody List<StudentMockExamQuestionInput> inputs){
        return ResponseEntity.ok(this.questionPoolService.endStudentCustomTest(inputs));
    }
}
