package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.BasketOutput;
import com.eva.akademikev.types.request.AddCartRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;
import java.util.UUID;

public interface BasketService {
    DataResult<List<BasketOutput>> getItem(UUID id);
    Result<String> addItem(AddCartRequest request);
    Result<String> deleteItem(Long id);
    Result<String> addCoupon(String coupon);
}
