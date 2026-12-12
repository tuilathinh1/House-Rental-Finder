package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.AuthController;
import com.university.houserental.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, RegistrationWebTest.TestUsers.class})
class RegistrationWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean AccountService accounts;
    @TestConfiguration
    static class TestUsers {
        @Bean @Primary UserDetailsService users() { return mock(UserDetailsService.class); }
    }

    @Test
    void invalidFormKeepsPublicFieldsButDoesNotReturnPassword() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("name", "Lan")
                        .param("email", "bad-email").param("password", "secretPassword123")
                        .param("confirmPassword", "secretPassword123").param("role", "TENANT"))
                .andExpect(status().isOk()).andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("form", "email"))
                .andExpect(content().string(containsString("Email không đúng định dạng")))
                .andExpect(content().string(containsString("role=\"alert\"")))
                .andExpect(content().string(containsString("value=\"Lan\"")))
                .andExpect(content().string(not(containsString("secretPassword123"))));
        verify(accounts, never()).register(any());
    }

    @Test
    void duplicateEmailReturnsHelpfulErrorWithoutReturningPassword() throws Exception {
        doThrow(new IllegalArgumentException("Email đã được đăng ký")).when(accounts).register(any());
        mvc.perform(post("/register").with(csrf()).param("name", "Lan")
                        .param("email", "lan@example.com").param("password", "secretPassword123")
                        .param("confirmPassword", "secretPassword123").param("role", "TENANT"))
                .andExpect(status().isOk()).andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("form", "email"))
                .andExpect(content().string(containsString("Email đã được đăng ký")))
                .andExpect(content().string(not(containsString("secretPassword123"))));
    }
    @Test
    void mismatchedPasswordsAreRejectedWithoutEchoingEitherPassword() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("name", "Lan").param("email", "lan@example.com")
                        .param("password", "secretPassword123").param("confirmPassword", "wrongPassword123").param("role", "TENANT"))
                .andExpect(status().isOk()).andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("form", "confirmPassword"))
                .andExpect(content().string(containsString("Mật khẩu xác nhận không khớp")))
                .andExpect(content().string(not(containsString("secretPassword123"))))
                .andExpect(content().string(not(containsString("wrongPassword123"))));
        verify(accounts, never()).register(any());
    }

    @Test
    void matchingPasswordsAllowRegistration() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("name", "Lan").param("email", "lan@example.com")
                        .param("password", "secretPassword123").param("confirmPassword", "secretPassword123").param("role", "TENANT"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?registered"));
        verify(accounts).register(any());
    }
}
