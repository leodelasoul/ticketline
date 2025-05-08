package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class PerformanceDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceRepository performanceRepository;
    private final StageRepository stageRepository;
    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;


    private static final int NUMBER_OF_ORDERS_TO_GENERATE = 100;
    private static final String TEST_PERFORMANCE_GENRE = "Genre";
    private static final LocalDateTime TEST_PERFORMANCE_DATE = LocalDateTime.now().plusDays(7);


    @Autowired
    public PerformanceDataGenerator(PerformanceRepository performanceRepository, StageRepository stageRepository, EventRepository eventRepository, ArtistRepository artistRepository) {
        this.performanceRepository = performanceRepository;
        this.stageRepository = stageRepository;
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
    }

    public void generateData() {
        if (performanceRepository.count() > 0) {
            LOGGER.info("Performance already generated");
        } else {
            List<Performance> performance = generatePerformance();
            LOGGER.info("Successfully generated {} performance", performance.size());
        }
    }

    private List<Performance> generatePerformance() {
        List<Performance> performances = new ArrayList<>();
        try {
            LOGGER.info("generating {} performance entries", NUMBER_OF_ORDERS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_ORDERS_TO_GENERATE; i++) {
                Performance performance = Performance.PerformanceBuilder.aPerformance()
                    .withDuration(i + 1)
                    .withGenre(TEST_PERFORMANCE_GENRE + " " + i)
                    .withStartTime(TEST_PERFORMANCE_DATE.plusDays(i % 10).plusMinutes(i % 4))
                    .withEvent(eventRepository.getReferenceById(i % (eventRepository.count() - 3) + 1))
                    .withArtist(artistRepository.getReferenceById(i % (artistRepository.count() - 1) + 1))
                    .withStage(stageRepository.getReferenceById(i % (stageRepository.count() - 3) + 1))
                    .build();
                LOGGER.debug("saving performance {}", performance);
                performanceRepository.save(performance);
                performances.add(performance);
            }
        } catch (Exception e) {
            LOGGER.error("error generating performance", e);
        }
        return performances;
    }
}

