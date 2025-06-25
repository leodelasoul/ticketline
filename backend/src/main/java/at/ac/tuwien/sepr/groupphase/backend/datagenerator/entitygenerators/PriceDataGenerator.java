package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import java.lang.invoke.MethodHandles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Class for data generation for Price.
 */
@Component
public class PriceDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PriceRepository priceRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatRepository seatRepository;

    @Autowired
    public PriceDataGenerator(PriceRepository priceRepository, PerformanceRepository performanceRepository, SeatRepository seatRepository) {
        this.priceRepository = priceRepository;
        this.performanceRepository = performanceRepository;
        this.seatRepository = seatRepository;
    }

    public void generateData() {
        if (priceRepository.count() > 0) {
            LOGGER.info("Prices already generated");
        } else {
            int prices = generatePrice();
            LOGGER.info("Successfully generated {} prices", prices);
        }
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    private int generatePrice() {
        int count = 0;
        try {
            LOGGER.info("generating {} price entries", 572);
            for (long j = 1; j < performanceRepository.count(); j++) {
                Performance performance = performanceRepository.findPerformanceById(j);
                for (Sector sector : seatRepository.findUsedSectors(performance.getStage().getId())) {
                    Price price = Price.builder()
                        .price((float) (10.00 + j * 3 + sector.getId() * 7))
                        .sector(sector)
                        .performance(performance)
                        .build();
                    LOGGER.debug("saving price {}", price);
                    priceRepository.save(price);
                    count++;
                }
            }
        } catch (Exception e) {
            LOGGER.error("error generating price", e);
        }
        return count;
    }
}

