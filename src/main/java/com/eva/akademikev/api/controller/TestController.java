package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.TestService;
import com.eva.akademikev.types.dtos.input.StudentMockExamQuestionInput;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.StudentGetAllTestResponse;
import com.eva.akademikev.types.response.StudentPerformanceResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(TEST)
@RequiredArgsConstructor
public class TestController {
    private final TestService testService;
    @PostMapping(TEST_CREATE)
    public ResponseEntity<?> createTest(@Valid @RequestBody CreateTestRequest createTestRequest){
        return ResponseEntity.ok(this.testService.create(createTestRequest));
    }
    @PostMapping(GET_TESTS)
    public ResponseEntity<?> getTests(@Valid @RequestBody GetTeacherTestRequest teacherTestRequest) {
        return ResponseEntity.ok(this.testService.getTests(teacherTestRequest));
    }
    @PostMapping(UPDATE_TEST)
    public ResponseEntity<Result<String>> update(@Valid @RequestBody UpdateTestRequest updateTestRequest){
        return ResponseEntity.ok(this.testService.updateTest(updateTestRequest));
    }
    @GetMapping(GET_TEST)
    public ResponseEntity<?> get(@Valid GetTestRequest request){
        return ResponseEntity.ok(this.testService.getTest(request.getId()));
    }
    @DeleteMapping(DELETE_TEST)
    public ResponseEntity<Result<String>> delete(@Valid @RequestParam int id){
        return ResponseEntity.ok(this.testService.delete(id));
    }
    @PostMapping(TEST_DRAFT_UPDATE)
    public ResponseEntity<Result<String>> updateTestDraft(@Valid @RequestParam int id){
        return ResponseEntity.ok(this.testService.updateTestDraft(id));
    }
    @GetMapping(MOCK_EXAMS)
    public ResponseEntity<DataResult<List<MockExamOutput>>> getMockExams(){
        return ResponseEntity.ok(testService.getMockExams());
    }
    @PutMapping(MOCK_EXAM_STATUS)
    public ResponseEntity<Result<String>> updateMockExamStatus(@RequestParam UUID id){
        return ResponseEntity.ok(testService.updateMockExamStatus(id));
    }
    @GetMapping(MOCK_EXAM)
    public ResponseEntity<DataResult<List<MockExamQuestionOutput>>> getMockExam(@RequestParam UUID id){
        return ResponseEntity.ok(testService.getMockExam(id));
    }
    @PutMapping(MOCK_EXAM_QUESTION_UPDATE)
    public ResponseEntity<Result<String>> mockExamQuestionUpdate(@Valid @RequestBody MockExamQuestionRequest request){
        return ResponseEntity.ok(testService.mockExamQuestionUpdate(request));
    }
    @PutMapping(MOCK_EXAM_NEW_SUBSCRIPTION)
    public ResponseEntity<Result<String>> mockExamNewSubscriptionUpdate(@RequestParam UUID id){
        return ResponseEntity.ok(testService.mockExamNewSubscriptionUpdate(id));
    }
    @PostMapping(MOCK_EXAM_END)
    public ResponseEntity<Result<String>> mockExamEnd(@Valid @RequestBody List<StudentMockExamQuestionInput> input){
        return ResponseEntity.ok(testService.mockExamEnd(input));
    }
    @GetMapping(STUDENT_MOCK_EXAM_QUESTIONS)
    public ResponseEntity<DataResult<List<StudentMockExamAnswerOutput>>> studentMockExamAnswer(@RequestParam UUID id){
        return ResponseEntity.ok(testService.studentMockExamAnswer(id));
    }
    @PutMapping(MOCK_EXAM_UPDATE)
    public ResponseEntity<Result<String>> mockExamUpdate(@Valid @RequestBody MockExamUpdateRequest request){
        return ResponseEntity.ok(testService.mockExamUpdate(request));
    }
    @GetMapping(STUDENT_MOCK_EXAM_PERFORMANCE)
    public ResponseEntity<DataResult<StudentPerformanceResponse>> studentMockExamPerformance(@RequestParam UUID id){
        return ResponseEntity.ok(testService.studentMockExamPerformance(id));
    }
    @GetMapping(STUDENT_GET_ALL_TESTS)
    public ResponseEntity<DataResult<List<StudentGetAllTestResponse>>> studentGetAllTest(){
        return ResponseEntity.ok(testService.studentGetAllTest());
    }
    @GetMapping(GET_ALL_TEST_SCORES)
    public ResponseEntity<DataResult<List<AllTestScoresOutput>>> getAllTestScores(){
        return ResponseEntity.ok(testService.studentGetAllTestScores());
    }
    @GetMapping(CHECK_TEST_RESULTS)
    public ResponseEntity<DataResult<List<CheckTestResultOutput>>> checkTestResult(@RequestParam Integer id){
        return ResponseEntity.ok(testService.checkTestResult(id));
    }
}
