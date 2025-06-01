package com.eva.akademikev.cronJob;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.eva.akademikev.config.CacheConstants.*;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClassSubscriptionScheduler {

    private final EntityManager entityManager;

    private final CacheManager cacheManager;
    @Transactional
    @Scheduled(cron = "0 */1 * * * *")
    public void updateClassSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        Query nativeQuery = entityManager.createNativeQuery(
                "UPDATE classes c " +
                        "SET new_subscriptions = false " +
                        "WHERE c.new_subscriptions = true " +
                        "AND EXISTS (" +
                        "   SELECT 1 FROM teacher_class_times t " +
                        "   WHERE t.class_id = c.id " +
                        "   AND t.date <= :now" +
                        ")"
        );
        nativeQuery.setParameter("now", Timestamp.valueOf(now));
        int updatedRows = nativeQuery.executeUpdate();


        // İlk ders tarihi gelecekte olan, kotası dolmamış ve aboneliği kapalı olan sınıfları tekrar aç
        Query reopenSubscriptionsQuery = entityManager.createNativeQuery(
                "UPDATE classes c " +
                        "SET new_subscriptions = true " +
                        "WHERE c.new_subscriptions = false " +
                        "AND (SELECT COUNT(*) FROM subscriptions s WHERE s.class = c.id) < c.quota " +
                        "AND (" +
                        "   NOT EXISTS (SELECT 1 FROM subscriptions s WHERE s.class = c.id) " +
                        "   OR c.class_type <> 'GROUP'" +
                        ") " +
                        "AND EXISTS (" +
                        "   SELECT 1 FROM teacher_class_times t " +
                        "   WHERE t.class_id = c.id " +
                        "   AND t.date > :now " +
                        "   ORDER BY t.date ASC LIMIT 1" +
                        ")"
        );
        reopenSubscriptionsQuery.setParameter("now", Timestamp.valueOf(now));
        int reopenedRows = reopenSubscriptionsQuery.executeUpdate();

        if (updatedRows > 0 || reopenedRows > 0) {
            clearTeacherSearchCache();
            log.info("{} sınıfın abonelik durumu güncellendi ve önbellek temizlendi", updatedRows+reopenedRows);
        }
    }

    private void clearTeacherSearchCache() {
        try {
            if (cacheManager.getCache(SEARCH_TEACHER) != null) {
                cacheManager.getCache(SEARCH_TEACHER).clear();
                log.info("SEARCH_TEACHER önbelleği başarıyla temizlendi");
            } else {
                log.warn("SEARCH_TEACHER önbelleği bulunamadı");
            }
        } catch (Exception e) {
            log.error("SEARCH_TEACHER önbelleği temizlenirken hata oluştu", e);
        }
    }
}
