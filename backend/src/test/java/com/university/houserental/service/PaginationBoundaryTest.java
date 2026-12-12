package com.university.houserental.service;

import com.university.houserental.repository.AuditEventRepository;
import com.university.houserental.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaginationBoundaryTest {
    @Test
    void auditAndNotificationsRejectInvalidOffsetsWithoutQueryingDatabase() {
        AuditEventRepository auditRepository = mock(AuditEventRepository.class);
        NotificationRepository notificationRepository = mock(NotificationRepository.class);
        AuditService audit = new AuditService(auditRepository);
        NotificationService notifications = new NotificationService(notificationRepository);
        for (int invalid : new int[]{-1, 100001, Integer.MAX_VALUE}) {
            assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                    () -> audit.recent(invalid)).getStatusCode());
            assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                    () -> notifications.mine("tenant@example.com", invalid)).getStatusCode());
        }
        verifyNoInteractions(auditRepository, notificationRepository);
    }
}
