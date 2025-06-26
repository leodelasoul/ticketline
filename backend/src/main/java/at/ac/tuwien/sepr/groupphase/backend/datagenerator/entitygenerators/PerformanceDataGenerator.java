package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.CleanupSchedulerService;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Class for data generation for Performance.
 */
@Component
public class PerformanceDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_ORDERS_TO_GENERATE = 200;
    private static final String TEST_PERFORMANCE_GENRE = "Genre";
    private static final LocalDateTime TEST_PERFORMANCE_DATE = LocalDateTime.now().plusMinutes(35);
    private static final String mimeType = "image/png"; //be careful, type is hardcoded change when
    private final PerformanceRepository performanceRepository;
    private final StageRepository stageRepository;
    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;
    private final CleanupSchedulerService cleanupSchedulerService;
    private byte[] image;


    @Autowired
    public PerformanceDataGenerator(PerformanceRepository performanceRepository, StageRepository stageRepository, EventRepository eventRepository, ArtistRepository artistRepository, CleanupSchedulerService cleanupSchedulerService) {
        this.performanceRepository = performanceRepository;
        this.stageRepository = stageRepository;
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
        this.cleanupSchedulerService = cleanupSchedulerService;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (performanceRepository.count() > 0) {
            LOGGER.info("Performance already generated");
            generateSchedulers();
        } else {
            LOGGER.info("Loading example image");
            try {
                image = new ClassPathResource("test-data/example.png").getContentAsByteArray();
            } catch (IOException e) {
                LOGGER.error("Could not read test-data/example.png", e);
            }
            int performance = generatePerformance();
            LOGGER.info("Successfully generated {} performance", performance);
        }
    }

    private int generatePerformance() {
        int count = 0;
        try {
            LOGGER.info("generating {} performance entries", NUMBER_OF_ORDERS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_ORDERS_TO_GENERATE; i++) {
                Performance.PerformanceBuilder performanceBuilder = Performance.builder()
                    .duration(i + 1)
                    .genre(TEST_PERFORMANCE_GENRE + " " + i)
                    .startTime(TEST_PERFORMANCE_DATE.plusMonths(i % 12).plusDays(i % 10).plusMinutes(i % 4))
                    .event(eventRepository.getReferenceById(i % (eventRepository.count() - 3) + 1))
                    .artist(artistRepository.getReferenceById(i % (artistRepository.count() - 1) + 1))
                    .stage(stageRepository.getReferenceById(i % (stageRepository.count() - 3) + 1));
                if (i % 10 == 0) {
                    performanceBuilder.image(image).mimeType(mimeType);
                }
                Performance performance = performanceBuilder.build();

                LOGGER.debug("saving performance {}", performance);
                performanceRepository.save(performance);
                count++;
                //Adds schedule for each performance - //TODO: use in performance creation
                cleanupSchedulerService.schedulePickUpReservationDeleteTask(performance.getStartTime().minusMinutes(30), performance);
            }
        } catch (Exception e) {
            LOGGER.error("error generating performance", e);
        }
        return count;
    }

    private void generateSchedulers() {
        List<Performance> performances = performanceRepository.findAll();
        for (Performance performance : performances) {
            cleanupSchedulerService.schedulePickUpReservationDeleteTask(performance.getStartTime().minusMinutes(30), performance);
        }
    }
}

