package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.scheduler.Scheduler;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Class for data generation for Performance.
 */
@Component
public class PerformanceDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_ORDERS_TO_GENERATE = 240;
    private static final String TEST_PERFORMANCE_GENRE = "Genre";
    private static final LocalDateTime TEST_PERFORMANCE_DATE = LocalDateTime.now().plusMinutes(35);
    private final PerformanceRepository performanceRepository;
    private final StageRepository stageRepository;
    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;
    private final Scheduler schedulerService;


    @Autowired
    public PerformanceDataGenerator(PerformanceRepository performanceRepository, StageRepository stageRepository, EventRepository eventRepository, ArtistRepository artistRepository, Scheduler scheduler) {
        this.performanceRepository = performanceRepository;
        this.stageRepository = stageRepository;
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
        this.schedulerService = scheduler;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (performanceRepository.count() > 0) {
            LOGGER.info("Performance already generated");
        } else {
            int performance = generatePerformance();
            LOGGER.info("Successfully generated {} performance", performance);
        }
    }

    private int generatePerformance() {
        int count = 0;
        try {
            LOGGER.info("generating {} performance entries", NUMBER_OF_ORDERS_TO_GENERATE);
            for (int i = 0; i < eventRepository.count(); i++) {
                for (int j = 0; j < 4; j++) {
                    Performance performance = Performance.builder()
                        .duration(15 * j)
                        .genre(TEST_PERFORMANCE_GENRE + " " + i)
                        .startTime(TEST_PERFORMANCE_DATE.plusMonths(i % 12).plusDays(j / 2).plusMinutes(j * 30L))
                        .event(eventRepository.getReferenceById((long) i + 1))
                        .artist(artistRepository.getReferenceById((i + j) % (artistRepository.count() - 1) + 1))
                        .stage(stageRepository.getReferenceById(i % (stageRepository.count()) + 1))
                        .build();

                    LOGGER.debug("saving performance {}", performance);
                    performanceRepository.save(performance);
                    count++;
                    //Adds schedule for each performance
                    schedulerService.schedulePickUpReservationDeleteTask(performance.getStartTime().minusMinutes(30), performance);
                }
            }
        } catch (Exception e) {
            LOGGER.error("error generating performance", e);
        }
        return count;
    }
}

