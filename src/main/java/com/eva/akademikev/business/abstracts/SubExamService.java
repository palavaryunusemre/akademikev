package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.GetSubExamRequest;
import com.eva.akademikev.types.request.SubExamRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

public interface SubExamService {
    Result createSubExam(SubExamRequest subExamRequest);
    DataResult getSubExams(GetSubExamRequest getSubExamRequest);
    DataResult get();
}
