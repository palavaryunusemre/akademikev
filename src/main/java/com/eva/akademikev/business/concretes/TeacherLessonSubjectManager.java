package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.TeacherLessonSubjectService;
import com.eva.akademikev.dataAccess.abstracts.TeacherLessonDao;
import com.eva.akademikev.dataAccess.abstracts.TeacherLessonSubjectDao;
import com.eva.akademikev.dataAccess.abstracts.UserDao;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.request.CreateTeacherLessonSubjectRequest;
import com.eva.akademikev.types.request.GetTeacherLessonSubjectRequest;
import com.eva.akademikev.entities.concretes.TeacherLessonSubject;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class TeacherLessonSubjectManager implements TeacherLessonSubjectService {
    private final TeacherLessonSubjectDao teacherLessonSubjectDao;
    private final TeacherLessonDao teacherLessonDao;
    private final UserDao userDao;
    private final CurrentUserService currentUserService;
    @Override
    public Result createSubject(CreateTeacherLessonSubjectRequest createTeacherLessonSubjectRequest) {
        if (!userDao.getUserById(currentUserService.getCurrentUserId()).getSuperActivate())
            return new Result<>(false,5005,"Hesabınız pasiftir. Bu işlemi gerçekleştiremezsiniz.");
        TeacherLessonSubject teacherLessonSubject = new TeacherLessonSubject();
        teacherLessonSubject.setName(createTeacherLessonSubjectRequest.getName().trim());
        teacherLessonSubject.setTeacherLesson(teacherLessonDao.getById(createTeacherLessonSubjectRequest.getTeacherLessonId()));
        teacherLessonSubjectDao.save(teacherLessonSubject);
        return new Result(true,200);
    }

    @Override
    public DataResult<?> getSubject(GetTeacherLessonSubjectRequest getTeacherLessonSubjectRequest) {
        return new DataResult<>(teacherLessonSubjectDao.getOneLessonSubjects(getTeacherLessonSubjectRequest.getTeacherLessonId()),true,200);
    }
}
