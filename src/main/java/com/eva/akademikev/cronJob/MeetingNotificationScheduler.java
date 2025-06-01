package com.eva.akademikev.cronJob;

import com.eva.akademikev.dataAccess.abstracts.NotificationDao;
import com.eva.akademikev.dataAccess.abstracts.TeacherClassTimeDao;
import com.eva.akademikev.entities.concretes.MeetingNotification;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.types.dtos.output.MeetingNotificationOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MeetingNotificationScheduler {
    private final TeacherClassTimeDao teacherClassTimeDao;
    private final EmailService emailService;
    private final NotificationDao notificationDao;

    @Scheduled(cron = "0 */1 * * * *")
    public void sendMeetingNotifications() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime fiveMinutesFromNow = now.plusMinutes(5).truncatedTo(ChronoUnit.SECONDS);

        List<MeetingNotificationOutput> teacherUpcomingMeetings = teacherClassTimeDao
                .findTeacherUpcomingClassTimesForNotification(now,fiveMinutesFromNow);
        for (MeetingNotificationOutput meeting : teacherUpcomingMeetings) {
            try {
                MeetingNotification teacherNotification = new MeetingNotification();
                teacherNotification.setTctId(meeting.getTctId());
                teacherNotification.setUserId(meeting.getUserId());
                teacherNotification.setNotificationSent(true);
                teacherNotification.setSentAt(now);
                notificationDao.save(teacherNotification);
                emailService.sendTeacherMeetingNotification(meeting);
            } catch (Exception e) {
                log.error("Failed to send notification for meeting: " + meeting.getTctId(), e);
            }
        }
        List<MeetingNotificationOutput> studentUpcomingMeetings = teacherClassTimeDao
                .findStudentUpcomingClassTimesForNotification(now,fiveMinutesFromNow);
        for (MeetingNotificationOutput meeting : studentUpcomingMeetings) {
            try {
                MeetingNotification studentNotification = new MeetingNotification();
                studentNotification.setTctId(meeting.getTctId());
                studentNotification.setUserId(meeting.getUserId());
                studentNotification.setNotificationSent(true);
                studentNotification.setSentAt(now);
                notificationDao.save(studentNotification);
                emailService.sendStudentMeetingNotification(meeting);
            } catch (Exception e) {
                log.error("Failed to send notification for meeting: " + meeting.getTctId(), e);
            }
        }
    }
}
