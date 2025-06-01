package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.CourseRequestOutput;
import com.eva.akademikev.types.request.CourseRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface CourseRequestService {
    Result<String> courseRequest(CourseRequest request);
    DataResult<List<CourseRequestOutput>> getCourseRequest();
}
