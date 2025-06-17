package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatReservationRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithPerformanceAndStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.ReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ReservationEndpointTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationService reservationService;

    @Test
    @Transactional
    @WithMockUser(roles = {"ADMIN"}, username = "AdminLastname1@test.com")
    void getUsersReservationGroups_withValidUser_returnsPageOfReservationGroups() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").isNotEmpty()).andExpect(jsonPath("$.content.length()").value(10)).andExpect(jsonPath("$.content[0].eventName").isNotEmpty())
            .andExpect(jsonPath("$.content[0].seats").isArray()).andExpect(jsonPath("$.content[0].seats").isNotEmpty()).andExpect(jsonPath("$.totalPages").isNumber()).andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    @Transactional
    @WithMockUser(roles = {"USER"}, username = "testuser@test.com")
    void getUsersReservationGroups_withValidUserAndNoReservations_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    @Transactional
    void getUsersReservationGroups_withoutAuthorization_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void getUsersReservationGroups_withInvalidBearerToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/reservation/getUsersReservationGroups").header("Authorization", "Bearer invalid_or_expired_token").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    @WithMockUser(username = "UserLastname0@test.com", roles = "USER")
    void createReservationValid() throws Exception {
        SeatReservationRequestDto seatsRequest = new SeatReservationRequestDto();
        List<SeatWithPerformanceAndStatusDto> seats = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            SeatWithPerformanceAndStatusDto seat = new SeatWithPerformanceAndStatusDto();
            seat.setId((long) 56 + i);
            seat.setNumber(i + 1);
            seat.setRow(i + 1);
            seat.setPerformanceId(94L);
            seat.setUserId(31L);
            seat.setType(SeatType.SEATING);
            seats.add(seat);
        }
        seatsRequest.setSeats(seats);
        mockMvc.perform(post("/api/v1/reservation?isCheckout=false")
            .contentType(MediaType.APPLICATION_JSON).content(new ObjectMapper()
                .writeValueAsString(seatsRequest))).andExpect(status().isCreated());

    }

    @Test
    @Transactional
    @WithMockUser(username = "UserLastname0@test.com", roles = "USER")
    void createReservationInvalidTooManyReservations() throws Exception {
        SeatReservationRequestDto seatsRequest = new SeatReservationRequestDto();
        List<SeatWithPerformanceAndStatusDto> seats = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            SeatWithPerformanceAndStatusDto seat = new SeatWithPerformanceAndStatusDto();
            seat.setId((long) 56 + i);
            seat.setNumber(i + 1);
            seat.setRow(i + 1);
            seat.setPerformanceId(94L);
            seat.setUserId(31L);
            seat.setType(SeatType.SEATING);
            seats.add(seat);
        }
        seatsRequest.setSeats(seats);
        mockMvc.perform(post("/api/v1/reservation?isCheckout=false")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(seatsRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists()).andExpect(jsonPath("$.message").value(containsString("No more than 10 seats reserved")));

    }

    @Test
    @Transactional
    @WithMockUser(username = "UserLastname0@test.com", roles = "USER")
    void createReservationInvalidAlreadyReserved() throws Exception {
        //Arange
        SeatReservationRequestDto seatsRequest = new SeatReservationRequestDto();
        List<SeatWithPerformanceAndStatusDto> seats = new ArrayList<>();

        SeatWithPerformanceAndStatusDto seat = new SeatWithPerformanceAndStatusDto();
        seat.setId((long) 56);
        seat.setNumber(1);
        seat.setRow(1);
        seat.setPerformanceId(94L);
        seat.setUserId(31L);
        seat.setType(SeatType.SEATING);
        seats.add(seat);
        seatsRequest.setSeats(seats);

        this.reservationService.createReservation(seats, false);
        //Act+Assert
        mockMvc.perform(post("/api/v1/reservation?isCheckout=false")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(seatsRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.globalerrors[0]").value(containsString("There cant be more than one active reservation for one seat and certain performance")));

    }


}
