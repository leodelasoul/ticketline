package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Order(11)
public class TicketEndpointTest extends BaseIntegrationTest {


    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname0@test.com")
    @Test
    void userGetsOwnSingleTicketReturnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/ticket/4"))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/pdf"));
    }

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    @Test
    void userGetsSomeoneElseSingleTicketReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/ticket/200"))
            .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    @Test
    void userGetsNonExistingSingleTicketReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/ticket/-1"))
            .andExpect(status().isNotFound());
    }

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname0@test.com")
    @Test
    void userGetsOwnOrderTicketReturnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/ticket/order/1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/pdf"));
    }

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    @Test
    void userGetsSomeoneElseOrderTicketReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/ticket/order/1"))
            .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    @Test
    void userGetsNonExistingOrderTicketReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/ticket/order/-1"))
            .andExpect(status().isNotFound());
    }


}

