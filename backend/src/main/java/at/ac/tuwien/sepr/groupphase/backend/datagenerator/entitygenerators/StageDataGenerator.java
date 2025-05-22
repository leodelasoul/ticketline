package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;


import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for Stage.
 */
@Component
public class StageDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final StageRepository stageRepository;
    private final VenueRepository venueRepository;

    private static final int NUMBER_OF_STAGES_TO_GENERATE = 60;
    private static final String TEST_STAGE_NAME = "Stage";


    @Autowired
    public StageDataGenerator(StageRepository stageRepository, VenueRepository venueRepository) {
        this.stageRepository = stageRepository;
        this.venueRepository = venueRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (stageRepository.count() > 0) {
            LOGGER.info("Stages already generated");
        } else {
            List<Stage> stages = generateStages();
            LOGGER.info("Successfully generated {} stages", stages.size());
        }
    }


    private List<Stage> generateStages() {
        List<Stage> stages = new ArrayList<>();
        try {
            LOGGER.info("generating {} stage entries", NUMBER_OF_STAGES_TO_GENERATE);
            for (int i = 1; i <= NUMBER_OF_STAGES_TO_GENERATE; i++) {
                Stage stage = Stage.StageBuilder.aStage()
                    .withName(TEST_STAGE_NAME + " " + i)
                    .withVenue(venueRepository.getReferenceById(i % (venueRepository.count() - 2) + 1))
                    .build();
                LOGGER.debug("saving stage {}", stage);
                stageRepository.save(stage);
                stages.add(stage);
            }
        } catch (Exception e) {
            LOGGER.error("error generating stage", e);
        }
        return stages;
    }
}

