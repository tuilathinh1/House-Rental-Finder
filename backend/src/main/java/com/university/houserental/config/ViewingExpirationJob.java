package com.university.houserental.config;

import com.university.houserental.service.ViewingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@ConditionalOnProperty(name = "app.viewing-expiration.enabled", havingValue = "true", matchIfMissing = true)
public class ViewingExpirationJob {
    private static final Logger log = LoggerFactory.getLogger(ViewingExpirationJob.class);
    private final ViewingService viewings;
    public ViewingExpirationJob(ViewingService viewings) { this.viewings = viewings; }

    @Scheduled(fixedDelayString = "${app.viewing-expiration.interval-ms:300000}",
               initialDelayString = "${app.viewing-expiration.initial-delay-ms:60000}")
    public void expirePendingRequests() {
        LocalDateTime cutoff = LocalDateTime.now();
        // Bound each run so a backlog does not monopolize the scheduler.
        for (Long id : viewings.expiredPendingIds(cutoff)) {
            try {
                viewings.expirePending(id, cutoff);
            } catch (RuntimeException ex) {
                log.error("Could not expire viewing request {}", id, ex);
            }
        }
    }
}
