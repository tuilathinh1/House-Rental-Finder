package com.university.houserental.service;

import com.university.houserental.dto.DashboardStats;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ListingRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private final AccountRepository accounts;
    private final ListingRepository listings;
    private final ViewingRequestRepository viewings;

    public DashboardService(AccountRepository accounts, ListingRepository listings, ViewingRequestRepository viewings) {
        this.accounts = accounts;
        this.listings = listings;
        this.viewings = viewings;
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        return new DashboardStats(accounts.count(), listings.countByStatus("AVAILABLE"),
                listings.countByStatus("ARCHIVED"), viewings.countByStatus("PENDING"),
                viewings.countByStatus("CONFIRMED"), viewings.countByStatus("DECLINED"),
                viewings.countByStatus("CANCELLED"), viewings.countByStatus("EXPIRED"));
    }
}
