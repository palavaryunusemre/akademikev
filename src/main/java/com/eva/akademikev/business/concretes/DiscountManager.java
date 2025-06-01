package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.DiscountService;
import com.eva.akademikev.dataAccess.abstracts.DiscountDao;
import com.eva.akademikev.dataAccess.abstracts.SubscriptionTypeDao;
import com.eva.akademikev.entities.concretes.Discount;
import com.eva.akademikev.entities.concretes.SubscriptionType;
import com.eva.akademikev.types.dtos.output.DiscountOutput;
import com.eva.akademikev.types.request.CreateDiscountRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DiscountManager implements DiscountService {
    private final DiscountDao discountDao;
    private final SubscriptionTypeDao subscriptionTypeDao;
    @Override
    public Result<String> createDiscount(CreateDiscountRequest request) {
        Discount discount = Discount.builder()
                .text(request.getText().trim())
                .proportion(request.getProportion())
                .build();
        discountDao.save(discount);
        return new Result<>(true,200);
    }
    @Override
    public DataResult<List<DiscountOutput>> getDiscount() {
        return new DataResult<>(discountDao.getDiscount(),true,200);
    }
    @Override
    @Transactional
    public Result<String> deleteDiscount(Long id) {
        Optional<Discount> discount = discountDao.findById(id);
        if(discount.isEmpty())
            return new Result<>(false,5005,"İndirim bulunamadı.");
        List<SubscriptionType> subscriptionTypes = subscriptionTypeDao.findByDiscountsId(id);
        for(SubscriptionType index : subscriptionTypes){
            index.setDiscounts(null);
            subscriptionTypeDao.save(index);
        }
        discountDao.delete(discount.get());
        return new Result<>(true,200);
    }
}
