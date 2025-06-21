package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.EducationPackageService;
import com.eva.akademikev.types.dtos.output.EducationPackageOutput;
import com.eva.akademikev.types.request.CreateEducationPackageRequest;
import com.eva.akademikev.types.request.EducationPackageRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
}
