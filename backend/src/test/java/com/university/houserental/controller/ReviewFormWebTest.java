package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.web.ReviewController;
import com.university.houserental.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "tenant@example.com", roles = "TENANT")
class ReviewFormWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean ReviewService reviews;
    @MockitoBean UserDetailsService users;

    @BeforeEach
    void configure() {
        when(users.loadUserByUsername("tenant@example.com")).thenReturn(
                User.withUsername("tenant@example.com").password("hash").roles("TENANT").build());
        when(reviews.search(eq(1L), any())).thenReturn(Page.empty());
    }

    @Test
    void invalidCommentAndRatingRenderAccessibleErrorsWithoutCallingCreate() throws Exception {
        mvc.perform(post("/listings/1/reviews").with(csrf()).param("rating", "8").param("comment", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Số sao phải từ 1 đến 5")))
                .andExpect(content().string(containsString("Nhập nội dung nhận xét")))
                .andExpect(content().string(containsString("role=\"alert\"")));
        verify(reviews, never()).create(anyLong(), anyString(), anyInt(), anyString(), any(), any());
    }

    @Test
    void missingRatingIsRejected() throws Exception {
        mvc.perform(post("/listings/1/reviews").with(csrf()).param("comment", "Phong sang"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Chọn số sao")));
        verify(reviews, never()).create(anyLong(), anyString(), anyInt(), anyString(), any(), any());
    }

    @Test
    void ineligibleReviewKeepsInputAndExplainsTheRule() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Cần có lịch xem đã xác nhận và đã đến giờ"))
                .when(reviews).create(1L, "tenant@example.com", 4, "Phòng sáng", null, null);
        mvc.perform(post("/listings/1/reviews").with(csrf()).param("rating", "4").param("comment", "Phòng sáng"))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Cần có lịch xem đã xác nhận và đã đến giờ")))
                .andExpect(model().attribute("reviewForm", hasProperty("comment", is("Phòng sáng"))))
                .andExpect(content().string(containsString("value=\"4\" selected=\"selected\"")));
    }

    @Test
    void validReviewRedirectsAfterCreation() throws Exception {
        mvc.perform(post("/listings/1/reviews").with(csrf()).param("rating", "5").param("comment", "Phòng sáng"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/listings/1/reviews"));
        verify(reviews).create(1L, "tenant@example.com", 5, "Phòng sáng", null, null);
    }

    @Test
    void optionalDimensionsAreValidatedAndForwarded() throws Exception {
        mvc.perform(post("/listings/1/reviews").with(csrf()).param("rating", "5").param("comment", "Phòng sáng")
                        .param("cleanliness", "6").param("accuracy", "3"))
                .andExpect(status().isBadRequest()).andExpect(content().string(containsString("Điểm sạch sẽ phải từ 1 đến 5")));
        verify(reviews, never()).create(anyLong(), anyString(), anyInt(), anyString(), any(), any());
        mvc.perform(post("/listings/1/reviews").with(csrf()).param("rating", "5").param("comment", "Phòng sáng")
                        .param("cleanliness", "4").param("accuracy", "3"))
                .andExpect(status().is3xxRedirection());
        verify(reviews).create(1L, "tenant@example.com", 5, "Phòng sáng", 4, 3);
    }

    @Test
    void invalidEditChecksOwnershipAndPreservesInput() throws Exception {
        mvc.perform(post("/listings/1/reviews/2/edit").with(csrf()).param("rating", "6")
                        .param("comment", "Giữ lại nhận xét").param("cleanliness", "4"))
                .andExpect(status().isBadRequest()).andExpect(view().name("reviews/edit"))
                .andExpect(content().string(containsString("Số sao phải từ 1 đến 5")))
                .andExpect(model().attribute("reviewForm", hasProperty("comment", is("Giữ lại nhận xét"))))
                .andExpect(content().string(containsString("x&eacute;t</textarea>")))
                .andExpect(content().string(containsString("role=\"alert\"")));
        verify(reviews).requireAuthor(1L, 2L, "tenant@example.com");
        verify(reviews, never()).update(anyLong(), anyLong(), anyString(), anyInt(), anyString(), any(), any());
    }
}
