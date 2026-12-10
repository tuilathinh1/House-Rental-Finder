package com.university.houserental.controller.web;

import com.university.houserental.service.ListingExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import java.nio.charset.StandardCharsets;
import java.security.Principal;

@Controller
public class ExportController {
    private final ListingExportService exports;
    public ExportController(ListingExportService exports) { this.exports = exports; }

    @GetMapping("/listings/export")
    public ResponseEntity<byte[]> export(Principal principal) {
        byte[] csv = exports.exportOwnerListings(principal.getName()).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"my-listings.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv);
    }
}
