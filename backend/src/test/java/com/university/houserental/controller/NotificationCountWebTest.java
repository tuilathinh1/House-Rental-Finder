package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.NotificationController;
import com.university.houserental.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationCountWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean NotificationService notifications;
    @MockitoBean UserDetailsService users;

    @Test
    void unauthenticatedRequestCannotGetCount() throws Exception {
        mvc.perform(get("/notifications/unread-count"))
                .andExpect(status().is3xxRedirection());
        verifyNoInteractions(notifications);
    }

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void returnsOnlyCurrentUsersCountAndDisablesCaching() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        when(notifications.unread("tenant@example.com")).thenReturn(4L);
        mvc.perform(get("/notifications/unread-count").param("email", "other@example.com"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.count").value(4))
                .andExpect(header().string("Cache-Control", containsString("no-store")));
        verify(notifications).unread("tenant@example.com");
        verify(notifications, never()).unread("other@example.com");
    }
}
