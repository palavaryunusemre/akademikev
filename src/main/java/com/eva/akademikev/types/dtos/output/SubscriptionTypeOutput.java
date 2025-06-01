package com.eva.akademikev.types.dtos.output;

import com.eva.akademikev.enums.ClassType;

public record SubscriptionTypeOutput(Integer id, String name, String description, ClassType classType, Double price) {
}
