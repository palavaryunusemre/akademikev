package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.ClassService;
import com.eva.akademikev.types.dtos.output.ClassesCountOutput;
import com.eva.akademikev.types.dtos.output.TeacherClassOutput;
import com.eva.akademikev.types.dtos.output.TeacherClassTimeOutput;
import com.eva.akademikev.types.request.TeacherClassRequest;
import com.eva.akademikev.types.request.UpdateClassNameRequest;
import com.eva.akademikev.types.request.UpdateLessonTimeRequest;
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
@RequestMapping(CLASS)
@RequiredArgsConstructor
public class ClassController {
    private final ClassService classService;

    @PostMapping(GET_TEACHER_CLASSES)
    public ResponseEntity<?> getTeacherClasses(@Valid @RequestBody TeacherClassRequest request) {
        return ResponseEntity.ok(this.classService.getTeacherClasses(request));
    }
    @GetMapping(GET_CLASS_TIMES)
    public ResponseEntity<?> getTeacherClassTimes(@Valid @RequestParam Integer id) {
        return ResponseEntity.ok(this.classService.getTeacherClassTimes(id));
    }
    @PostMapping(UPDATE_LESSON_TIME)
    public ResponseEntity<Result<String>> updateLessonTimes(@Valid @RequestBody UpdateLessonTimeRequest request){
        return ResponseEntity.ok(this.classService.updateLessonTimes(request));
    }
    @GetMapping(GET_TEACHER_CLASSES_UPDATE)
    public ResponseEntity<DataResult<List<TeacherClassOutput>>> getTeacherClassesUpdate(@RequestParam UUID id){
        return ResponseEntity.ok(this.classService.getTeacherClassesUpdate(id));
    }
    @GetMapping(GET_CLASS_TIMES_UPDATE)
    public ResponseEntity<DataResult<List<TeacherClassTimeOutput>>> getClassTimesUpdate(@RequestParam int id){
        return ResponseEntity.ok(this.classService.getClassTimesUpdate(id));
    }
    @PostMapping(UPDATE_CASS_NAME)
    public ResponseEntity<Result<String>> updateClassName(@Valid @RequestBody UpdateClassNameRequest request){
        return ResponseEntity.ok(this.classService.updateClassName(request));
    }
    @GetMapping(GET_CLASS_COUNT)
    public ResponseEntity<DataResult<List<ClassesCountOutput>>> getClassCount(){
        return ResponseEntity.ok(this.classService.getClassCount());
    }
}
