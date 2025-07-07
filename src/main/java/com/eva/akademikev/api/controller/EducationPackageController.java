package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.EducationPackageService;
import com.eva.akademikev.entities.concretes.EducationPackageLessons;
import com.eva.akademikev.types.dtos.output.EducationPackageClassesOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageLessonOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageLessonTimeOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.dtos.input.EducationPackageLessonInputs;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hibernate.sql.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(EDUCATION_PACKAGE)
@RequiredArgsConstructor
public class EducationPackageController {
    private final EducationPackageService educationPackageService;
    @PostMapping(CREATE_EDUCATION_PACKAGE)
    public ResponseEntity<Result<String>> create(@Valid @RequestBody CreateEducationPackageRequest request){
        return ResponseEntity.ok(educationPackageService.create(request));
    }
    @PutMapping(UPDATE_EDUCATION_PACKAGE)
    public ResponseEntity<Result<String>> update(@Valid @RequestBody EducationPackageRequest request){
        return ResponseEntity.ok(educationPackageService.update(request));
    }
    @GetMapping(GET_EDUCATION_PACKAGE)
    public ResponseEntity<DataResult<List<EducationPackageOutput>>> get(){
        return ResponseEntity.ok(educationPackageService.get());
    }
    @PostMapping(CREATE_ADD_EDUCATION_PACKAGE_LESSONS)
    public ResponseEntity<Result<String>> createEducationPackageLesson(@Valid @RequestBody EducationPackageLessonInputs inputs){
        return ResponseEntity.ok(educationPackageService.createAddEducationPackageLesson(inputs));
    }
    @GetMapping(GET_EDUCATION_PACKAGE_LESSONS)
    public ResponseEntity<DataResult<List<EducationPackageLessonOutput>>> getEducationPackageLesson(@RequestParam Long id){
        return ResponseEntity.ok(educationPackageService.getEducationPackageLesson(id));
    }
    @PutMapping(UPDATE_EDUCATION_PACKAGE_LESSONS)
    public ResponseEntity<Result<String>> updateEducationPackageLesson(@Valid @RequestBody UpdateEducationPackageLessonRequest request){
        return ResponseEntity.ok(educationPackageService.updateEducationPackageLesson(request));
    }
    @DeleteMapping(DELETE_EDUCATION_PACKAGE_LESSONS)
    public ResponseEntity<Result<String>> deleteEducationPackageLesson(@RequestParam Long id){
        return ResponseEntity.ok(educationPackageService.deleteEducationPackageLesson(id));
    }
    @PostMapping(CREATE_CLASS)
    public ResponseEntity<Result<String>> createClasses(@Valid @RequestBody EducationPackageClassesRequest request){
        return ResponseEntity.ok(educationPackageService.createClasses(request));
    }
    @GetMapping(GET_EDUCATION_PACKAGE_CLASSES)
    public ResponseEntity<DataResult<List<EducationPackageClassesOutput>>> getEducationPackageClasses(@RequestParam Long id){
        return ResponseEntity.ok(educationPackageService.getEducationPackageClasses(id));
    }
    @PutMapping(UPDATE_EDUCATION_PACKAGE_CLASSES)
    public ResponseEntity<Result<String>> updateEducationPackageClasses(@Valid @RequestBody UpdateEducationPackageClassesRequest request){
        return ResponseEntity.ok(educationPackageService.updateEducationPackageClasses(request));
    }
    @PutMapping(UPDATE_EDUCATION_PACKAGE_CLASSES_TIME)
    public ResponseEntity<Result<String>> updateEducationPackageClassesTime(@Valid @RequestBody UpdateEducationPackageClassesTimeRequest request){
        return ResponseEntity.ok(educationPackageService.updateEducationPackageClassesTime(request));
    }
    @PostMapping(ASSIGN_LESSON_TEACHER)
    public ResponseEntity<Result<String>> assignTeacherToLesson(@Valid @RequestBody AssignTeacherToLessonRequest request){
        return ResponseEntity.ok(educationPackageService.assignTeacherToLesson(request));
    }
    @PostMapping(ASSIGN_CLASS_STUDENT)
    public ResponseEntity<Result<String>> assignStudentToClasses(@Valid @RequestBody AssignStudentToClassesRequest request){
        return ResponseEntity.ok(educationPackageService.assignStudentToClasses(request));
    }
    @GetMapping(GET_LESSON_TIMES)
    public ResponseEntity<DataResult<List<EducationPackageLessonTimeOutput>>> getLessonTimes(@RequestParam Long id){
        return ResponseEntity.ok(educationPackageService.getLessonTimes(id));
    }
}
