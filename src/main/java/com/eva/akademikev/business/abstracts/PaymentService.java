package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.entities.concretes.ShoppingCart;
import com.eva.akademikev.types.dtos.input.ProductInput;
import com.eva.akademikev.types.request.PaymentCallbackRequest;
import com.eva.akademikev.types.request.StudentSubcriptionRequest;
import com.eva.akademikev.utilities.result.Result;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface PaymentService {
    Result<String> generatePaymentToken(StudentSubcriptionRequest request, List<ShoppingCart> productInputs, double amount) throws Exception;
    ResponseEntity<String> handlePaymentCallback(PaymentCallbackRequest request);
    Result<String> verifyPayment(String merchantOid);
}
