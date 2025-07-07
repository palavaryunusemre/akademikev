package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.EducationPackageClassesOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageLessonOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageLessonTimeOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.dtos.input.EducationPackageLessonInputs;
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
    DataResult<List<EducationPackageClassesOutput>> getEducationPackageClasses(Long id);
    Result<String> updateEducationPackageClasses(UpdateEducationPackageClassesRequest request);
    Result<String> updateEducationPackageClassesTime(UpdateEducationPackageClassesTimeRequest request);
    Result<String> assignTeacherToLesson(AssignTeacherToLessonRequest request);
    Result<String> assignStudentToClasses(AssignStudentToClassesRequest request);
    DataResult<List<EducationPackageLessonTimeOutput>> getLessonTimes(Long id);
}
