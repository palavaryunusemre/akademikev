package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.CourseRequestService;
import com.eva.akademikev.dataAccess.abstracts.CourseRequestDao;
import com.eva.akademikev.dataAccess.abstracts.ExamDao;
import com.eva.akademikev.dataAccess.abstracts.UserDao;
import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.entities.concretes.StudentCourseRequest;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.CourseRequestOutput;
import com.eva.akademikev.types.request.CourseRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseRequestManager implements CourseRequestService {
    private final CourseRequestDao courseRequestDao;
    private final ExamDao examDao;
    private final UserDao userDao;
    private final CurrentUserService currentUserService;
    private final EmailService emailService;
    @Override
    public Result<String> courseRequest(CourseRequest request) {
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        Optional<Exam> exam = examDao.findById(request.getExamId());
        if(currentUserService.getCurrentUserId() == null || user.isEmpty())
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        if(exam.isEmpty())
            return new Result<>(false,5005,"Geçersiz sınav!");
        StudentCourseRequest studentCourseRequest = StudentCourseRequest.builder()
                .exams(exam.get())
                .users(user.get())
                .notes(request.getNotes())
                .build();
        courseRequestDao.save(studentCourseRequest);
        emailService.sendCourseRequest(user.get(),exam.get().getName(),request.getNotes());
        return new Result<>(true,200,"Notunuz ekiplerimize iletilmiştir. Email adresiniz ya da telefon numaranız ile size geri dönüş sağlanacaktır.");
    }
    @Override
    public DataResult<List<CourseRequestOutput>> getCourseRequest() {
        List<StudentCourseRequest> studentCourseRequests = courseRequestDao.findAll();
        List<CourseRequestOutput> responses = studentCourseRequests.stream().map(index-> new CourseRequestOutput(
                index.getId(),
                index.getExams().getName(),
                index.getUsers().getEmail(),
                index.getUsers().getFirstName(),
                index.getUsers().getLastName(),
                index.getUsers().getPhoneNumber(),
                index.getNotes()
        )).collect(Collectors.toList());
        return new DataResult<>(responses,true,200);
    }
}
