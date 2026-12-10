package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.AdminController;
import com.university.houserental.dto.DashboardStats;
import com.university.houserental.service.AccountService;
import com.university.houserental.service.AuditService;
import com.university.houserental.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@Import({SecurityConfig.class, AdminDashboardTest.TestUsers.class})
class AdminDashboardTest {
    @Autowired MockMvc mvc;
    @MockitoBean AccountService accounts;
    @MockitoBean AuditService audit;
    @MockitoBean DashboardService dashboard;
    @Autowired UserDetailsService users;

    @TestConfiguration
    static class TestUsers {
        @Bean @Primary
        UserDetailsService users() {
            return mock(UserDetailsService.class);
        }
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void administratorCanRenderEmptyDashboard() throws Exception {
        when(users.loadUserByUsername("admin@example.com")).thenReturn(
                User.withUsername("admin@example.com").password("hash").roles("ADMIN").build());
        when(dashboard.stats()).thenReturn(new DashboardStats(0, 0, 0, 0, 0, 0, 0, 0));
        mvc.perform(get("/admin")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<progress")));
    }

    @Test
    void anonymousUserCannotAccessDashboard() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void adminCanCreateAccountButInvalidDataDoesNotReachService() throws Exception {
        when(users.loadUserByUsername("admin@example.com")).thenReturn(
                User.withUsername("admin@example.com").password("hash").roles("ADMIN").build());
        mvc.perform(get("/admin/accounts/new")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Tạo tài khoản")));
        mvc.perform(post("/admin/accounts/new").with(csrf()).param("name", "Lan")
                        .param("email", "lan@example.com").param("password", "password123").param("role", "ADMIN"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/accounts?created"));
        verify(accounts).createByAdmin(any(), eq("admin@example.com"));
        mvc.perform(post("/admin/accounts/new").with(csrf()).param("name", "Lan")
                        .param("email", "bad").param("password", "weak").param("role", "SUPERUSER"))
                .andExpect(status().isOk()).andExpect(view().name("admin/account-form"));
        verify(accounts, org.mockito.Mockito.times(1)).createByAdmin(any(), anyString());
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void tenantCannotCreateAccounts() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        mvc.perform(post("/admin/accounts/new").with(csrf()).param("name", "Lan")
                        .param("email", "lan@example.com").param("password", "password123").param("role", "ADMIN"))
                .andExpect(status().isForbidden());
        verify(accounts, never()).createByAdmin(any(), anyString());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void accountSearchRendersAndPreservesFilters() throws Exception {
        when(users.loadUserByUsername("admin@example.com")).thenReturn(
                User.withUsername("admin@example.com").password("hash").roles("ADMIN").build());
        when(accounts.searchAccounts(any(), any(), any(), any(), any(), any())).thenReturn(Page.empty());
        mvc.perform(get("/admin/accounts").param("name", "Lan").param("email", "example")
                        .param("phone", "090").param("role", "TENANT").param("enabled", "true")
                        .param("size", "20").param("order", "emailAsc"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Có 0 tài khoản phù hợp")))
                .andExpect(content().string(containsString("value=\"Lan\"")));
        verify(accounts).searchAccounts(eq("Lan"), eq("example"), eq("090"), eq("TENANT"), eq(true), any());
        mvc.perform(get("/admin/accounts").param("role", "SUPERUSER"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void accountSearchAppliesWhitelistedSecondarySortAndPreservesIt() throws Exception {
        when(users.loadUserByUsername("admin@example.com")).thenReturn(
                User.withUsername("admin@example.com").password("hash").roles("ADMIN").build());
        when(accounts.searchAccounts(any(), any(), any(), any(), any(), any())).thenReturn(
                new org.springframework.data.domain.PageImpl<>(java.util.List.of(), org.springframework.data.domain.PageRequest.of(0, 10), 21));
        mvc.perform(get("/admin/accounts").param("order", "nameAsc").param("secondary", "roleAsc"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("secondary=roleAsc")));
        var paging = org.mockito.ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(accounts).searchAccounts(any(), any(), any(), any(), any(), paging.capture());
        org.junit.jupiter.api.Assertions.assertTrue(paging.getValue().getSort().getOrderFor("role").isAscending());
        mvc.perform(get("/admin/accounts").param("secondary", "passwordHash"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void adminEditsProfileAndInvalidInputKeepsForm() throws Exception {
        when(users.loadUserByUsername("admin@example.com")).thenReturn(
                User.withUsername("admin@example.com").password("hash").roles("ADMIN").build());
        var account = mock(com.university.houserental.entity.Account.class);
        when(account.getId()).thenReturn(10L);
        when(account.getEmail()).thenReturn("person@example.com");
        when(account.getName()).thenReturn("Lan");
        when(account.getPhone()).thenReturn("0901234567");
        when(accounts.adminAccount(10L)).thenReturn(account);
        mvc.perform(get("/admin/accounts/10/edit")).andExpect(status().isOk())
                .andExpect(content().string(containsString("person@example.com")));
        mvc.perform(post("/admin/accounts/10/edit").with(csrf()).param("name", "Lan Nguyễn")
                        .param("phone", "0901234567"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/accounts?profileUpdated"));
        verify(accounts).updateProfileByAdmin(10L, "Lan Nguyễn", "0901234567", "admin@example.com");
        org.mockito.Mockito.doThrow(new IllegalArgumentException("Tên hoặc số điện thoại không hợp lệ"))
                .when(accounts).updateProfileByAdmin(10L, "Lan", "wrong", "admin@example.com");
        mvc.perform(post("/admin/accounts/10/edit").with(csrf()).param("name", "Lan").param("phone", "wrong"))
                .andExpect(status().isBadRequest()).andExpect(view().name("admin/account-edit"))
                .andExpect(content().string(containsString("value=\"wrong\"")));
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void tenantCannotEditAnotherAccountProfile() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        mvc.perform(post("/admin/accounts/10/edit").with(csrf()).param("name", "Lan"))
                .andExpect(status().isForbidden());
        verify(accounts, never()).updateProfileByAdmin(anyLong(), anyString(), anyString(), anyString());
    }
}
