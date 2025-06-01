package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.BasketService;
import com.eva.akademikev.types.dtos.output.BasketOutput;
import com.eva.akademikev.types.request.AddCartRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(BASKET)
@RequiredArgsConstructor
public class BasketController {
    private final BasketService basketService;
    @GetMapping(GET_ITEM)
    public ResponseEntity<DataResult<List<BasketOutput>>> getBasket(@Valid @RequestParam UUID id){
        return ResponseEntity.ok(this.basketService.getItem(id));
    }
    @PostMapping(ADD_ITEM)
    public ResponseEntity<Result<String>> addItem(@Valid @RequestBody AddCartRequest request){
        return ResponseEntity.ok(this.basketService.addItem(request));
    }
    @DeleteMapping(DELETE_ITEM)
    public ResponseEntity<Result<String>> deleteItem(@Valid @RequestParam Long id){
        return ResponseEntity.ok(this.basketService.deleteItem(id));
    }
    @PostMapping(ADD_COUPON)
    public ResponseEntity<Result<String>> addCoupon(@Valid @RequestParam String coupon){
        return ResponseEntity.ok(this.basketService.addCoupon(coupon));
    }
}
