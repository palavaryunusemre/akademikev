package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.LessonRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

public interface LessonService {
    Result createLesson(LessonRequest lessonRequest);
    DataResult get();
}
