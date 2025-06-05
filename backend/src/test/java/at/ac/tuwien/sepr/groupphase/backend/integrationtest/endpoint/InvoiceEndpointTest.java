package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


public class InvoiceEndpointTest extends BaseIntegrationTest {


    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    @Test
    void userGeneratesInvoiceForOwnOrderReturnOK() throws Exception {
        long id = userRepository.findUserByEmail("AdminLastname1@test.com").getId();
        mockMvc.perform(get("/api/v1/invoice/" + id))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/pdf"));
    }

    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    @Test
    void userGeneratesInvoiceForSomeoneElseOrderReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/invoice/10" ))
            .andExpect(status().isForbidden());
    }
    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    @Test
    void userGeneratesCancellationInvoiceForOwnNotCancelledOrderReturnsNotFound() throws Exception {
        long id = userRepository.findUserByEmail("AdminLastname1@test.com").getId();
        mockMvc.perform(get("/api/v1/invoice/" + id + "/cancelled" ))
            .andExpect(status().isNotFound());
    }



    @WithMockUser(roles = {"USER"}, username = "UserLastname170@test.com")
    @Test
    void userGeneratesCancellationInvoiceForOwnOrderReturnOK() throws Exception {
        long id = userRepository.findUserByEmail("UserLastname170@test.com").getId();
        mockMvc.perform(get("/api/v1/invoice/" + id + "/cancelled"))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/pdf"));
    }

    @WithMockUser(roles = {"USER"}, username = "UserLastname170@test.com")
    @Test
    void userGeneratesCancellationInvoiceForSomeoneElseOrderReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/invoice/300/cancelled" ))
            .andExpect(status().isForbidden());
    }

}
