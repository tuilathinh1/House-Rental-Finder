package com.university.houserental.controller;

import com.university.houserental.config.SecurityConfig;
import com.university.houserental.controller.api.ListingApiController;
import com.university.houserental.controller.api.AmenityApiController;
import com.university.houserental.controller.api.CsrfApiController;
import com.university.houserental.dto.ListingDetails;
import com.university.houserental.entity.Amenity;
import com.university.houserental.entity.Listing;
import com.university.houserental.service.ListingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({ListingApiController.class, AmenityApiController.class, CsrfApiController.class})
@Import(SecurityConfig.class)
class ListingApiControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean ListingService listings;
    @MockitoBean UserDetailsService users;

    private static final String VALID_JSON = """
            {"title":"Phòng mẫu","district":"Quận 1","address":"Đường A", "monthlyRent":4000000,
             "bedrooms":1,"area":25,"description":"Phòng sáng","amenityIds":[]}
            """;

    private void sessionUser(String role) {
        when(users.loadUserByUsername("person@example.com")).thenReturn(
                User.withUsername("person@example.com").password("hash").roles(role).build());
    }

    @Test
    @WithMockUser(username = "person@example.com", roles = "LANDLORD")
    void landlordCanCreateUpdateAndArchiveOwnListing() throws Exception {
        sessionUser("LANDLORD");
        Listing created = mock(Listing.class);
        when(created.getId()).thenReturn(7L);
        when(listings.create(any(), eq("person@example.com"))).thenReturn(created);
        mvc.perform(post("/api/v1/listings").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/v1/listings/7"))
                .andExpect(jsonPath("$.id").value(7));
        mvc.perform(put("/api/v1/listings/7").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/listings/7").with(csrf())).andExpect(status().isNoContent());
        verify(listings).update(eq(7L), any(), eq("person@example.com"));
        verify(listings).archive(7L, "person@example.com");
    }

    @Test
    @WithMockUser(username = "person@example.com", roles = "LANDLORD")
    void writeRequiresCsrfAndValidInputAndHonorsOwnership() throws Exception {
        sessionUser("LANDLORD");
        mvc.perform(post("/api/v1/listings").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        mvc.perform(post("/api/v1/listings").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.title").exists());
        mvc.perform(post("/api/v1/listings").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN)).when(listings).archive(7L, "person@example.com");
        mvc.perform(delete("/api/v1/listings/7").with(csrf()))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        verify(listings, never()).create(any(), anyString());
    }

    @Test
    @WithMockUser(username = "person@example.com", roles = "TENANT")
    void tenantCannotUseListingWriteApi() throws Exception {
        sessionUser("TENANT");
        mvc.perform(post("/api/v1/listings").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        verify(listings, never()).create(any(), anyString());
    }

    @Test
    void anonymousWriteWithValidCsrfReturnsUnauthorized() throws Exception {
        mvc.perform(post("/api/v1/listings").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        verify(listings, never()).create(any(), anyString());
    }

    @Test
    @WithMockUser(username = "person@example.com", roles = "LANDLORD")
    void csrfTokenIsNotCached() throws Exception {
        sessionUser("LANDLORD");
        mvc.perform(get("/api/v1/csrf")).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andExpect(jsonPath("$.headerName").isNotEmpty()).andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "person@example.com", roles = "LANDLORD")
    void csrfTokenEndpointWorksWithSameSessionForApiWrites() throws Exception {
        sessionUser("LANDLORD");
        Listing created = mock(Listing.class);
        when(created.getId()).thenReturn(8L);
        when(listings.create(any(), eq("person@example.com"))).thenReturn(created);
        var tokenResponse = mvc.perform(get("/api/v1/csrf")).andExpect(status().isOk()).andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) tokenResponse.getRequest().getSession(false);
        String body = tokenResponse.getResponse().getContentAsString();
        String header = com.jayway.jsonpath.JsonPath.read(body, "$.headerName");
        String token = com.jayway.jsonpath.JsonPath.read(body, "$.token");
        mvc.perform(post("/api/v1/listings").session(session).header(header, token)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(8));
    }

    @Test
    void anonymousClientCanReadPublicDetails() throws Exception {
        when(listings.publicDetails(7L)).thenReturn(new ListingDetails(7L, "Phòng mẫu", "Quận 1", "Đường A",
                new BigDecimal("4000000"), 1, 25, "Mô tả", List.of("Wi-Fi")));
        mvc.perform(get("/api/v1/listings/7"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.amenities[0]").value("Wi-Fi"))
                .andExpect(jsonPath("$.owner").doesNotExist());
    }

    @Test
    void missingOrArchivedDetailsReturnStructuredNotFound() throws Exception {
        when(listings.publicDetails(7L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Tin không tồn tại hoặc đã ẩn"));
        mvc.perform(get("/api/v1/listings/7"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void anonymousClientCanFindAmenityIdsForFiltering() throws Exception {
        Amenity wifi = new Amenity("Wi-Fi");
        ReflectionTestUtils.setField(wifi, "id", 3L);
        when(listings.availableAmenities()).thenReturn(List.of(wifi));
        mvc.perform(get("/api/v1/amenities"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].name").value("Wi-Fi"));
    }

    @Test
    void publicSearchReturnsPaginationContract() throws Exception {
        when(listings.search(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Page.empty());
        mvc.perform(get("/api/v1/listings").param("district", "Thu Duc").param("maxRent", "5000000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.pageNumber").value(0));
    }

    @Test
    void forwardsAllFiltersAndStablePriceSort() throws Exception {
        when(listings.search(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Page.empty());
        mvc.perform(get("/api/v1/listings").param("keyword", "phong").param("district", "Thu Duc")
                        .param("minRent", "2000000").param("maxRent", "5000000")
                        .param("minBedrooms", "1").param("minArea", "20").param("amenityId", "2")
                        .param("page", "1").param("size", "20").param("order", "priceAsc").param("secondary", "areaDesc"))
                .andExpect(status().isOk());
        ArgumentCaptor<Pageable> paging = ArgumentCaptor.forClass(Pageable.class);
        verify(listings).search(eq("phong"), eq("Thu Duc"), eq(new BigDecimal("2000000")),
                eq(new BigDecimal("5000000")), eq(1), eq(20), eq(2L), paging.capture());
        assertEquals(1, paging.getValue().getPageNumber());
        assertEquals(20, paging.getValue().getPageSize());
        assertTrue(paging.getValue().getSort().getOrderFor("monthlyRent").isAscending());
        assertTrue(paging.getValue().getSort().getOrderFor("area").isDescending());
        assertTrue(paging.getValue().getSort().getOrderFor("id").isAscending());
    }

    @Test
    void invalidSortIsRejected() throws Exception {
        mvc.perform(get("/api/v1/listings").param("order", "unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void invalidSecondarySortIsRejected() throws Exception {
        mvc.perform(get("/api/v1/listings").param("secondary", "passwordHash"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(listings);
    }

    @Test
    void invalidPageSizeIsRejected() throws Exception {
        mvc.perform(get("/api/v1/listings").param("size", "200"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void oversizedPageIsRejectedBeforeSearching() throws Exception {
        mvc.perform(get("/api/v1/listings").param("page", "2147483647").param("size", "100"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        org.mockito.Mockito.verifyNoInteractions(listings);
    }

    @Test
    void invalidNumberProducesStructuredFieldError() throws Exception {
        mvc.perform(get("/api/v1/listings").param("maxRent", "not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.maxRent").exists());
    }
}
