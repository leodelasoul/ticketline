package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for Sector.
 */
@Component
public class SectorDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SectorRepository sectorRepository;

    private static final int NUMBER_OF_SECTORS_TO_GENERATE = 10;
    private static final String TEST_SECTOR_NAME = "Sector";


    @Autowired
    public SectorDataGenerator(SectorRepository sectorRepository) {
        this.sectorRepository = sectorRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (sectorRepository.count() > 0) {
            LOGGER.info("Sectors already generated");
        } else {
            List<Sector> sectors = generateSectors();
            LOGGER.info("Successfully generated {} sectors", sectors.size());
        }
    }

    private List<Sector> generateSectors() {
        List<Sector> sectors = new ArrayList<>();
        try {
            LOGGER.info("generating {} sector entries", NUMBER_OF_SECTORS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_SECTORS_TO_GENERATE; i++) {
                Sector sector = Sector.SectorBuilder.aSector()
                    .withName(TEST_SECTOR_NAME + " " + i)
                    .build();
                LOGGER.debug("saving sector {}", sector);
                sectorRepository.save(sector);
                sectors.add(sector);
            }
        } catch (Exception e) {
            LOGGER.error("error generating sector", e);
        }
        return sectors;
    }
}
