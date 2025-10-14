package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.CouponOutput;
import com.eva.akademikev.types.request.CouponCreateRequest;
import com.eva.akademikev.types.request.CreateTeacherCouponRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;
import java.util.UUID;

public interface CouponService {
    Result<String> addCoupon(String coupon);
    DataResult<List<CouponOutput>> createCoupon(CouponCreateRequest request);
    DataResult<List<CouponOutput>> createTeacherCoupon(CreateTeacherCouponRequest request);
}
