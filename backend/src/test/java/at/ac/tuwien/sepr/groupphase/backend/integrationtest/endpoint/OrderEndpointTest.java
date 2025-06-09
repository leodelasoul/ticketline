package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


public class OrderEndpointTest extends BaseIntegrationTest {


    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MockMvc mockMvc;

    @Test
    @Transactional
    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    void userCancelsOwnOrderReturnsNoContent() throws Exception {
        long id = userRepository.findUserByEmail("AdminLastname1@test.com").getId();
        mockMvc.perform(delete("/api/v1/order/" + id + "/cancel"))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname1@test.com")
    void userCancelsSomeoneElseOrderReturnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/order/10/cancel"))
            .andExpect(status().isForbidden());
    }
}
