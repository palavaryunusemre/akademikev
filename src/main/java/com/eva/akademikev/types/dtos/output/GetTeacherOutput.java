package com.eva.akademikev.types.dtos.output;

import java.util.UUID;

public record GetTeacherOutput(UUID id, String firstName, String lastName, String nickName, String email, String diploma, String pictureUrl) {
}
