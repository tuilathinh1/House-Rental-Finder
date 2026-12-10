package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.ListingPhotoController;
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
import java.util.List;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ListingPhotoController.class)
@Import(SecurityConfig.class)
class ListingPhotoPageTest {
    @Autowired MockMvc mvc;
    @MockitoBean ListingPhotoService photos;
    @MockitoBean ListingService listings;
    @MockitoBean UserDetailsService users;

    @Test
    @WithMockUser(username = "owner@example.com", roles = "LANDLORD")
    void ownerGetsPreviewControlsAndBlobImagePolicy() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(
                User.withUsername("owner@example.com").password("hash").roles("LANDLORD").build());
        when(photos.photoIds(1L)).thenReturn(List.of());
        mvc.perform(get("/listings/1/photos")).andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", containsString("img-src 'self' blob:")))
                .andExpect(content().string(containsString("id=\"photo-preview\"")))
                .andExpect(content().string(containsString("/js/photo-preview.js")));
    }

    @Test
    @WithMockUser(username = "owner@example.com", roles = "LANDLORD")
    void invalidPhotoReturnsToManagementWithReasonAndExistingPhotos() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(
                User.withUsername("owner@example.com").password("hash").roles("LANDLORD").build());
        when(photos.photoIds(1L)).thenReturn(List.of(5L));
        MockMultipartFile file = new MockMultipartFile("file", "fake.png", "image/png", new byte[]{1});
        doThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không đọc được ảnh"))
                .when(photos).upload(1L, "owner@example.com", file);
        mvc.perform(multipart("/listings/1/photos").file(file).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("listings/photos"))
                .andExpect(content().string(containsString("Không đọc được ảnh")))
                .andExpect(content().string(containsString("Vui lòng chọn lại ảnh")))
                .andExpect(content().string(containsString("/photos/5")));
    }

    @Test
    @WithMockUser(username = "owner@example.com", roles = "LANDLORD")
    void forbiddenUploadDoesNotRenderOwnersManagementPage() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(
                User.withUsername("owner@example.com").password("hash").roles("LANDLORD").build());
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[]{1});
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN)).when(photos).upload(1L, "owner@example.com", file);
        mvc.perform(multipart("/listings/1/photos").file(file).with(csrf())).andExpect(status().isForbidden());
    }
}
