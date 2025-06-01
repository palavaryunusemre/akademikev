package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.LessonExamService;
import com.eva.akademikev.types.request.GetLessonExamRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(LESSON_EXAM)
@RequiredArgsConstructor
public class LessonExamController {
    private final LessonExamService lessonExamService;
    @GetMapping(GET_LESSON_EXAM)
    public ResponseEntity<?> getLessonExams(@Valid GetLessonExamRequest getLessonExamRequest){
        return ResponseEntity.ok(this.lessonExamService.getLessonExam(getLessonExamRequest));
    }
}
