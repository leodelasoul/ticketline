package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ReservationEndpointTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;


    @Test
    @Transactional
    @WithMockUser(roles = {"ADMIN"}, username = "AdminLastname1@test.com")
    void getUsersReservationGroups_withValidUser_returnsPageOfReservationGroups() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").isNotEmpty())
            .andExpect(jsonPath("$.content.length()").value(10))
            .andExpect(jsonPath("$.content[0].eventName").isNotEmpty())
            .andExpect(jsonPath("$.content[0].seats").isArray())
            .andExpect(jsonPath("$.content[0].seats").isNotEmpty())
            .andExpect(jsonPath("$.totalPages").isNumber())
            .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    @Transactional
    @WithMockUser(roles = {"USER"}, username = "testuser@test.com")
    void getUsersReservationGroups_withValidUserAndNoReservations_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    @Transactional
    void getUsersReservationGroups_withoutAuthorization_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void getUsersReservationGroups_withInvalidBearerToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups")
                .header("Authorization", "Bearer invalid_or_expired_token")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }




}
