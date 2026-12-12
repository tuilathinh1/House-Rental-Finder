package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.AuthController;
import com.university.houserental.service.AccountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(OutputCaptureExtension.class)
@WebMvcTest(value = AuthController.class, excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class)
@Import(SecurityConfig.class)
class LoginRateLimitWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean AccountService accounts;

    @Test
    void blocksEleventhLoginAndSendsRetryHeader() throws Exception {
        when(accounts.loadUserByUsername(anyString())).thenThrow(new UsernameNotFoundException("not found"));
        for (int i = 0; i < 10; i++) {
            mvc.perform(post("/login").with(csrf()).param("username", "missing@example.com")
                            .param("password", "wrong"))
                    .andExpect(status().is3xxRedirection());
        }
        mvc.perform(post("/login").with(csrf()).param("username", "missing@example.com")
                        .param("password", "wrong"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    void logsLoginOutcomeWithoutPasswordsOrRawUsernames(CapturedOutput output) throws Exception {
        String username = "audit-person@example.com";
        String password = "real-test-password";
        String encoded = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(password);
        when(accounts.loadUserByUsername(username)).thenReturn(
                org.springframework.security.core.userdetails.User.withUsername(username)
                        .password(encoded).roles("TENANT").build());
        mvc.perform(post("/login").with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.91"); return request; })
                        .param("username", username).param("password", password))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/login").with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.91"); return request; })
                        .param("username", username).param("password", "bad-test-password"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?error"));
        org.junit.jupiter.api.Assertions.assertTrue(output.getOut().contains("Login result=SUCCESS user_sha256="));
        org.junit.jupiter.api.Assertions.assertTrue(output.getOut().contains("Login result=FAILURE user_sha256="));
        org.junit.jupiter.api.Assertions.assertFalse(output.getOut().contains(password));
        org.junit.jupiter.api.Assertions.assertFalse(output.getOut().contains("bad-test-password"));
        org.junit.jupiter.api.Assertions.assertFalse(output.getOut().contains(username));
    }
}
