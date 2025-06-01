package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.GetLessonExamRequest;
import com.eva.akademikev.types.request.LessonExamRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

public interface LessonExamService {
    Result createLessonExam(LessonExamRequest lessonExamRequest);
    DataResult getLessonExam(GetLessonExamRequest getLessonExamRequest);
}
