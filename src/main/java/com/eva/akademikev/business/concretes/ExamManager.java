package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.ExamService;
import com.eva.akademikev.dataAccess.abstracts.ExamDao;
import com.eva.akademikev.types.request.ExamRequest;
import com.eva.akademikev.entities.concretes.Exam;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExamManager implements ExamService {
    private final ExamDao examDao;
    @Override
    public Result createExam(ExamRequest examRequest) {
        Exam exam = new Exam();
        exam.setName(examRequest.getName().trim().toUpperCase());
        examDao.save(exam);
        return new Result(true,200);
    }
    @Override
    public DataResult getExam() {
        return new DataResult<>(examDao.getExam(),true,200);
    }
}
