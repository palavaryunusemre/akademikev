package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.ContractService;
import com.eva.akademikev.types.response.ContractResponse;
import com.eva.akademikev.utilities.result.DataResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import static com.eva.akademikev.config.RestApis.*;
@RestController
@RequestMapping(CONTRACT)
@RequiredArgsConstructor
public class ContractController {
    private final ContractService contractService;
    @GetMapping(GET_CONTRACT)
    public ResponseEntity<DataResult<ContractResponse>> getContract(@Valid @RequestParam String code){
        return ResponseEntity.ok(contractService.getContract(code));
    }
}
