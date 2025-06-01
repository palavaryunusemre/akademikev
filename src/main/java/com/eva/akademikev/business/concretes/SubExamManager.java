package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.SubExamService;
import com.eva.akademikev.dataAccess.abstracts.ExamDao;
import com.eva.akademikev.dataAccess.abstracts.SubExamDao;
import com.eva.akademikev.types.request.GetSubExamRequest;
import com.eva.akademikev.types.request.SubExamRequest;
import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.entities.concretes.SubExam;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubExamManager implements SubExamService {
    private final SubExamDao subExamDao;
    private final ExamDao examDao;
    @Override
    public Result<?> createSubExam(SubExamRequest subExamRequest) {
        Exam examId = examDao.getExamById(subExamRequest.getExamId());
        SubExam subExam  = new SubExam();
        subExam.setExam(examId);
        subExam.setName(subExamRequest.getName().toUpperCase().trim());
        subExamDao.save(subExam);
        return new Result<>(true,200);
    }
    @Override
    public DataResult<?> getSubExams(GetSubExamRequest getSubExamRequest) {
        return new DataResult<>(subExamDao.getSubExams(getSubExamRequest.getId()),true,200);
    }

    @Override
    public DataResult<?> get() {
        return new DataResult<>(subExamDao.get(),true,200);
    }
}
