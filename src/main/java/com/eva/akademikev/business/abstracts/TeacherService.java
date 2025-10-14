package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.input.AddLessonInput;
import com.eva.akademikev.types.dtos.input.ClassInput;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.TeacherCvResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;
import java.util.UUID;

public interface TeacherService {
    Result<?> accountVisibleUpdate(TeacherAccountVisibleRequest teacherAccountVisibleRequest);
    DataResult<?> getLessons(GetTeacherLessonRequest getTeacherLessonRequest);
    DataResult<?> recommendTeachers(RecommendedTeacherRequest recommendedTeacherRequest);
    DataResult<?> getTeacherInformation(GetUserRequest getUserRequest);
    DataResult<?> getSubjects(UUID id);
    DataResult<List<GetTeacherOutput>> getTeachers();
    Result<String> updateTeacherActivate(UpdateTeacherActivateRequest request);
    DataResult<List<ActiveTeacherOutput>> getActiveTeacher();
    DataResult<List<TeacherSearchOutput>> searchTeachers(TeacherSearchRequest request);
    DataResult<List<TeacherClassTimesForCurrentWeekOutput>> teacherClassTimesForCurrentWeekOutput();
    Result<String> createClass(ClassInput request);
    DataResult<List<TeacherSubExamOutput>> getTeacherSubExam(UUID id);
    DataResult<List<TeacherClassOutput>> getTeacherAllClasses(GetUserRequest request);
    Result<String> updateSubject(UpdateSubjectRequest request);
    Result<String> createCv(CreateCvRequest request);
    Result<String> updateCv(UpdateCvRequest request);
    DataResult<TeacherCvResponse> getCv(GetUserRequest request);
    Result<String> uploadContract(TeacherContractRequest request);
    DataResult<List<TeacherContractOutput>> getTeacherContract();
    Result<String> update(UpdateTeacherRequest request);
    DataResult<List<StudentNotesOutput>> getStudentNotes();
    Result<String> updateStudentNotesStatus(Long id);
    DataResult<List<TeachersOutput>> teachers();
    Result<String> updateIdentityNumber(UpdateIdentityNumberRequest request);
    Result<String> createBankInformation(BankInformationRequest request);
    DataResult<List<BankInformationOutput>> getBankInformation();
    Result<String> updateProfilePicture(UpdateImgRequest request);
    Result<String> assignLesson(AddLessonInput request);
    Result<String> setVideoUrl(SetVideoUrlRequest request);
    Result<String> couponKey(TeacherCouponKeyRequest request);
}
