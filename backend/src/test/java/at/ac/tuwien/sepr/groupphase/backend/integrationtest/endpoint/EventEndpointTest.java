package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@Order(4)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test"})
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EventEndpointTest {

    static byte[] image1 = new byte[] {0x12, 0x34, 0x56};
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    void setUp(@Autowired UserRepository userRepository,
               @Autowired VenueRepository venueRepository,
               @Autowired StageRepository stageRepository,
               @Autowired SectorRepository sectorRepository,
               @Autowired SeatRepository seatRepository,
               @Autowired ArtistRepository artistRepository,
               @Autowired EventRepository eventRepository,
               @Autowired PerformanceRepository performanceRepository,
               @Autowired PriceRepository priceRepository,
               @Autowired ReservationRepository reservationRepository) {

        // User
        User user1 = User.builder()
            .email("test@example.com")
            .password("secret")
            .admin(false)
            .firstName("Test")
            .lastName("User")
            .dateOfBirth(LocalDate.of(1990, 1, 1))
            .blocked(false)
            .build();
        userRepository.save(user1);


        // Venues
        Venue venue1 = Venue.builder()
            .name("Test Venue")
            .city("Vienna")
            .country("Austria")
            .street("Test Street")
            .zipCode("1010")
            .build();

        Venue venue2 = Venue.builder()
            .name("Test MainHall")
            .city("Graz")
            .country("Austria")
            .street("Test2 Street")
            .zipCode("8010")
            .build();


        venueRepository.save(venue1);
        venueRepository.save(venue2);


        // Stages
        Stage stage1 = Stage.builder()
            .name("Main Stage")
            .venue(venue1)
            .build();


        Stage stage2 = Stage.builder()
            .name("Stage2")
            .venue(venue2)
            .build();


        stageRepository.save(stage1);
        stageRepository.save(stage2);


        // Sectors
        Sector sector1 = Sector.builder()
            .name("Front")
            .build();

        Sector sector2 = Sector.builder().
            name("Standing Area").
            build();


        sectorRepository.save(sector1);
        sectorRepository.save(sector2);

        // Seats
        Seat seat1 = Seat.builder()
            .type(SeatType.SEATING)
            .rowNumber(1)
            .columnNumber(1)
            .stage(stage1)
            .sector(sector1)
            .build();

        Seat seat2 = Seat.builder()
            .type(SeatType.STANDING)
            .rowNumber(1)
            .columnNumber(2)
            .stage(stage1)
            .sector(sector1)
            .build();
        Seat seat3 = Seat.builder()
            .type(SeatType.STANDING)
            .rowNumber(1)
            .columnNumber(1)
            .stage(stage2)
            .sector(sector2)
            .build();


        seatRepository.save(seat1);
        seatRepository.save(seat2);
        seatRepository.save(seat3);

        // Artists
        Artist artist1 = Artist.builder()
            .name("Example Artist")
            .build();

        Artist artist2 = Artist.builder()
            .name("Test Singer")
            .build();


        artistRepository.save(artist1);
        artistRepository.save(artist2);

        // Events
        Event event1 = Event.builder()
            .name("Test Concert")
            .description("A concert for testing")
            .type(EventType.CONCERT)
            .image(image1)
            .mimeType("image/png")
            .venue(venue1)
            .build();

        Event eventNoImage = Event.builder()
            .name("Test Movie")
            .description("A movie for testing")
            .type(EventType.MOVIE)
            .image(null)
            .mimeType("image/jpeg")
            .venue(venue2)
            .build();


        eventRepository.save(event1);
        eventRepository.save(eventNoImage);

        // Performances
        Performance performance1 = Performance.builder()
            .startTime(LocalDateTime.now().plusDays(2))
            .duration(80)
            .genre("rock")
            .image(image1)
            .mimeType("image/jpeg")
            .stage(stage1)
            .event(event1)
            .artist(artist1)
            .build();

        Performance performanceNoImage = Performance.builder()
            .startTime(LocalDateTime.now().plusMonths(1))
            .duration(50)
            .genre("jazz")
            .image(image1)
            .mimeType("image/jpeg")
            .stage(stage1)
            .event(eventNoImage)
            .artist(artist1)
            .build();


        performanceRepository.save(performance1);
        performanceRepository.save(performanceNoImage);

        // Prices
        Price price1 = Price.builder()
            .price(50.00f)
            .sector(sector1)
            .performance(performance1)
            .build();

        Price price2 = Price.builder()
            .price(100.50f)
            .sector(sector1)
            .performance(performance1)
            .build();


        priceRepository.save(price1);
        priceRepository.save(price2);

        // Reservations
        Reservation reservation1 = Reservation.builder()
            .status(ReservationStatus.BOUGHT)
            .number(77L)
            .performance(performance1)
            .seat(seat1)
            .user(user1)
            .date(LocalDateTime.of(2024, 6, 1, 15, 15, 15))
            .build();

        Reservation reservation2 = Reservation.builder()
            .status(ReservationStatus.BOUGHT)
            .number(7657L)
            .performance(performance1)
            .seat(seat2)
            .user(user1)
            .date(LocalDateTime.of(2024, 6, 1, 15, 15, 15))
            .build();
        Reservation reservation3 = Reservation.builder()
            .status(ReservationStatus.BOUGHT)
            .number(757L)
            .performance(performanceNoImage)
            .seat(seat3)
            .user(user1)
            .date(LocalDateTime.of(2024, 6, 1, 15, 15, 15))
            .build();

        reservationRepository.save(reservation1);
        reservationRepository.save(reservation2);
        reservationRepository.save(reservation3);
    }


    @Test
    @WithMockUser(roles = {"USER"})
    public void getEventImage_validId_returnsImage() throws Exception {
        Event event = eventRepository.findAll().stream()
            .filter(e -> e.getImage() != null)
            .findFirst()
            .orElseThrow(() -> new RuntimeException("No event with image in DB"));

        mockMvc.perform(get("/api/v1/event/{id}/image", event.getId()))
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
        mockMvc.perform(get("/api/v1/event/{id}/image", 2L))
            .andExpect(status().isNotFound());
    }


    @WithMockUser(roles = {"USER"})
    public void searchWithoutParameters_asUser_returnsPage() throws Exception {
        mockMvc.perform(get("/api/v1/event/search"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").exists())
            .andExpect(jsonPath("$.content", hasSize(10)));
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
        mockMvc.perform(get("/api/v1/event/search")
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

    @Test
    @WithMockUser(roles = {"USER"})
    void getTopEvents_withValidEventTypeAndMonth_shouldReturnList() throws Exception {
        mockMvc.perform(get("/api/v1/event/top-events")
                .param("eventType", "CONCERT")
                .param("month", "May"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void getTopEvents_withOnlyMonth_shouldReturnList() throws Exception {
        mockMvc.perform(get("/api/v1/event/top-events")
                .param("month", "June"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void getTopEvents_withoutMonth_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/top-events"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void getTopEvents_withInvalidEventType_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/top-events")
                .param("eventType", "INVALID_TYPE")
                .param("month", "May"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void getTopEvents_withInvalidMonth_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/event/top-events")
                .param("eventType", "MOVIE")
                .param("month", "NotAMonth"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getTopEvents_withoutAuth_shouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/event/top-events")
                .param("month", "May"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void filterEvents_withValidParams_returnsPagedResults() throws Exception {
        mockMvc.perform(get("/api/v1/event/filter")
                .param("searchTerm", "rock")
                .param("priceLower", "20")
                .param("priceUpper", "200")
                .param("page", "0")
                .param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").exists())
            .andExpect(jsonPath("$.pageable.pageSize").value(5));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void priceRange_endpointReturnsBounds() throws Exception {
        mockMvc.perform(get("/api/v1/event/price-range"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.min").isNumber())
            .andExpect(jsonPath("$.max").isNumber());
    }
}
