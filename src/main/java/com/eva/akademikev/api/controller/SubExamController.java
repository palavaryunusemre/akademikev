package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.SubExamService;
import com.eva.akademikev.types.request.GetSubExamRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(SUB_EXAM)
@RequiredArgsConstructor
public class SubExamController {
    private final SubExamService subExamService;
    @GetMapping(GET_SUB_EXAM)
    public ResponseEntity<?> getSubExams(@Valid GetSubExamRequest getSubExamRequest){
        return ResponseEntity.ok(this.subExamService.getSubExams(getSubExamRequest));
    }
    @GetMapping(GET_ALL_SUB_EXAM)
    public ResponseEntity<?> get(){
        return ResponseEntity.ok(this.subExamService.get());
    }

}
