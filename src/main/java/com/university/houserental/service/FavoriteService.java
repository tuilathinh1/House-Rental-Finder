package com.university.houserental.service;

import com.university.houserental.entity.Account;
import com.university.houserental.entity.Favorite;
import com.university.houserental.entity.Listing;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.FavoriteRepository;
import com.university.houserental.repository.ListingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class FavoriteService {
    private final FavoriteRepository favorites;
    private final AccountRepository accounts;
    private final ListingRepository listings;

    public FavoriteService(FavoriteRepository favorites, AccountRepository accounts, ListingRepository listings) {
        this.favorites = favorites;
        this.accounts = accounts;
        this.listings = listings;
    }

    @Transactional
    public void add(Long listingId, String email) {
        Listing listing = listings.findForUpdate(listingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!listing.getStatus().equals("AVAILABLE")) throw new ResponseStatusException(HttpStatus.CONFLICT);
        Account account = accounts.findByEmailIgnoreCase(email).orElseThrow();
        if (!favorites.existsByAccountIdAndListingId(account.getId(), listingId)) {
            favorites.save(new Favorite(account, listing));
        }
    }

    @Transactional
    public void remove(Long listingId, String email) {
        Account account = accounts.findByEmailIgnoreCase(email).orElseThrow();
        favorites.deleteByAccountIdAndListingId(account.getId(), listingId);
    }

    @Transactional(readOnly = true)
    public List<Favorite> mine(String email) {
        return favorites.findByAccountEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }
}
