package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.TeacherService;
import com.eva.akademikev.types.dtos.input.AddLessonInput;
import com.eva.akademikev.types.dtos.input.ClassInput;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.TeacherCvResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(TEACHER)
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherService teacherService;
    @PostMapping(TEACHER_ACCOUNT_VISIBLE_UPDATE)
    public ResponseEntity<?> teacherAccountVisibleUpdate(@Valid @RequestBody TeacherAccountVisibleRequest teacherAccountVisibleRequest){
        return ResponseEntity.ok(this.teacherService.accountVisibleUpdate(teacherAccountVisibleRequest));
    }
    @GetMapping(TEACHER_GET_LESSONS)
    public ResponseEntity<?> getLesson(@Valid GetTeacherLessonRequest getTeacherLessonRequest){
        return  ResponseEntity.ok((this.teacherService.getLessons(getTeacherLessonRequest)));
    }
    @GetMapping(RECOMMEND_TEACHER)
    public ResponseEntity<?> recommendTeachers(@Valid RecommendedTeacherRequest recommendedTeacherRequest){
        return ResponseEntity.ok(this.teacherService.recommendTeachers(recommendedTeacherRequest));
    }
    @PostMapping(TEACHER_INFORMATION)
    public ResponseEntity<?> getTeacherInformation(@Valid @RequestBody GetUserRequest getUserRequest){
        return ResponseEntity.ok(this.teacherService.getTeacherInformation(getUserRequest));
    }
    @GetMapping(TEACHER_GET_SUBJECTS)
    public ResponseEntity<?> getSubjects(@Valid GetUserRequest getUserRequest){
        return ResponseEntity.ok(this.teacherService.getSubjects(getUserRequest.getId()));
    }
    @GetMapping(GET_PASSIVE_TEACHER)
    public ResponseEntity<?> getTeachers() {
        return ResponseEntity.ok(this.teacherService.getTeachers());
    }
    @GetMapping(GET_ACTIVE_TEACHER)
    public ResponseEntity<?> getActiveTeachers() {
        return ResponseEntity.ok(this.teacherService.getActiveTeacher());
    }
    @GetMapping(GET_SEARCH_TEACHER)
    public ResponseEntity<DataResult<List<TeacherSearchOutput>>> searchTeachers(@Valid TeacherSearchRequest request){
        return ResponseEntity.ok(this.teacherService.searchTeachers(request));
    }
    @GetMapping(GET_TEACHER_WEEKLY_CLASS)
    public ResponseEntity<DataResult<List<TeacherClassTimesForCurrentWeekOutput>>> teacherWeeklyClass(){
        return ResponseEntity.ok(this.teacherService.teacherClassTimesForCurrentWeekOutput());
    };
    @PostMapping(CREATE_CLASS)
    public ResponseEntity<Result<String>> createClass(@Valid @RequestBody ClassInput request){
        return ResponseEntity.ok(this.teacherService.createClass(request));
    }
    @GetMapping(GET_TEACHER_SUBEXAM)
    public ResponseEntity<DataResult<List<TeacherSubExamOutput>>> getTeacherSubExam(@Valid @RequestParam UUID id){
        return ResponseEntity.ok(this.teacherService.getTeacherSubExam(id));
    }
    @GetMapping(GET_TEACHER_ALL_CLASSES)
    public ResponseEntity<DataResult<List<TeacherClassOutput>>> getTeacherAllClasses(@Valid GetUserRequest request){
        return ResponseEntity.ok(this.teacherService.getTeacherAllClasses(request));
    }
    @PostMapping(UPDATE_SUBJECT)
    public ResponseEntity<Result<String>> updateSubject(@Valid @RequestBody UpdateSubjectRequest request){
        return ResponseEntity.ok(this.teacherService.updateSubject(request));
    }
    @PostMapping(CREATE_CV)
    public ResponseEntity<Result<String>> createCv(@Valid @RequestBody CreateCvRequest request){
        return ResponseEntity.ok(this.teacherService.createCv(request));
    }
    @PostMapping(UPDATE_CV)
    public ResponseEntity<Result<String>> updateCv(@Valid @RequestBody UpdateCvRequest request){
        return ResponseEntity.ok(this.teacherService.updateCv(request));
    }
    @GetMapping(GET_CV)
    public ResponseEntity<DataResult<TeacherCvResponse>> getCv(@Valid GetUserRequest request){
        return ResponseEntity.ok(this.teacherService.getCv(request));
    }
    @PostMapping(UPLOAD_CONTRACT)
    public ResponseEntity<Result<String>> uploadContract(@Valid @RequestBody TeacherContractRequest request){
        return ResponseEntity.ok(this.teacherService.uploadContract(request));
    }
    @PostMapping(UPDATE_TEACHER)
    public ResponseEntity<Result<String>> update(@Valid @RequestBody UpdateTeacherRequest request){
        return ResponseEntity.ok(this.teacherService.update(request));
    }
    @GetMapping(STUDENT_NOTES)
    public ResponseEntity<DataResult<List<StudentNotesOutput>>> studentNotes(){
        return ResponseEntity.ok(this.teacherService.getStudentNotes());
    }
    @PostMapping(STUDENT_NOTES_UPDATE_STATUS)
    public ResponseEntity<Result<String>> updateStudentNotesStatus(@Valid @RequestParam Long id){
        return ResponseEntity.ok(this.teacherService.updateStudentNotesStatus(id));
    }
    @GetMapping(GET_TEACHERS)
    public ResponseEntity<DataResult<List<TeachersOutput>>> teachers(){
        return ResponseEntity.ok(this.teacherService.teachers());
    }
    @PostMapping(UPDATE_IDENTITY)
    public ResponseEntity<Result<String>> updateIdentityNumber(@Valid @RequestBody UpdateIdentityNumberRequest request){
        return ResponseEntity.ok(this.teacherService.updateIdentityNumber(request));
    }
    @PostMapping(value = UPDATE_TEACHER_PICTURE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Result<String>> updateProfilePicture(@Valid @ModelAttribute UpdateImgRequest request){
        return ResponseEntity.ok(this.teacherService.updateProfilePicture(request));
    }
    @PostMapping(ASSIGN_LESSON_TEACHER)
    public ResponseEntity<Result<String>> assignLesson(@Valid @RequestBody AddLessonInput request){
        return ResponseEntity.ok(this.teacherService.assignLesson(request));
    }
    @PostMapping(SET_VIDEO_URL)
    public ResponseEntity<Result<String>> setVideoUrl(@Valid @RequestBody SetVideoUrlRequest request){
        return ResponseEntity.ok(this.teacherService.setVideoUrl(request));
    }
    @PostMapping(SET_COUPON_KEY)
    public ResponseEntity<Result<String>> setCouponKey(@Valid @RequestBody TeacherCouponKeyRequest request){
        return ResponseEntity.ok(this.teacherService.couponKey(request));
    }
}
