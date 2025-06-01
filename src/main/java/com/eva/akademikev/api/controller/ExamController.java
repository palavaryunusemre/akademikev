package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(EXAM)
@RequiredArgsConstructor
public class ExamController {
    private final ExamService examService;
    @GetMapping(GET_EXAM)
    public ResponseEntity<?> getExams(){
        return ResponseEntity.ok(this.examService.getExam());
    }
}
