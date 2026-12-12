package com.university.houserental.dto;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Pagination {
    private Pagination() {}

    public static void requireValidPage(int page) {
        // Prevent excessive offsets and overflow when Spring Data converts an offset to int.
        if (page < 0 || page > 100_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số trang không hợp lệ");
        }
    }
}
