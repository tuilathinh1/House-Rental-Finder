package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.ListingController;
import com.university.houserental.dto.ListingDetails;
import com.university.houserental.service.ListingPhotoService;
import com.university.houserental.service.ListingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ListingController.class)
@Import(SecurityConfig.class)
class ListingDetailsWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean ListingService listings;
    @MockitoBean ListingPhotoService photos;
    @MockitoBean UserDetailsService users;

    @Test
    void guestCanSeeAllPhotosAndEscapedDescription() throws Exception {
        when(listings.publicDetails(1L)).thenReturn(new ListingDetails(1L, "Nha dep", "Quan 1", "1 Road",
                new BigDecimal("4000000"), 1, 25, "<script>alert(1)</script>", List.of("Wifi", "Ban cong")));
        when(photos.photoIds(1L)).thenReturn(List.of(10L, 11L));
        mvc.perform(get("/listings/1")).andExpect(status().isOk()).andExpect(view().name("listings/details"))
                .andExpect(content().string(containsString("/photos/10")))
                .andExpect(content().string(containsString("/photos/11")))
                .andExpect(content().string(containsString("Wifi")))
                .andExpect(content().string(not(containsString("<script>alert(1)</script>"))));
        mvc.perform(get("/listings/new")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/listings/mine")).andExpect(status().is3xxRedirection());
    }

    @Test
    void hiddenOrMissingListingIsNotAvailableToGuests() throws Exception {
        when(listings.publicDetails(2L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mvc.perform(get("/listings/2")).andExpect(status().isNotFound());
    }
}
