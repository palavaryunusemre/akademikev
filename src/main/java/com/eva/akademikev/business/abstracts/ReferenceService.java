package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.GetReferenceOutput;
import com.eva.akademikev.types.request.DeleteReferenceRequest;
import com.eva.akademikev.types.request.ReferenceRequest;
import com.eva.akademikev.types.request.UpdateReferenceRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface ReferenceService {
    Result<String> create(ReferenceRequest request);
    DataResult<List<GetReferenceOutput>> get();
    Result<String> update(UpdateReferenceRequest request);
    Result<String> delete(DeleteReferenceRequest request);
}
