package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.LessonService;
import com.eva.akademikev.dataAccess.abstracts.LessonDao;
import com.eva.akademikev.types.request.LessonRequest;
import com.eva.akademikev.entities.concretes.Lesson;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LessonManager implements LessonService {
    private final LessonDao lessonDao;
    @Override
    public Result createLesson(LessonRequest lessonRequest) {
        Lesson lesson = new Lesson();
        String name = lessonRequest.getName().substring(0,1).toUpperCase()+lessonRequest.getName().substring(1).toLowerCase();
        lesson.setName(name.trim());
        lessonDao.save(lesson);
        return new Result(true,200);
    }

    @Override
    public DataResult<?> get() {
        return new DataResult<>(lessonDao.getAll(),true,200);
    }
}
