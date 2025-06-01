package com.eva.akademikev.cronJob;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TeacherScheduler {
    private final JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 0 * * *")
    public void checkMeetingDurations() {
        try {
            String updateQuery = """
                UPDATE users
                SET super_activate = false
                WHERE super_activate = true 
                AND created_at + INTERVAL '7 day' < CURRENT_TIMESTAMP
                AND user_type = 'FREE'
                AND role = 'TEACHER'
            """;

            int updatedCount = jdbcTemplate.update(updateQuery);

            if (updatedCount > 0) {
                log.info("{} Yayıncı abonelik pasif duruma düşürüldü.", updatedCount);
            }

        } catch (Exception e) {
            log.error("Yayıncı aboneliği kontrolü sırasında hata oluştu: ", e);
        }
    }
}