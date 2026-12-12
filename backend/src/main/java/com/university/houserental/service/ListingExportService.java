package com.university.houserental.service;

import com.university.houserental.entity.Listing;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ListingExportService {
    private final ListingService listings;
    public ListingExportService(ListingService listings) { this.listings = listings; }

    public String exportOwnerListings(String email) {
        List<Listing> rows = listings.ownerListings(email);
        StringBuilder csv = new StringBuilder("\ufeffid,title,district,address,monthly_rent,bedrooms,area,status\r\n");
        for (Listing listing : rows) {
            csv.append(listing.getId()).append(',')
                    .append(cell(listing.getTitle())).append(',')
                    .append(cell(listing.getDistrict())).append(',')
                    .append(cell(listing.getAddress())).append(',')
                    .append(listing.getMonthlyRent().toPlainString()).append(',')
                    .append(listing.getBedrooms()).append(',')
                    .append(listing.getArea()).append(',')
                    .append(cell(listing.getStatus())).append("\r\n");
        }
        return csv.toString();
    }

    private String cell(String value) {
        String text = value == null ? "" : value;
        String trimmed = text.stripLeading();
        if (!trimmed.isEmpty() && "=+-@".indexOf(trimmed.charAt(0)) >= 0) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
