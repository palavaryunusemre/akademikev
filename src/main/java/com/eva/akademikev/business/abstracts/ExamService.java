package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.ExamRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

public interface ExamService {
    Result createExam(ExamRequest examRequest);
    DataResult getExam();
}
