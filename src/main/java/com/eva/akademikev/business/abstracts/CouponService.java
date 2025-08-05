package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.CouponOutput;
import com.eva.akademikev.types.request.CouponCreateRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface CouponService {
    Result<String> addCoupon(String coupon);
    DataResult<List<CouponOutput>> createCoupon(CouponCreateRequest request);
}
