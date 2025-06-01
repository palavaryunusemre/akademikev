package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.SubscriptionCountOutput;
import com.eva.akademikev.types.dtos.output.SubscriptionTypeOutput;
import com.eva.akademikev.types.request.SubscriptionRequest;
import com.eva.akademikev.types.request.SubscriptionTypeDiscountRequest;
import com.eva.akademikev.types.request.UpdateSubscriptionTypeRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface SubscriptionService {
    Result<String> create(SubscriptionRequest request);
    DataResult<List<SubscriptionTypeOutput>> getAllSubscriptions();
    Result<String> updateSubscriptionType(UpdateSubscriptionTypeRequest request);
    Result<String> updateSubscriptionDiscount(SubscriptionTypeDiscountRequest request);
    DataResult<List<SubscriptionCountOutput>> subscriptionCount();
}
