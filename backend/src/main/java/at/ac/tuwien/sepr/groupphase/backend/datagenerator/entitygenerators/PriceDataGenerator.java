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
    private static final int NUMBER_OF_PRICES_TO_GENERATE = 200;
    private final PriceRepository priceRepository;
    private final SectorRepository sectorRepository;
    private final PerformanceRepository performanceRepository;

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
            LOGGER.info("generating {} price entries", sectorRepository.count() * performanceRepository.count());
            for (int i = 1; i < performanceRepository.count(); i++) {
                for (int j = 1; j < sectorRepository.count(); j++) {
                    Price price = Price.builder()
                        .price((float) (100.00 + i * 10))
                        .sector(sectorRepository.findSectorById((long) j))
                        .performance(performanceRepository.findPerformanceById((long) i))
                        .build();
                    LOGGER.debug("saving price {}", price);
                    priceRepository.save(price);
                    prices.add(price);
                }

            }
        } catch (Exception e) {
            LOGGER.error("error generating price", e);
        }
        return prices;
    }
}

