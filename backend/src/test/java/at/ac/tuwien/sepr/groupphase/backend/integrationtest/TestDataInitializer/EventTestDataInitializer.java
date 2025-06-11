package at.ac.tuwien.sepr.groupphase.backend.integrationtest.TestDataInitializer;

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
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Disabled
@TestConfiguration
public class EventTestDataInitializer {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private VenueRepository venueRepository;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private SectorRepository sectorRepository;
    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private ArtistRepository artistRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private PerformanceRepository performanceRepository;
    @Autowired
    private PriceRepository priceRepository;
    @Autowired
    private ReservationRepository reservationRepository;

    public void createTestData() {

        byte[] image1 = new byte[] {0x12, 0x34, 0x56};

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
        /*
        Venue venue2 = Venue.builder()
            .name("Test MainHall")
            .city("Graz")
            .country("Austria")
            .street("Test2 Street")
            .zipCode("8010")
            .build();

         */
        venueRepository.save(venue1);
        //venueRepository.save(venue2);


        // Stages
        Stage stage1 = Stage.builder()
            .name("Main Stage")
            .venue(venue1)
            .build();
        /*
        Stage stage2 = Stage.builder()
            .name("Stage2")
            .venue(venue2)
            .build();
        stageRepository.save(stage1);
        stageRepository.save(stage2);

         */

        // Sectors
        Sector sector1 = Sector.builder()
            .name("Front")
            .build();
        /*
        Sector sector2 = Sector.builder().
            name("Standing Area").
            build();

         */
        sectorRepository.save(sector1);
        //sectorRepository.save(sector2);

        // Seats
        Seat seat1 = Seat.builder()
            .type(SeatType.SEATING)
            .rowNumber(1)
            .columnNumber(1)
            .stage(stage1)
            .sector(sector1)
            .build();
        /*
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

         */
        seatRepository.save(seat1);
        //seatRepository.save(seat2);
        //seatRepository.save(seat3);

        // Artists
        Artist artist1 = Artist.builder()
            .name("Example Artist")
            .build();
        /*
        Artist artist2 = Artist.builder()
            .name("Test Singer")
            .build();

         */
        artistRepository.save(artist1);
        //artistRepository.save(artist2);

        // Events
        Event event1 = Event.builder()
            .name("Test Concert")
            .description("A concert for testing")
            .type(EventType.CONCERT)
            .image(image1)
            .mimeType("image/jpeg")
            .venue(venue1)
            .build();
        /*
        Event eventNoImage = Event.builder()
            .name("Test Movie")
            .description("A movie for testing")
            .type(EventType.MOVIE)
            .image(null)
            .mimeType("image/jpeg")
            .venue(venue2)
            .build();

         */
        eventRepository.save(event1);
        //eventRepository.save(eventNoImage);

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
        /*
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

         */
        performanceRepository.save(performance1);
        //performanceRepository.save(performanceNoImage);

        // Prices
        Price price1 = Price.builder()
            .price(50.00f)
            .sector(sector1)
            .performance(performance1)
            .build();
        /*
        Price price2 = Price.builder()
            .price(100.50f)
            .sector(sector1)
            .performance(performance1)
            .build();

         */
        priceRepository.save(price1);
        //priceRepository.save(price2);

        // Reservations
        Reservation reservation1 = Reservation.builder()
            .status(ReservationStatus.BOUGHT)
            .number(7657L)
            .performance(performance1)
            .seat(seat1)
            .user(user1)
            .build();
        /*
        Reservation reservation2 = Reservation.builder()
            .status(ReservationStatus.BOUGHT)
            .number(7657L)
            .performance(performance1)
            .seat(seat2)
            .user(user1)
            .build();
        Reservation reservation3 = Reservation.builder()
            .status(ReservationStatus.BOUGHT)
            .number(7657L)
            .performance(performanceNoImage)
            .seat(seat3)
            .user(user1)
            .build();

         */

        reservationRepository.save(reservation1);
        //reservationRepository.save(reservation2);
        //reservationRepository.save(reservation3);
    }

    @Bean
    public EventTestDataInitializer initializer() {
        return new EventTestDataInitializer();
    }
}
