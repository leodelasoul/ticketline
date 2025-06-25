package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PresentationDataGenerator {

    private final IUserService userService;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final StageRepository stageRepository;
    private final SeatRepository seatRepository;
    private final SectorRepository sectorRepository;
    private final PriceRepository priceRepository;

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final UserRepository userRepository;

    @Autowired
    public PresentationDataGenerator(IUserService userService, ArtistRepository artistRepository, VenueRepository venueRepository, EventRepository eventRepository,
                                     PerformanceRepository performanceRepository, StageRepository stageRepository, SeatRepository seatRepository, SectorRepository sectorRepository, PriceRepository priceRepository,
                                     UserRepository userRepository) {
        this.userService = userService;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.stageRepository = stageRepository;
        this.seatRepository = seatRepository;
        this.sectorRepository = sectorRepository;
        this.priceRepository = priceRepository;
        this.userRepository = userRepository;
    }


    public void generateData() {
        LOGGER.info("Generating presentation data");
        if (userRepository.findUserByEmail("yachu.at@gmail.com") != null) {
            LOGGER.info("Presentation data is already generated");
        } else {
            // Creating example User
            userService.createUser(UserCreateDto.builder()
                .firstName("Jan")
                .lastName("Bialy")
                .email("yachu.at@gmail.com")
                .password("Password")
                .admin(false)
                .blocked(false)
                .dateOfBirth(LocalDate.of(2001, 4, 18))
                .build());

            //Creating 3 example Artist
            Artist artist1 = artistRepository.save(Artist.builder()
                .name("Linkin Park")
                .build());
            Artist artist2 = artistRepository.save(Artist.builder()
                .name("Madonna")
                .build());
            Artist artist3 = artistRepository.save(Artist.builder()
                .name("Twenty One Pilots")
                .build());

            //Creating example Venue
            Venue venue = venueRepository.save(Venue.builder()
                .name("Ernst Happel Stadion")
                .street("Meiereistraße 7")
                .zipCode("1020")
                .city("Wien")
                .country("Austria")
                .build());

            //Creating example Event
            Event event = eventRepository.save(Event.builder()
                .name("Musical Kaleidoscope")
                .description("An amazing festival with multiple amazing stars! Come and see it!")
                .type(EventType.CONCERT)
                .venue(venue)
                .build());
            //Creating example Stage
            Stage stage = stageRepository.save(Stage.builder()
                .name("Main Stage")
                .venue(venue)
                .build());

            //Creating 3 Individual Performances
            Performance performance1 = performanceRepository.save(Performance.builder()
                .event(event)
                .artist(artist1)
                .duration(120)
                .genre("Nu-Metal")
                .stage(stage)
                .startTime(LocalDateTime.of(2025, 7, 1, 17, 0))
                .build());
            Performance performance2 = performanceRepository.save(Performance.builder()
                .event(event)
                .artist(artist2)
                .duration(120)
                .genre("Pop")
                .stage(stage)
                .startTime(LocalDateTime.of(2025, 7, 1, 19, 0))
                .build());
            Performance performance3 = performanceRepository.save(Performance.builder()
                .event(event)
                .artist(artist3)
                .duration(120)
                .genre("Alternative Rock")
                .stage(stage)
                .startTime(LocalDateTime.of(2025, 7, 1, 21, 0))
                .build());
            //Creating 2 Sectors
            Sector sector1 = sectorRepository.save(Sector.builder()
                .name("Standing Sector")
                .build());
            Sector sector2 = sectorRepository.save(Sector.builder()
                .name("Seating Sector")
                .build());
            //Creating 2 tiers of Prices per Performance
            priceRepository.save(Price.builder()
                .performance(performance1)
                .sector(sector1)
                .price(70f)
                .build());
            priceRepository.save(Price.builder()
                .performance(performance1)
                .sector(sector2)
                .price(130f)
                .build());
            priceRepository.save(Price.builder()
                .performance(performance2)
                .sector(sector1)
                .price(90f)
                .build());
            priceRepository.save(Price.builder()
                .performance(performance2)
                .sector(sector2)
                .price(180f)
                .build());
            priceRepository.save(Price.builder()
                .performance(performance3)
                .sector(sector1)
                .price(50f)
                .build());
            priceRepository.save(Price.builder()
                .performance(performance3)
                .sector(sector2)
                .price(110f)
                .build());

            //Creating Seating Plan
            for (int j = 0; j < 5; j++) {
                for (int i = 0; i < 10; i++) {
                    if (j < 2) {
                        seatRepository.save(Seat.builder()
                            .sector(sector1)
                            .type(SeatType.STANDING)
                            .stage(stage)
                            .columnNumber(i + 1)
                            .rowNumber(j + 1)
                            .build());
                    } else {
                        seatRepository.save(Seat.builder()
                            .sector(sector2)
                            .type(SeatType.SEATING)
                            .stage(stage)
                            .columnNumber(i + 1)
                            .rowNumber(j + 1)
                            .build());
                    }
                }
            }
            LOGGER.info("Generated Reservation data Successfully");
        }
    }

}
