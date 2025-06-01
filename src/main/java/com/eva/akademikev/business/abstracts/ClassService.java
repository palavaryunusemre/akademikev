package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.ClassesCountOutput;
import com.eva.akademikev.types.dtos.output.TeacherClassOutput;
import com.eva.akademikev.types.dtos.output.TeacherClassTimeOutput;
import com.eva.akademikev.types.dtos.output.TeacherEarningsReportOutput;
import com.eva.akademikev.types.request.TeacherClassRequest;
import com.eva.akademikev.types.request.UpdateClassNameRequest;
import com.eva.akademikev.types.request.UpdateLessonTimeRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;
import java.util.UUID;

public interface ClassService {
    DataResult<List<TeacherClassOutput>> getTeacherClasses(TeacherClassRequest request);
    DataResult<List<TeacherClassTimeOutput>> getTeacherClassTimes(Integer id);
    DataResult<List<TeacherEarningsReportOutput>> getTeacherPaymentReport();
    Result<String> updateLessonTimes(UpdateLessonTimeRequest request);
    DataResult<List<TeacherClassOutput>> getTeacherClassesUpdate(UUID id);
    DataResult<List<TeacherClassTimeOutput>> getClassTimesUpdate(int id);
    Result<String> updateClassName(UpdateClassNameRequest request);
    DataResult<List<ClassesCountOutput>> getClassCount();
}
