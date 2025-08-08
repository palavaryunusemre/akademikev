package com.eva.akademikev.cronJob;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import static com.eva.akademikev.config.CacheConstants.*;

@Component
@RequiredArgsConstructor
public class CacheCleanScheduler {
    private final CacheManager cacheManager;
    @Scheduled(cron = "0 0 */12 * * *")
    public void clearMeetingRecordsCache() {
        try {
            Cache cache = cacheManager.getCache(MEETING_RECORDS);
            if (cache != null) {
                cache.clear();
                System.out.println("meetingRecords cache temizlendi: " + new Date());
            }
        } catch (Exception e) {
            System.err.println("Cache temizleme hatası: " + e.getMessage());
        }
    }
}
