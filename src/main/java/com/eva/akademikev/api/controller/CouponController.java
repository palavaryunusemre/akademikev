package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.CouponService;
import com.eva.akademikev.types.dtos.output.CouponOutput;
import com.eva.akademikev.types.request.CouponCreateRequest;
import com.eva.akademikev.types.request.CreateTeacherCouponRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.eva.akademikev.config.RestApis.*;
@RestController
@RequestMapping(COUPON)
@RequiredArgsConstructor
public class CouponController {
    private final CouponService couponService;
    @PostMapping(ADD_COUPON)
    public ResponseEntity<Result<String>> addCoupon(@Valid @RequestParam String coupon){
        return ResponseEntity.ok(this.couponService.addCoupon(coupon));
    }
    @PostMapping(CREATE_COUPON)
    public ResponseEntity<DataResult<List<CouponOutput>>> createCoupon(@Valid @RequestBody CouponCreateRequest request){
        return ResponseEntity.ok(this.couponService.createCoupon(request));
    }
    @PostMapping(CREATE_TEACHER_COUPON)
    public ResponseEntity<DataResult<List<CouponOutput>>> createTeacherCoupon(@Valid @RequestBody CreateTeacherCouponRequest request){
        return ResponseEntity.ok(this.couponService.createTeacherCoupon(request));
    }
}
