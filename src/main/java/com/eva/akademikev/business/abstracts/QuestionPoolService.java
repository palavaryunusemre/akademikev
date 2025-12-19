package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.GenerateCustomTestRequest;
import com.eva.akademikev.types.request.QuestionPoolRequest;
import com.eva.akademikev.utilities.result.Result;

public interface QuestionPoolService {
    Result<String> create(QuestionPoolRequest request);
    Result<String> generateCustomTest(GenerateCustomTestRequest request);
}
