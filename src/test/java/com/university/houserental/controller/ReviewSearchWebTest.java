package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.ReviewController;
import com.university.houserental.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
@Import(SecurityConfig.class)
class ReviewSearchWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean ReviewService reviews;
    @MockitoBean UserDetailsService users;

    @Test
    void publicReviewSearchRendersPaginationAndKeepsFilters() throws Exception {
        when(reviews.search(eq(1L), any())).thenReturn(new PageImpl<>(java.util.List.of(), PageRequest.of(0, 10), 21));
        mvc.perform(get("/listings/1/reviews").param("rating", "5").param("from", "2026-12-01")
                        .param("order", "ratingHigh").param("secondary", "oldest"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Có 21 đánh giá phù hợp")))
                .andExpect(content().string(containsString("/js/confirm-actions.js")))
                .andExpect(content().string(containsString("rating=5")))
                .andExpect(content().string(containsString("page=1")))
                .andExpect(content().string(containsString("secondary=oldest")));
    }

    @Test
    void realPageRendersRangeForPartialLastPage() throws Exception {
        var review = mock(com.university.houserental.entity.Review.class);
        var author = mock(com.university.houserental.entity.Account.class);
        when(review.getAuthor()).thenReturn(author);
        when(author.getName()).thenReturn("Lan");
        when(reviews.search(eq(1L), any())).thenReturn(
                new PageImpl<>(java.util.List.of(review, review, review), PageRequest.of(2, 10), 23));
        mvc.perform(get("/listings/1/reviews").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đang hiển thị 21–23 trong 23 đánh giá")));
    }
}
