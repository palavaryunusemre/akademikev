package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.ContractService;
import com.eva.akademikev.dataAccess.abstracts.ContractDao;
import com.eva.akademikev.entities.concretes.Contract;
import com.eva.akademikev.types.request.ContractRequest;
import com.eva.akademikev.types.request.UpdateContractRequest;
import com.eva.akademikev.types.response.ContractResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractManager implements ContractService {
    private final ContractDao contractDao;
    @Override
    public Result<String> create(ContractRequest request) {
        Contract contract = Contract.builder()
                .name(request.getName().trim())
                .code(request.getCode().trim())
                .contract(request.getContract())
                .build();
        contractDao.save(contract);
        return new Result<>(true,200);
    }
    @Override
    public DataResult<ContractResponse> getContract(String code) {
        return new DataResult<>(contractDao.findByCode(code),true,200);
    }
    @Override
    public DataResult<List<ContractResponse>> getAllContract() {
        return new DataResult<>(contractDao.findCustomAll(),true,200);
    }
    @Transactional
    @Override
    public Result<String> update(UpdateContractRequest request) {
        if(contractDao.update(request.getId(),request.getName().trim(),request.getContract(),request.getCode().trim()) == 0)
            return new Result<>(false,5005,"Güncelleme esnasında bir hata oluştu!");
        return new Result<>(true,200);
    }
}
