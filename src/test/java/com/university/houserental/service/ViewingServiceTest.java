package com.university.houserental.service;

import com.university.houserental.entity.Account;
import com.university.houserental.entity.Listing;
import com.university.houserental.entity.ViewingRequest;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ListingRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ViewingServiceTest {
    private final ViewingRequestRepository viewings = mock(ViewingRequestRepository.class);
    private final ListingRepository listings = mock(ListingRepository.class);
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final AuditService audit = mock(AuditService.class);
    private final NotificationService notifications = mock(NotificationService.class);
    private final ViewingService service = new ViewingService(viewings, listings, accounts, audit, notifications);
    private ViewingRequest request;

    @BeforeEach
    void setUp() {
        Account owner = new Account("Chủ nhà", "owner@example.com", "hash", "LANDLORD");
        org.springframework.test.util.ReflectionTestUtils.setField(owner, "id", 10L);
        Account tenant = new Account("Người thuê", "tenant@example.com", "hash", "TENANT");
        Listing listing = new Listing(owner, "Phòng", "Thủ Đức", "1 Đường A",
                new BigDecimal("4000000"), 1, 25, "Phòng sáng");
        request = new ViewingRequest(listing, tenant, LocalDateTime.now().plusDays(1), "");
        when(viewings.findListingIdById(1L)).thenReturn(Optional.of(1L));
        when(listings.findOwnerIdById(1L)).thenReturn(Optional.of(10L));
        when(accounts.findForUpdateById(10L)).thenReturn(Optional.of(owner));
        when(listings.findForUpdate(1L)).thenReturn(Optional.of(listing));
        when(viewings.findForResponse(1L)).thenReturn(Optional.of(request));
    }

    @Test
    void ownerCanConfirmPendingRequest() {
        service.respond(1L, "owner@example.com", "CONFIRMED");
        assertEquals("CONFIRMED", request.getStatus());
    }

    @Test
    void anotherOwnerCannotRespond() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.respond(1L, "other@example.com", "CONFIRMED"));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        assertEquals("PENDING", request.getStatus());
    }

    @Test
    void aDecisionCannotBeOverwritten() {
        service.respond(1L, "owner@example.com", "CONFIRMED");
        assertThrows(IllegalStateException.class,
                () -> service.respond(1L, "owner@example.com", "DECLINED"));
        assertEquals("CONFIRMED", request.getStatus());
    }

    @Test
    void archivedListingCannotBeConfirmed() {
        request.getListing().archive();
        assertThrows(IllegalStateException.class,
                () -> service.respond(1L, "owner@example.com", "CONFIRMED"));
        assertEquals("PENDING", request.getStatus());
        verifyNoInteractions(audit, notifications);
    }

    @Test
    void onlyTenantCanCancelTheirUpcomingRequest() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.cancel(1L, "other@example.com"));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        assertEquals("PENDING", request.getStatus());
        service.cancel(1L, "tenant@example.com");
        assertEquals("CANCELLED", request.getStatus());
        verify(notifications).send(eq(request.getListing().getOwner()), contains("hủy lịch"));
    }

    @Test
    void pastViewingIsRejectedBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> service.request(1L, "tenant@example.com", LocalDateTime.now().minusDays(1), ""));
        verifyNoInteractions(listings, accounts, viewings);
    }
}
