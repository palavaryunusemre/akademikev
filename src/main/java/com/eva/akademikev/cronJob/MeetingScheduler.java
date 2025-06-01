package com.eva.akademikev.cronJob;

import com.eva.akademikev.services.concretes.BBBMeetingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class MeetingScheduler {
    private final JdbcTemplate jdbcTemplate;
    private final BBBMeetingService bbbMeetingService;

    /*

    @Scheduled(cron = "0 * * * * *")
    public void checkMeetingDurations() {
        try {
            String updateQuery = """
                UPDATE meetings 
                SET is_active = false,
                    end_time = start_time + (CAST(duration AS INTEGER) * INTERVAL '1 minute')
                WHERE is_active = true 
                AND start_time + (CAST(duration AS INTEGER) * INTERVAL '1 minute') < CURRENT_TIMESTAMP
            """;

            int updatedCount = jdbcTemplate.update(updateQuery);

            if (updatedCount > 0) {
                log.info("{} adet süresi dolmuş toplantı kapatıldı", updatedCount);
            }

        } catch (Exception e) {
            log.error("Toplantı süre kontrolü sırasında hata oluştu", e);
        }
    }*/
    @Scheduled(cron = "0 */1 * * * *")
    public void checkActiveMeetings() {
        try {
            String selectQuery = "SELECT id, meeting_id FROM meetings WHERE is_active = true " +
                    "AND start_time IS NOT NULL AND (NOW() - start_time) >= INTERVAL '1 minute'";
            List<Map<String, Object>> activeMeetings = jdbcTemplate.queryForList(selectQuery);

            int deactivatedCount = 0;

            for (Map<String, Object> meeting : activeMeetings) {
                String meetingId = (String) meeting.get("meeting_id");
                Long id = (Long) meeting.get("id");

                boolean isReallyActive = bbbMeetingService.isMeetingRunning(meetingId);

                if (!isReallyActive) {
                    String updateQuery = "UPDATE meetings SET is_active = false WHERE id = ?";
                    jdbcTemplate.update(updateQuery, id);
                    deactivatedCount++;
                }
            }

            if (deactivatedCount > 0) {
                log.info("{} adet toplantı BBB kontrolü sonrası kapatıldı", deactivatedCount);
            }

        } catch (Exception e) {
            log.error("BBB toplantı durumu kontrolü sırasında hata oluştu", e);
        }
    }
}