package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.CourseRequestService;
import com.eva.akademikev.types.dtos.output.CourseRequestOutput;
import com.eva.akademikev.types.request.CourseRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(COURSE)
@RequiredArgsConstructor
public class CourseRequestController {
    private final CourseRequestService courseRequestService;
    @PostMapping(COURSE_REQUEST)
    public ResponseEntity<Result<String>> courseRequest(@Valid @RequestBody CourseRequest request){
        return ResponseEntity.ok(this.courseRequestService.courseRequest(request));
    }
    @GetMapping(COURSE_REQUEST_OUTPUT)
    public ResponseEntity<DataResult<List<CourseRequestOutput>>> getCourseRequest(){
        return ResponseEntity.ok(this.courseRequestService.getCourseRequest());
    }
}
