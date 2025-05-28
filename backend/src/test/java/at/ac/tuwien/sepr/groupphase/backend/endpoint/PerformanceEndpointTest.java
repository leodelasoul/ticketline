package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
public class PerformanceEndpointTest {


    @Autowired
    private MockMvc mockMvc;


    @Test
    @WithMockUser(roles = {"USER"})
    public void getPerformanceImage_validId_returnsImage() throws Exception {
        mockMvc.perform(get("/api/v1/performance/{id}/image", 11L))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG));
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
