package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.EducationPackageOutput;
import com.eva.akademikev.types.request.CreateEducationPackageRequest;
import com.eva.akademikev.types.request.EducationPackageRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface EducationPackageService {
    Result<String> create(CreateEducationPackageRequest request);
    Result<String> update(EducationPackageRequest request);
    DataResult<List<EducationPackageOutput>> get();
}
