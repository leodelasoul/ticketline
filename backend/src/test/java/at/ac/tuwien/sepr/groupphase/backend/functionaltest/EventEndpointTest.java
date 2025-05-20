package at.ac.tuwien.sepr.groupphase.backend.functionaltest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.EventEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
public class EventEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = {"USER"})
    public void getEventImage_validId_returnsImage() throws Exception {
        mockMvc.perform(get("/api/v1/event/{id}/image", 10L))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    public void getEventImage_eventNotFound_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/event/{id}/image", -999999L))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    public void getEventImage_eventWithoutImage_returnsNotFound() throws Exception {

        mockMvc.perform(get("/api/v1/event/{id}/image", 1L))
            .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = {"USER"})
    public void getUpcomingEventsPage_asUser_returnsPage() throws Exception {
        mockMvc.perform(get("/api/v1/event?page=0&size=5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").exists());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    public void searchEvents_validParams_returnsFilteredPage() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("searchTerm", "event")
                .param("priceHigherThan", "10")
                .param("priceLowerThan", "1000")
                .param("page", "0")
                .param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").exists());
    }

    @Test
    public void searchEvents_withoutAuthorization_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/event/search"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    public void searchEvents_invalidPriceRange_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("priceHigherThan", "-5"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    public void searchEvents_invalidPageSize_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("size", "200"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    public void getUpcomingEvents_invalidPageSize_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event")
                .param("size", "200"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    public void searchEvents_validParamsBut_returnsFilteredPage() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("searchTerm", "event")
                .param("priceHigherThan", "10")
                .param("priceLowerThan", "1000")
                .param("page", "0")
                .param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void search_withInvalidEnum_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("type", "UNKNOWN_TYPE"))
            .andExpect(status().isBadRequest());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void search_withWrongDateFormat_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("dateBefore", "31-12-2025"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void search_withTooLongSearchTerm_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("searchTerm", "a".repeat(51)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void search_withNegativePrice_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/search")
                .param("priceHigherThan", "-5"))
            .andExpect(status().isBadRequest());
    }


}
