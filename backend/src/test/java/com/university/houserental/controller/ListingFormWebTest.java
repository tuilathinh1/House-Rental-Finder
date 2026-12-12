package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.ListingController;
import com.university.houserental.service.ListingPhotoService;
import com.university.houserental.service.ListingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ListingController.class)
@Import(SecurityConfig.class)
class ListingFormWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean ListingService listings;
    @MockitoBean ListingPhotoService photos;
    @MockitoBean UserDetailsService users;

    @Test
    @WithMockUser(username = "owner@example.com", roles = "LANDLORD")
    void formRendersAndServerRejectsInvalidValues() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(
                User.withUsername("owner@example.com").password("hash").roles("LANDLORD").build());
        when(listings.availableAmenities()).thenReturn(List.of());
        mvc.perform(get("/listings/new")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/js/listing-validation.js")))
                .andExpect(content().string(containsString("id=\"error-title\"")));
        mvc.perform(post("/listings").with(csrf()).param("title", "   ").param("district", "Thủ Đức")
                        .param("address", "1 Đường A").param("monthlyRent", "-1")
                        .param("bedrooms", "1").param("area", "25").param("description", "Phòng sáng"))
                .andExpect(status().isOk()).andExpect(view().name("listings/form"))
                .andExpect(model().attributeHasFieldErrors("form", "title", "monthlyRent"));
        verify(listings, never()).create(any(), anyString());
    }

    @Test
    void oversizedPageReturnsBadRequestForPublicSearch() throws Exception {
        when(listings.availableAmenities()).thenReturn(List.of());
        mvc.perform(get("/listings").param("page", "2147483647").param("size", "100"))
                .andExpect(status().isBadRequest());
        verify(listings, never()).search(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void secondarySortIsPreservedInPaginationAndInvalidValuesAreRejected() throws Exception {
        when(listings.availableAmenities()).thenReturn(List.of());
        when(listings.search(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 21));
        when(photos.firstPhotos(any())).thenReturn(java.util.Map.of());
        mvc.perform(get("/listings").param("order", "priceAsc").param("secondary", "areaDesc"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("secondary=areaDesc")))
                .andExpect(content().string(containsString("Diện tích giảm dần")));
        mvc.perform(get("/listings").param("secondary", "invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "owner@example.com", roles = "LANDLORD")
    void ownerSearchUsesPrincipalAndKeepsFiltersWhenPaging() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(
                User.withUsername("owner@example.com").password("hash").roles("LANDLORD").build());
        when(listings.availableAmenities()).thenReturn(List.of());
        when(listings.searchOwned(anyString(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 21));
        mvc.perform(get("/listings/mine").param("keyword", "Nha").param("status", "ARCHIVED")
                        .param("minRent", "1000").param("order", "priceAsc").param("secondary", "areaDesc"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("status=ARCHIVED")))
                .andExpect(content().string(containsString("secondary=areaDesc")))
                .andExpect(content().string(containsString("page=1")));
        verify(listings).searchOwned(eq("owner@example.com"), eq("Nha"), isNull(), eq("ARCHIVED"),
                eq(new java.math.BigDecimal("1000")), isNull(), any());
        mvc.perform(get("/listings/mine").param("size", "200")).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void tenantCannotOpenOwnerListings() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        mvc.perform(get("/listings/mine")).andExpect(status().isForbidden());
        verify(listings, never()).searchOwned(anyString(), any(), any(), any(), any(), any(), any());
    }
}
