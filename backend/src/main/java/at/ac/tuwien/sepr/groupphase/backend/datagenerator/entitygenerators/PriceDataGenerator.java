package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for Price.
 */
@Component
public class PriceDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PriceRepository priceRepository;
    private final SectorRepository sectorRepository;
    private final PerformanceRepository performanceRepository;

    private static final int NUMBER_OF_PRICES_TO_GENERATE = 200;

    @Autowired
    public PriceDataGenerator(PriceRepository priceRepository, SectorRepository sectorRepository, PerformanceRepository performanceRepository) {
        this.priceRepository = priceRepository;
        this.sectorRepository = sectorRepository;
        this.performanceRepository = performanceRepository;
    }

    public void generateData() {
        if (priceRepository.count() > 0) {
            LOGGER.info("Prices already generated");
        } else {
            List<Price> prices = generatePrice();
            LOGGER.info("Successfully generated {} prices", prices.size());
        }
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    private List<Price> generatePrice() {
        List<Price> prices = new ArrayList<>();
        try {
            LOGGER.info("generating {} price entries", NUMBER_OF_PRICES_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_PRICES_TO_GENERATE; i++) {
                Price price = Price.PriceBuilder.aPrice()
                    .withPrice((float) (100.00 + i))
                    .withSector(sectorRepository.findSectorById((i % (sectorRepository.count() / 3)) + 1))
                    .withPerformance(performanceRepository.findPerformanceById(i % performanceRepository.count() + 1))
                    .build();
                LOGGER.debug("saving price {}", price);
                priceRepository.save(price);
                prices.add(price);
            }
        } catch (Exception e) {
            LOGGER.error("error generating price", e);
        }
        return prices;
    }
}

