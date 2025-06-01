package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.CreateTeacherLessonSubjectRequest;
import com.eva.akademikev.types.request.GetTeacherLessonSubjectRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

public interface TeacherLessonSubjectService {
    Result createSubject(CreateTeacherLessonSubjectRequest createTeacherLessonSubjectRequest);
    DataResult getSubject(GetTeacherLessonSubjectRequest getTeacherLessonSubject);
}
