package com.eva.akademikev.cronJob;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionScheduler {
    private final JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 0 * * *")
    public void checkMeetingDurations() {
        try {
            String updateQuery = """
                    UPDATE subscriptions s
                    SET status = false
                    FROM student_teacher st
                    JOIN users u ON st.student_id = u.id
                    WHERE st.subscription_id = s.id
                      AND s.status = true
                      AND s.end_date < CURRENT_TIMESTAMP
                      AND u.user_type != 'FREE';
                    """;

            int updatedCount = jdbcTemplate.update(updateQuery);

            if (updatedCount > 0) {
                log.info("{} Abonelik pasif duruma düşürüldü.", updatedCount);
            }

        } catch (Exception e) {
            log.error("Abonelik kontrolü sırasında hata oluştu: ", e);
        }
    }
}