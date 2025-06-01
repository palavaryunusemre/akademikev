package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.DiscountOutput;
import com.eva.akademikev.types.request.CreateDiscountRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface DiscountService {
    Result<String> createDiscount(CreateDiscountRequest request);
    DataResult<List<DiscountOutput>> getDiscount();
    Result<String> deleteDiscount(Long id);
}
