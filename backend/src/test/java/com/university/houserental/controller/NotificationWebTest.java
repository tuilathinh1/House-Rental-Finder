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
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean NotificationService notifications;
    @MockitoBean UserDetailsService users;

    @Test
    @WithMockUser(username = "tenant@example.com", roles = "TENANT")
    void markUnreadUsesAuthenticatedUserAndRequiresCsrf() throws Exception {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(User.withUsername("tenant@example.com")
                .password("hash").roles("TENANT").build());
        mvc.perform(post("/notifications/7/unread")).andExpect(status().isForbidden());
        verifyNoInteractions(notifications);
        mvc.perform(post("/notifications/7/unread").with(csrf())).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notifications"));
        verify(notifications).markUnread(7L, "tenant@example.com");
    }
}
