package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.*;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.ContractResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.ResultSet;
import java.util.List;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(ADMIN)
@RequiredArgsConstructor
public class AdminController {
    private final ExamService examService;
    private final SubExamService subExamService;
    private final LessonService lessonService;
    private final LessonExamService lessonExamService;
    private final AuthService authService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final SubscriptionService subscriptionService;
    private final ReferenceService referenceService;
    private final ContractService contractService;
    private final ClassService classService;
    private final DiscountService discountService;
    private final TestService testService;
    private final QuestionPoolService questionPoolService;
    @PostMapping(CREATE_EXAM)
    public ResponseEntity<?> createExam(@Valid @RequestBody ExamRequest examRequest){
        return ResponseEntity.ok(this.examService.createExam(examRequest));
    }
    @PostMapping(CREATE_SUB_EXAM)
    public ResponseEntity<?> createSubExam(@Valid @RequestBody SubExamRequest subExamRequest){
        return ResponseEntity.ok(this.subExamService.createSubExam(subExamRequest));
    }
    @PostMapping(CREATE_LESSON)
    public ResponseEntity<?> createLesson(@Valid @RequestBody LessonRequest lessonRequest){
        return ResponseEntity.ok(this.lessonService.createLesson(lessonRequest));
    }
    @PostMapping(CREATE_LESSON_EXAM)
    public ResponseEntity<?> createLessonExam(@Valid @RequestBody LessonExamRequest lessonExamRequest){
        return ResponseEntity.ok(this.lessonExamService.createLessonExam(lessonExamRequest));
    }
    @PostMapping(CREATE_ADMIN)
    public ResponseEntity<?> signIn(@Valid @RequestBody SignInRequest signInRequest){
        return ResponseEntity.ok(this.authService.createAdmin(signInRequest));
    }
    @GetMapping(GET_STUDENTS)
    public ResponseEntity<?> getStudents() {
        return ResponseEntity.ok(this.studentService.getStudents());
    }
    @PostMapping(UPDATE_TEACHER_ACTIVATE)
    public ResponseEntity<?> updateTeacherActivate(@Valid @RequestBody UpdateTeacherActivateRequest request){
        return ResponseEntity.ok(this.teacherService.updateTeacherActivate(request));
    }
    @PostMapping(SUBSCRIPTION_CREATE)
    public ResponseEntity<Result<String>> createSubscriptionType(@Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.ok(subscriptionService.create(request));
    }
    @PostMapping(value = CREATE_TEACHER, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> createTeacher(@Valid @ModelAttribute CreateTeacherRequest request) {
        return authService.createTeacher(request);
    }
    @PostMapping(CREATE_REFERENCE)
    public ResponseEntity<Result<String>> createReference(@Valid @RequestBody ReferenceRequest request) {
        return ResponseEntity.ok(referenceService.create(request));
    }
    @GetMapping(GET_REFERENCE)
    public ResponseEntity<DataResult<List<GetReferenceOutput>>> getReference() {
        return ResponseEntity.ok(referenceService.get());
    }
    @PostMapping(UPDATE_REFERENCE)
    public ResponseEntity<Result<String>> updateReference(@Valid @RequestBody UpdateReferenceRequest request) {
        return ResponseEntity.ok(referenceService.update(request));
    }
    @PostMapping(DELETE_REFERENCE)
    public ResponseEntity<Result<String>> deleteReference(@Valid @RequestBody DeleteReferenceRequest request) {
        return ResponseEntity.ok(referenceService.delete(request));
    }
    @GetMapping(GET_ALL_SUBSCRIPTION_TYPE)
    public ResponseEntity<DataResult<List<SubscriptionTypeOutput>>> getAllSubscriptionTypes(){
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }
    @PostMapping(UPDATE_SUBSCRIPTION_TYPE)
    public ResponseEntity<Result<String>> updateSubscriptionType(@Valid @RequestBody UpdateSubscriptionTypeRequest request){
        return ResponseEntity.ok(subscriptionService.updateSubscriptionType(request));
    }
    @PostMapping(CREATE_CONTRACT)
    public ResponseEntity<Result<String>> createContract(@Valid @RequestBody ContractRequest request){
        return ResponseEntity.ok(contractService.create(request));
    }
    @GetMapping(GET_ALL_CONTRACT)
    public ResponseEntity<DataResult<List<ContractResponse>>> getAllContract(){
        return ResponseEntity.ok(contractService.getAllContract());
    }
    @PostMapping(UPDATE_CONTRACT)
    public ResponseEntity<Result<String>> updateContract(@Valid @RequestBody UpdateContractRequest request){
        return ResponseEntity.ok(contractService.update(request));
    }
    @GetMapping(GET_TEACHER_CONTRACT)
    public ResponseEntity<DataResult<List<TeacherContractOutput>>> getTeacherContract(){
        return ResponseEntity.ok(teacherService.getTeacherContract());
    }
    @GetMapping(GET_TEACHER_REPORT)
    public ResponseEntity<DataResult<List<TeacherEarningsReportOutput>>> getTeacherPaymentReport(){
        return ResponseEntity.ok(classService.getTeacherPaymentReport());
    }
    @PostMapping(CREATE_DISCOUNT)
    public ResponseEntity<Result<String>> createDiscount(@Valid @RequestBody CreateDiscountRequest request){
        return ResponseEntity.ok(discountService.createDiscount(request));
    }
    @GetMapping(GET_DISCOUNT)
    public ResponseEntity<DataResult<List<DiscountOutput>>> getDiscount(){
        return ResponseEntity.ok(discountService.getDiscount());
    }
    @DeleteMapping(DELETE_DISCOUNT)
    public ResponseEntity<Result<String>> deleteDiscount(@RequestParam Long id){
        return ResponseEntity.ok(discountService.deleteDiscount(id));
    }
    @PostMapping(UPDATE_SUBSCRIPTION_DISCOUNT)
    public ResponseEntity<Result<String>> updateSubscriptionDiscount(@Valid @RequestBody SubscriptionTypeDiscountRequest request){
        return ResponseEntity.ok(subscriptionService.updateSubscriptionDiscount(request));
    }
    @PostMapping(CREATE_BANK_INFORMATION)
    public ResponseEntity<Result<String>> createBankInformation(@Valid @RequestBody BankInformationRequest request){
        return ResponseEntity.ok(teacherService.createBankInformation(request));
    }
    @GetMapping(GET_BANK_INFORMATION)
    public ResponseEntity<DataResult<List<BankInformationOutput>>> getBankInformation(){
        return ResponseEntity.ok(teacherService.getBankInformation());
    }
    @GetMapping(GET_SUBSCRIPTION_COUNT)
    public ResponseEntity<DataResult<List<SubscriptionCountOutput>>> getSubscriptionCount(){
        return ResponseEntity.ok(subscriptionService.subscriptionCount());
    }
    @PostMapping(value = EXAM_GEN,consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Result<String>> examGen(@Valid @ModelAttribute MockExamRequest request) {
        return ResponseEntity.ok(testService.createTesting(request));
    }
    @PostMapping(value = QUESTION_POOL,consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Result<String>> questionPool(@Valid @ModelAttribute QuestionPoolRequest request){
        return ResponseEntity.ok(questionPoolService.create(request));
    }
}
