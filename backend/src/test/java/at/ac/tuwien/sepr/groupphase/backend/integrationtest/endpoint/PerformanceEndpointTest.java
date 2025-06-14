package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@Order(8)
public class PerformanceEndpointTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = {"USER"})
    public void getPerformanceImage_validId_returnsImage() throws Exception {
        mockMvc.perform(get("/api/v1/performance/{id}/image", 1L))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_JPEG));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    public void getPerformanceImage_eventNotFound_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/performance/{id}/image", - 999999L))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    public void getPerformanceImage_eventWithoutImage_returnsNotFound() throws Exception {

        mockMvc.perform(get("/api/v1/performance/{id}/image", 5L))
            .andExpect(status().isNotFound());
    }
}
