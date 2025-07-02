package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.EducationPackageClassesOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageLessonOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageOutput;
import com.eva.akademikev.types.request.CreateEducationPackageRequest;
import com.eva.akademikev.types.dtos.input.EducationPackageLessonInputs;
import com.eva.akademikev.types.request.EducationPackageClassesRequest;
import com.eva.akademikev.types.request.EducationPackageRequest;
import com.eva.akademikev.types.request.UpdateEducationPackageLessonRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface EducationPackageService {
    Result<String> create(CreateEducationPackageRequest request);
    Result<String> update(EducationPackageRequest request);
    DataResult<List<EducationPackageOutput>> get();
    Result<String> createAddEducationPackageLesson(EducationPackageLessonInputs inputs);
    DataResult<List<EducationPackageLessonOutput>> getEducationPackageLesson(Long id);
    Result<String> updateEducationPackageLesson(UpdateEducationPackageLessonRequest request);
    Result<String> deleteEducationPackageLesson(Long id);
    Result<String> createClasses(EducationPackageClassesRequest request);
    DataResult<List<EducationPackageClassesOutput>> getEducationPackageClasses();
}
