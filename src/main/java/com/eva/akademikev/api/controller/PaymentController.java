package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.PaymentService;
import com.eva.akademikev.types.request.PaymentCallbackRequest;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.eva.akademikev.config.RestApis.*;
@RestController
@RequestMapping(PAYMENT)
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    @PostMapping(value = PAYMENT_CALLBACK,consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> paymentCallback(@ModelAttribute PaymentCallbackRequest request) {
        return paymentService.handlePaymentCallback(request);
    }
    @PostMapping(PAYMENT_VERIFY)
    public ResponseEntity<Result<String>> paymentVerify(@Valid @RequestParam String merchantOid){
        return ResponseEntity.ok(paymentService.verifyPayment(merchantOid));
    }
}
