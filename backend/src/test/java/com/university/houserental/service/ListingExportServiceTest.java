package com.university.houserental.service;

import com.university.houserental.entity.Account;
import com.university.houserental.entity.Listing;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListingExportServiceTest {
    @Test
    void escapesCsvAndNeutralizesSpreadsheetFormulas() {
        ListingService listings = mock(ListingService.class);
        Account owner = new Account("Owner", "owner@example.com", "hash", "LANDLORD");
        Listing listing = new Listing(owner, "=1+1", "Thủ Đức", "Số 1, \"Đường A\"",
                new BigDecimal("4000000"), 1, 25, "Mô tả");
        when(listings.ownerListings("owner@example.com")).thenReturn(List.of(listing));
        String csv = new ListingExportService(listings).exportOwnerListings("owner@example.com");
        assertTrue(csv.startsWith("\ufeffid,title,"));
        assertTrue(csv.contains("\"'=1+1\""));
        assertTrue(csv.contains("\"Số 1, \"\"Đường A\"\"\""));
        verify(listings).ownerListings("owner@example.com");
    }
}
