package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.LessonExamService;
import com.eva.akademikev.dataAccess.abstracts.LessonDao;
import com.eva.akademikev.dataAccess.abstracts.LessonExamDao;
import com.eva.akademikev.dataAccess.abstracts.SubExamDao;
import com.eva.akademikev.types.request.GetLessonExamRequest;
import com.eva.akademikev.types.request.LessonExamRequest;
import com.eva.akademikev.entities.concretes.Lesson;
import com.eva.akademikev.entities.concretes.LessonExam;
import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LessonExamManager implements LessonExamService {
    private final LessonExamDao lessonExamDao;
    private final SubExamDao subExamDao;
    private final LessonDao lessonDao;
    @Override
    public Result<?> createLessonExam(LessonExamRequest lessonExamRequest) {
        if(lessonExamDao.control(lessonExamRequest.getSubExamId(), lessonExamRequest.getLessonId()) != null){
            return new Result<>(false,5005,"Kayıt mevcut.");
        }
        SubExam subExamId = subExamDao.getById(lessonExamRequest.getSubExamId());
        Lesson lessonId = lessonDao.getById(lessonExamRequest.getLessonId());
        LessonExam lessonExam = new LessonExam();
        lessonExam.setSubExam(subExamId);
        lessonExam.setLesson(lessonId);
        lessonExamDao.save(lessonExam);
        return new Result<>(true,200);
    }

    @Override
    public DataResult<?> getLessonExam(GetLessonExamRequest getLessonExamRequest) {
        return new DataResult<>(lessonExamDao.getLessonExam(getLessonExamRequest.getSubExamId()),true,200);
    }
}
