package com.university.houserental;

import com.jayway.jsonpath.JsonPath;
import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.entity.Account;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @Transactional
class ReactApiIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired AccountService accounts;
    @Autowired AccountRepository repository;
    @Autowired PasswordEncoder passwords;
    MockMvc mvc;
    @BeforeEach void setup() {
        mvc=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        for (String role : new String[]{"TENANT","LANDLORD"}) {
            RegistrationForm f=new RegistrationForm(); f.setName(role); f.setEmail(role.toLowerCase()+"@example.com");
            f.setPassword("password123"); f.setRole(role); accounts.register(f);
        }
        repository.save(new Account("Admin","admin-react@example.com",passwords.encode("password123"),"ADMIN"));
    }
    @Test void registrationRequiresCsrfAndValidFields() throws Exception {
        String body="""
                {"name":"Test User","email":"new-react@example.com","password":"password123","confirmPassword":"password123","role":"TENANT"}
                """;
        mvc.perform(post("/api/v1/register").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        mvc.perform(post("/api/v1/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }
    @Test void browserLoginAndLogoutUseSessionAndRefreshCsrf() throws Exception {
        var initial=mvc.perform(get("/api/v1/csrf")).andExpect(status().isOk()).andReturn();
        var session=(org.springframework.mock.web.MockHttpSession) initial.getRequest().getSession(false);
        String token=JsonPath.read(initial.getResponse().getContentAsString(),"$.token");
        String header=JsonPath.read(initial.getResponse().getContentAsString(),"$.headerName");
        mvc.perform(post("/login").session(session).header(header,token).header("X-Requested-With","XMLHttpRequest")
                .param("username","landlord@example.com").param("password","password123"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/session").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("LANDLORD"));
        var refreshed=mvc.perform(get("/api/v1/csrf").session(session)).andExpect(status().isOk()).andReturn();
        String next=JsonPath.read(refreshed.getResponse().getContentAsString(),"$.token");
        mvc.perform(post("/logout").session(session).header(header,next).header("X-Requested-With","XMLHttpRequest"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/session").session(session)).andExpect(status().isUnauthorized());
    }
    @Test void ownerAndAdminWorkflowUsesPermissionsAndCsrf() throws Exception {
        var owner=accounts.loadUserByUsername("landlord@example.com");
        var tenant=accounts.loadUserByUsername("tenant@example.com");
        var admin=accounts.loadUserByUsername("admin-react@example.com");
        String body="""
                {"title":"Nha test","district":"Thu Duc","address":"Duong A","category":"ROOM","monthlyRent":4000000,"bedrooms":1,"area":25,"description":"Phong sang","amenityIds":[]}
                """;
        mvc.perform(get("/api/v1/session")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/session").with(user(owner))).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("LANDLORD")).andExpect(jsonPath("$.passwordHash").doesNotExist());
        String created=mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id=JsonPath.read(created,"$.id");
        mvc.perform(get("/api/v1/listings/{id}",id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/my-listings").with(user(tenant))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/my-listings").with(user(owner))).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].status").value("PENDING"));
        mvc.perform(post("/api/v1/admin/listings/{id}/approve",id).with(user(owner)).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/admin/listings/{id}/approve",id).with(user(admin))).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/admin/listings/{id}/approve",id).with(user(admin)).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/listing-cards").param("category","ROOM")).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(id));
        mvc.perform(post("/api/v1/favorites/{id}",id).with(user(tenant)).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/favorites").with(user(tenant))).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get("/api/v1/listings/{id}/reviews",id)).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        String viewing="{\"listingId\":"+id+",\"requestedAt\":\""+java.time.LocalDateTime.now().plusDays(2).withNano(0)+"\",\"message\":\"Xin xem nha\"}";
        mvc.perform(post("/api/v1/viewings").with(user(tenant)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(viewing)).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/viewings/mine").with(user(tenant))).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/viewings/received").with(user(owner))).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].status").value("PENDING"));
        mvc.perform(get("/api/v1/viewings/received").with(user(tenant))).andExpect(status().isForbidden());
    }

    @Test void structuredLocationIsSavedEditedAndFilteredExactly() throws Exception {
        var owner = accounts.loadUserByUsername("landlord@example.com");
        var admin = accounts.loadUserByUsername("admin-react@example.com");
        String body = """
                {"title":"Phòng gần trường","district":"Phường Thủ Đức",
                 "province":"Thành phố Hồ Chí Minh","ward":"Phường Thủ Đức","address":"12 Võ Văn Ngân",
                 "category":"ROOM","monthlyRent":4000000,"bedrooms":1,"area":25,
                 "description":"Phòng có cửa sổ","amenityIds":[]}
                """;
        String created = mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");
        mvc.perform(get("/api/v1/my-listings/{id}", id).with(user(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.province").value("Thành phố Hồ Chí Minh"))
                .andExpect(jsonPath("$.ward").value("Phường Thủ Đức"))
                .andExpect(jsonPath("$.address").value("12 Võ Văn Ngân"));
        mvc.perform(put("/api/v1/listings/{id}", id).with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isNoContent());
        String oldFullAddress = body.replace("12 Võ Văn Ngân", "12 Võ Văn Ngân, Phường Thủ Đức, Thành phố Hồ Chí Minh");
        mvc.perform(put("/api/v1/listings/{id}", id).with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(oldFullAddress)).andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/admin/listings/{id}/approve", id).with(user(admin)).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/listings/{id}", id))
                .andExpect(jsonPath("$.address").value("12 Võ Văn Ngân, Phường Thủ Đức, Thành phố Hồ Chí Minh"));
        mvc.perform(get("/api/v1/listing-cards").param("province", "Thành phố Hồ Chí Minh").param("ward", "Phường Thủ Đức"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/listing-cards").param("province", "Tỉnh Bình Dương").param("ward", "Phường Thủ Đức"))
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/v1/listing-cards").param("province", "Thành phố Hồ Chí Minh").param("ward", "Phường Thủ"))
                .andExpect(jsonPath("$.totalElements").value(0));
        String incomplete = body.replace("\"ward\":\"Phường Thủ Đức\"", "\"ward\":null");
        mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(incomplete)).andExpect(status().isBadRequest());
        String mismatched = body.replace("\"district\":\"Phường Thủ Đức\"", "\"district\":\"Phường Bình Thạnh\"");
        mvc.perform(post("/api/v1/listings").with(user(owner)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(mismatched)).andExpect(status().isBadRequest());
    }
}
