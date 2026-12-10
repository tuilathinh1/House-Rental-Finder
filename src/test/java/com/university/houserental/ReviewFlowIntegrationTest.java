package com.university.houserental;

import com.university.houserental.dto.ListingForm;
import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.entity.ViewingRequest;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import com.university.houserental.repository.ReviewRepository;
import com.university.houserental.service.AccountService;
import com.university.houserental.service.ListingService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:reviewweb;DB_CLOSE_DELAY=-1")
class ReviewFlowIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired AccountService accounts;
    @Autowired AccountRepository accountRepository;
    @Autowired ListingService listings;
    @Autowired ViewingRequestRepository viewings;
    @Autowired ReviewRepository reviews;

    @Test
    void reviewCreateDisplayEditAndDeleteUseRealDataAndPermissions() throws Exception {
        register("review-owner@example.com", "LANDLORD");
        register("review-tenant@example.com", "TENANT");
        register("review-other@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Căn hộ mẫu"); form.setDistrict("Thủ Đức"); form.setAddress("Đường A");
        form.setMonthlyRent(new BigDecimal("4000000")); form.setBedrooms(1); form.setArea(25);
        form.setDescription("Căn hộ sáng");
        var listing = createApproved(form, "review-owner@example.com");
        var tenant = accountRepository.findByEmailIgnoreCase("review-tenant@example.com").orElseThrow();
        ViewingRequest viewing = new ViewingRequest(listing, tenant, LocalDateTime.now().minusDays(1), "");
        viewing.respond("CONFIRMED");
        viewings.saveAndFlush(viewing);
        var tenantUser = accounts.loadUserByUsername("review-tenant@example.com");
        var otherUser = accounts.loadUserByUsername("review-other@example.com");
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        String url = "/listings/" + listing.getId() + "/reviews";
        mvc.perform(post(url).with(user(tenantUser)).with(csrf()).param("rating", "4")
                        .param("comment", "<script>alert(1)</script>").param("cleanliness", "5").param("accuracy", "3"))
                .andExpect(status().is3xxRedirection());
        var review = reviews.findByListingIdOrderByCreatedAtDesc(listing.getId()).get(0);
        assertEquals(5, review.getCleanliness());
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Sạch sẽ: 5/5")))
                .andExpect(content().string(containsString("Thông tin đúng thực tế: 3/5")))
                .andExpect(content().string(not(containsString("<script>alert(1)</script>"))));
        mvc.perform(post(url + "/" + review.getId() + "/edit").with(user(otherUser)).with(csrf())
                        .param("rating", "1").param("comment", "Sai quyền"))
                .andExpect(status().isForbidden());
        mvc.perform(post(url + "/" + review.getId() + "/edit").with(user(otherUser)).with(csrf())
                        .param("rating", "6").param("comment", "Sai quyền"))
                .andExpect(status().isForbidden());
        mvc.perform(post(url + "/" + review.getId() + "/edit").with(user(tenantUser)).with(csrf())
                        .param("rating", "6").param("comment", "Muốn giữ nhận xét")
                        .param("cleanliness", "2").param("accuracy", "4"))
                .andExpect(status().isBadRequest()).andExpect(view().name("reviews/edit"))
                .andExpect(content().string(containsString("Số sao phải từ 1 đến 5")))
                .andExpect(model().attribute("reviewForm", org.hamcrest.Matchers.hasProperty("comment", org.hamcrest.Matchers.is("Muốn giữ nhận xét"))));
        assertEquals(4, reviews.findByListingIdOrderByCreatedAtDesc(listing.getId()).get(0).getRating());
        mvc.perform(post(url + "/" + review.getId() + "/edit").with(user(tenantUser)).with(csrf())
                        .param("rating", "5").param("comment", "Đã xem").param("cleanliness", "2").param("accuracy", "4"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().string(containsString("Sạch sẽ: 2/5")));
        mvc.perform(post(url + "/" + review.getId() + "/delete").with(user(tenantUser)).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(reviews.findByListingIdOrderByCreatedAtDesc(listing.getId()).isEmpty());
    }

    private void register(String email, String role) {
        RegistrationForm form = new RegistrationForm();
        form.setName("Người dùng mẫu"); form.setEmail(email); form.setPassword("password123"); form.setRole(role);
        accounts.register(form);
    }
    @Autowired com.university.houserental.repository.ListingRepository fixtureListings;
    private com.university.houserental.entity.Listing createApproved(com.university.houserental.dto.ListingForm form, String owner) {
        var listing = listings.create(form, owner);
        listing.approve();
        return fixtureListings.save(listing);
    }
}
