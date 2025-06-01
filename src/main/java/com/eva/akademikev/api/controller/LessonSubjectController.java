package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.TeacherLessonSubjectService;
import com.eva.akademikev.types.request.CreateTeacherLessonSubjectRequest;
import com.eva.akademikev.types.request.GetTeacherLessonSubjectRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(SUBJECT)
@RequiredArgsConstructor
public class LessonSubjectController {
    private final TeacherLessonSubjectService teacherLessonSubjectService;
    @PostMapping(SUBJECT_CREATE)
    public ResponseEntity<?> createSubject(@Valid @RequestBody CreateTeacherLessonSubjectRequest createTeacherLessonSubjectRequest){
        return ResponseEntity.ok(this.teacherLessonSubjectService.createSubject(createTeacherLessonSubjectRequest));
    }
    @GetMapping(GET_SUBJECT)
    public ResponseEntity<?> get(@Valid GetTeacherLessonSubjectRequest getTeacherLessonSubjectRequest){
        return ResponseEntity.ok(this.teacherLessonSubjectService.getSubject(getTeacherLessonSubjectRequest));
    }
}
