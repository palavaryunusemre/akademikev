package com.eva.akademikev.types.dtos.output;

import java.util.UUID;

public record TeachersOutput(UUID teacherId, String firstName, String lastName, String subExams, String lessonName, String pictureUrl,String videoUrl) {
}
