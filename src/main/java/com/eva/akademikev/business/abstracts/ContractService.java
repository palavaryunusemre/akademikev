package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.ContractRequest;
import com.eva.akademikev.types.request.UpdateContractRequest;
import com.eva.akademikev.types.response.ContractResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface ContractService {
    Result<String> create(ContractRequest request);
    DataResult<ContractResponse> getContract(String code);
    DataResult<List<ContractResponse>> getAllContract();
    Result<String> update(UpdateContractRequest request);
}
