package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.ViewingController;
import com.university.houserental.service.ViewingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ViewingController.class)
@Import(SecurityConfig.class)
class ViewingSearchWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean ViewingService viewings;
    @MockitoBean UserDetailsService users;

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void tenantSeesOwnSearchFormWithDates() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        when(viewings.search(eq("tenant@example.com"), eq(false), any())).thenReturn(Page.empty());
        mvc.perform(get("/viewings/mine").param("title", "Căn hộ").param("from", "2026-12-01"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Có 0 lịch phù hợp")))
                .andExpect(content().string(containsString("2026-12-01")));
        verify(viewings).search(eq("tenant@example.com"), eq(false), any());
        mvc.perform(get("/viewings/received")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void paginationLinkPreservesSearchCriteria() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        when(viewings.search(eq("tenant@example.com"), eq(false), any()))
                .thenReturn(new PageImpl<>(java.util.List.of(), PageRequest.of(0, 10), 21));
        mvc.perform(get("/viewings/mine").param("status", "PENDING").param("from", "2026-12-01")
                        .param("order", "status").param("secondary", "oldest"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("page=1")))
                .andExpect(content().string(containsString("status=PENDING")))
                .andExpect(content().string(containsString("secondary=oldest")));
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void editFormPreservesInputWhenTimeIsRejected() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        doThrow(new IllegalArgumentException("Thời gian không hợp lệ"))
                .when(viewings).revise(eq(1L), eq("tenant@example.com"), any(), eq("Tin nhắn"));
        mvc.perform(post("/viewings/1/edit").with(csrf()).param("requestedAt", "2027-01-01T10:00")
                        .param("message", "Tin nhắn"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Thời gian không hợp lệ")))
                .andExpect(content().string(containsString("Tin nhắn")));
    }

    @Test
    @WithMockUser(username = "owner@example.com", roles = "LANDLORD")
    void ownerSeesCalendarConflictRuleAcrossDifferentListings() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(
                User.withUsername("owner@example.com").password("hash").roles("LANDLORD").build());
        when(viewings.search(eq("owner@example.com"), eq(true), any())).thenReturn(Page.empty());
        mvc.perform(get("/viewings/received")).andExpect(status().isOk())
                .andExpect(content().string(containsString("kể cả cho các tin khác nhau, cần cách nhau ít nhất một giờ")));
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void invalidNewViewingTimeKeepsMessageAndReturnsHelpfulError() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        mvc.perform(post("/viewings").with(csrf()).param("listingId", "42")
                        .param("requestedAt", "not-a-date").param("message", "Xin gọi trước"))
                .andExpect(status().isBadRequest()).andExpect(view().name("viewings/form"))
                .andExpect(content().string(containsString("Vui lòng chọn ngày và giờ hợp lệ")))
                .andExpect(content().string(containsString("Xin gọi trước")))
                .andExpect(content().string(containsString("value=\"42\"")));
        verify(viewings, never()).request(anyLong(), anyString(), any(), anyString());
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void invalidEditTimeChecksOwnershipBeforeShowingForm() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        mvc.perform(post("/viewings/1/edit").with(csrf()).param("requestedAt", "bad-date")
                        .param("message", "Tin nhắn cần giữ"))
                .andExpect(status().isBadRequest()).andExpect(view().name("viewings/edit"))
                .andExpect(content().string(containsString("Tin nhắn cần giữ")))
                .andExpect(content().string(containsString("Vui lòng chọn ngày và giờ hợp lệ")));
        verify(viewings).editDetails(1L, "tenant@example.com");
        verify(viewings, never()).revise(anyLong(), anyString(), any(), anyString());
        doThrow(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN))
                .when(viewings).editDetails(2L, "tenant@example.com");
        mvc.perform(post("/viewings/2/edit").with(csrf()).param("requestedAt", "bad-date")
                        .param("message", "Tin nhắn"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void displaysSubmissionTimeForNewRequests() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        var tenant = new com.university.houserental.entity.Account("Lan", "tenant@example.com", "hash", "TENANT");
        var owner = new com.university.houserental.entity.Account("An", "owner@example.com", "hash", "LANDLORD");
        var listing = new com.university.houserental.entity.Listing(owner, "Nhà sáng", "Quận 1", "Đường A",
                new java.math.BigDecimal("5000000"), 1, 30, "Nhà sáng");
        var request = new com.university.houserental.entity.ViewingRequest(listing, tenant,
                java.time.LocalDateTime.now().plusDays(5), "");
        request.respond("DECLINED");
        when(viewings.search(eq("tenant@example.com"), eq(false), any())).thenReturn(new PageImpl<>(java.util.List.of(request), PageRequest.of(0, 10), 1));
        mvc.perform(get("/viewings/mine")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Yêu cầu được gửi lúc:")));
    }
}
