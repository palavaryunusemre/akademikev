package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(LESSON)
@RequiredArgsConstructor
public class LessonController {
    private final LessonService lessonService;
    @GetMapping(GET_LESSON)
    public ResponseEntity<?> get(){
        return ResponseEntity.ok(this.lessonService.get());
    }
}
