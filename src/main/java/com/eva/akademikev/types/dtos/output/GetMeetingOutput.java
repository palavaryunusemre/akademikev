package com.eva.akademikev.types.dtos.output;

public record GetMeetingOutput(Long id, String meetingName, Integer classTimeId, Long educationPackageLessonTimeId) {
}
