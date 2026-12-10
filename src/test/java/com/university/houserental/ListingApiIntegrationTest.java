package com.university.houserental;

import com.jayway.jsonpath.JsonPath;
import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class ListingApiIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired AccountService accounts;
    @Autowired com.university.houserental.repository.ListingRepository fixtureListings;
    @Autowired com.university.houserental.repository.AccountRepository fixtureAccounts;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder fixturePasswords;
    MockMvc mvc;
    private static final String BODY = """
            {"title":"Căn hộ gần trường","district":"Thủ Đức","address":"Đường A", "monthlyRent":4000000,
             "bedrooms":1,"area":25,"description":"Phòng sáng","amenityIds":[]}
            """;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        for (String email : new String[]{"first-owner@example.com", "other-owner@example.com"}) {
            RegistrationForm form = new RegistrationForm();
            form.setName("Chủ nhà"); form.setEmail(email); form.setPassword("password123"); form.setRole("LANDLORD");
            accounts.register(form);
        }
    }

    @Test
    void onlyAdminCanApprovePendingListing() throws Exception {
        fixtureAccounts.save(new com.university.houserental.entity.Account("Admin", "moderator@example.com", fixturePasswords.encode("password123"), "ADMIN"));
        var owner = accounts.loadUserByUsername("first-owner@example.com");
        var admin = accounts.loadUserByUsername("moderator@example.com");
        String response = mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(response, "$.id");
        mvc.perform(get("/api/v1/listings/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(get("/admin/listings").with(user(admin))).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Căn hộ gần trường")));
        mvc.perform(post("/admin/listings/{id}/approve", id).with(user(owner)).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/admin/listings/{id}/approve", id).with(user(admin)).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/v1/listings/{id}", id)).andExpect(status().isOk());
        mvc.perform(post("/admin/listings/{id}/approve", id).with(user(admin)).with(csrf())).andExpect(status().isConflict());
    }

    @Test
    void rejectedListingCanBeEditedAndResubmitted() throws Exception {
        fixtureAccounts.save(new com.university.houserental.entity.Account("Admin", "moderator@example.com", fixturePasswords.encode("password123"), "ADMIN"));
        var owner = accounts.loadUserByUsername("first-owner@example.com");
        var admin = accounts.loadUserByUsername("moderator@example.com");
        String response = mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(response, "$.id");
        mvc.perform(post("/admin/listings/{id}/reject", id).with(user(admin)).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/v1/listings/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(put("/api/v1/listings/{id}", id).with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertEquals("PENDING", fixtureListings.findById((long) id).orElseThrow().getStatus());
    }

    @Test
    void fullApiFlowEnforcesOwnershipAndHidesArchivedListing() throws Exception {
        var owner = accounts.loadUserByUsername("first-owner@example.com");
        var other = accounts.loadUserByUsername("other-owner@example.com");
        String response = mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(response, "$.id");
        mvc.perform(get("/api/v1/listings/{id}", id)).andExpect(status().isNotFound());
        approve(id);
        mvc.perform(get("/api/v1/listings/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Căn hộ gần trường"));
        mvc.perform(put("/api/v1/listings/{id}", id).with(user(other)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/listings/{id}", id).with(user(other)).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/listings/{id}", id).with(user(owner)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BODY.replace("gần trường", "có ban công")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/listings/{id}", id)).andExpect(jsonPath("$.title").value("Căn hộ có ban công"));
        mvc.perform(delete("/api/v1/listings/{id}", id).with(user(owner)).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/listings/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void searchUsesSecondaryAreaWhenPricesMatch() throws Exception {
        var owner = accounts.loadUserByUsername("first-owner@example.com");
        var first = mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(BODY.replace("\"area\":25", "\"area\":20")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        var second = mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(BODY.replace("\"area\":25", "\"area\":40")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        approve(JsonPath.read(first, "$.id"));
        approve(JsonPath.read(second, "$.id"));
        mvc.perform(get("/api/v1/listings").param("order", "priceAsc").param("secondary", "areaDesc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].area").value(40))
                .andExpect(jsonPath("$.content[1].area").value(20));
    }
    private void approve(int id) {
        var listing = fixtureListings.findById((long) id).orElseThrow();
        listing.approve();
        fixtureListings.save(listing);
    }
}
