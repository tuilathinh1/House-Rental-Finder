package com.university.houserental.service;

import com.university.houserental.config.ViewingExpirationJob;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ViewingExpirationJobTest {
    @Test
    void failureOnOneRequestDoesNotPreventNextRequest() {
        ViewingService service = mock(ViewingService.class);
        when(service.expiredPendingIds(any())).thenReturn(List.of(1L, 2L));
        when(service.expirePending(eq(1L), any())).thenThrow(new IllegalStateException("test failure"));
        new ViewingExpirationJob(service).expirePendingRequests();
        verify(service).expirePending(eq(2L), any());
    }
}
