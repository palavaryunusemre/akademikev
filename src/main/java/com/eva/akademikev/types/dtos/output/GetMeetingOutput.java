package com.eva.akademikev.types.dtos.output;

import java.time.LocalDateTime;
import java.util.UUID;

public record GetMeetingOutput(Long id, String meetingName, Integer classTimeId, Long educationPackageLessonTimeId, UUID teacherId, String teacherName,
                               LocalDateTime nextLessonTime) {
}
