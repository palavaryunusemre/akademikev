package com.eva.akademikev.types.dtos.output;

import java.util.UUID;

public record BasketOutput (Long id, String nickName, String productName, String subExamName, String lessonName, Long lessonCount, Double price, UUID teacherId,
                            String productId, Double discount, Double discountPrice, String discountText, String notes){}
