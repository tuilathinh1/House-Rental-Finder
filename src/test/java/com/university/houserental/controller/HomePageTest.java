package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.HomeController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.User;
import com.university.houserental.security.AccountPrincipal;
import com.university.houserental.service.NotificationService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import org.springframework.security.test.context.support.WithMockUser;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.when;

@WebMvcTest(HomeController.class)
@Import(SecurityConfig.class)
class HomePageTest {
    @Autowired
    MockMvc mvc;
    @MockitoBean UserDetailsService users;
    @MockitoBean NotificationService notifications;

    @Test
    void guestCanOpenTheRentalHomePage() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("img-src 'self' blob:")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                .andExpect(view().name("home"))
                .andExpect(content().string(containsString("aria-controls=\"account-nav\"")))
                .andExpect(content().string(containsString("/js/mobile-nav.js")))
                .andExpect(content().string(containsString("Danh sách nhà cho thuê")));
    }

    @Test
    @WithMockUser(username = "owner@example.com", authorities = {"ROLE_LANDLORD", "FACTOR_PASSWORD"})
    void passwordFactorDoesNotInvalidateAnUnchangedRole() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(User.withUsername("owner@example.com")
                .password("hash").roles("LANDLORD").build());
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "owner@example.com", authorities = {"ROLE_LANDLORD"})
    void changedRoleInvalidatesExistingSession() throws Exception {
        when(users.loadUserByUsername("owner@example.com")).thenReturn(User.withUsername("owner@example.com")
                .password("hash").roles("TENANT").build());
        mvc.perform(get("/")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?changed"));
    }

    @Test
    void passwordChangeInvalidatesOtherSessions() throws Exception {
        AccountPrincipal oldUser = new AccountPrincipal("owner@example.com", "hash", "LANDLORD", true, 0);
        when(users.loadUserByUsername("owner@example.com"))
                .thenReturn(new AccountPrincipal("owner@example.com", "newhash", "LANDLORD", true, 1));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(oldUser, null,
                List.of(new SimpleGrantedAuthority("ROLE_LANDLORD"))));
        mvc.perform(get("/").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.securityContext(context)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?changed"));
    }

    @Test
    void restoredRoleAndEnabledStatusDoNotReactivateAnOldSession() throws Exception {
        AccountPrincipal oldUser = new AccountPrincipal("tenant@example.com", "hash", "TENANT", true, 0);
        when(users.loadUserByUsername("tenant@example.com"))
                .thenReturn(new AccountPrincipal("tenant@example.com", "hash", "TENANT", true, 2));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(oldUser, null,
                List.of(new SimpleGrantedAuthority("ROLE_TENANT"))));
        mvc.perform(get("/").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.securityContext(context)))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?changed"));
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void homeShowsCurrentUnreadNotificationCount() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(User.withUsername("tenant@example.com")
                .password("hash").roles("TENANT").build());
        when(notifications.unread("tenant@example.com")).thenReturn(3L);
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("3 thông báo chưa đọc")));
    }
}
