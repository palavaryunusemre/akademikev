package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.SubscriptionService;
import com.eva.akademikev.dataAccess.abstracts.DiscountDao;
import com.eva.akademikev.dataAccess.abstracts.StudentTeacherDao;
import com.eva.akademikev.dataAccess.abstracts.SubscriptionTypeDao;
import com.eva.akademikev.entities.concretes.Discount;
import com.eva.akademikev.entities.concretes.SubscriptionType;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.types.dtos.output.SubscriptionCountOutput;
import com.eva.akademikev.types.dtos.output.SubscriptionTypeOutput;
import com.eva.akademikev.types.request.SubscriptionRequest;
import com.eva.akademikev.types.request.SubscriptionTypeDiscountRequest;
import com.eva.akademikev.types.request.UpdateSubscriptionTypeRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionManager implements SubscriptionService {
    private final SubscriptionTypeDao subscriptionTypeDao;
    private final DiscountDao discountDao;
    private final StudentTeacherDao studentTeacherDao;
    @Override
    public Result<String> create(SubscriptionRequest request) {
        if (subscriptionTypeDao.findByClassType(ClassType.valueOf(request.getClassType())) != null)
            return new Result<>(false, 5005, String.format("%s plana ait kayıt mevcuttur", request.getClassType()));
        SubscriptionType subscriptionType = SubscriptionType.builder()
                .name(request.getName().trim())
                .description(request.getDescription().trim())
                .classType(ClassType.valueOf(request.getClassType().toUpperCase()))
                .price(request.getPrice())
                .build();
        subscriptionTypeDao.save(subscriptionType);
        return new Result<>(true,200);
    }

    @Override
    public DataResult<List<SubscriptionTypeOutput>> getAllSubscriptions() {
        return new DataResult<>(subscriptionTypeDao.getAllSubscriptionType(),true,200);
    }
    @Transactional
    @Override
    public Result<String> updateSubscriptionType(UpdateSubscriptionTypeRequest request) {
        if(subscriptionTypeDao.updateSubscriptionType(request.getId(),request.getName().trim(),request.getDescription().trim(),request.getPrice()) == 0){
            return new Result<>(false,5005,"Güncelleme esnasında bir hata oluştu.");
        }
        return new Result<>(true,200);
    }
    @Override
    public Result<String> updateSubscriptionDiscount(SubscriptionTypeDiscountRequest request) {
        Discount discount = discountDao.findById(request.getDiscountId()).get();
        SubscriptionType subscriptionType = subscriptionTypeDao.findById(request.getSubscriptionTypeId()).get();
        subscriptionType.setDiscounts(discount);
        subscriptionTypeDao.save(subscriptionType);
        return new Result<>(true,200);
    }
    @Override
    public DataResult<List<SubscriptionCountOutput>> subscriptionCount() {
        List<SubscriptionCountOutput> outputs = studentTeacherDao.countTotalSubscriptionsByDay().stream().map(
                index-> new SubscriptionCountOutput(
                        (Long) index[1],
                        (Date) index[0]
                )).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
}
