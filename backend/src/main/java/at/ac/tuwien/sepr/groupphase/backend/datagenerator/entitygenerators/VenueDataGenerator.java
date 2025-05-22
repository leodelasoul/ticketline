package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;


import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for Venue.
 */
@Component
public class VenueDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final VenueRepository venueRepository;

    private static final int NUMBER_OF_VENUES_TO_GENERATE = 25;
    private static final String TEST_VENUE_NAME = "Venue";
    private static final String TEST_STREET_NAME = "Street";
    private static final String TEST_CITY_NAME = "City";
    private static final String TEST_ZIPCODE_NAME = "101";
    private static final String TEST_COUNTRY_NAME = "Country";


    @Autowired
    public VenueDataGenerator(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (venueRepository.count() > 0) {
            LOGGER.info("Venues already generated");
        } else {
            List<Venue> venues = generateVenues();
            LOGGER.info("Successfully generated {} venues", venues.size());
        }
    }

    private List<Venue> generateVenues() {
        List<Venue> venues = new ArrayList<>();
        try {
            LOGGER.info("generating {} venues entries", NUMBER_OF_VENUES_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_VENUES_TO_GENERATE; i++) {
                Venue venue = Venue.VenueBuilder.aVenue()
                    .withName(TEST_VENUE_NAME + " " + i)
                    .withStreet(TEST_STREET_NAME + " " + i)
                    .withCity(TEST_CITY_NAME + " " + i / 2)
                    .withZipCode(TEST_ZIPCODE_NAME + i / 2)
                    .withCountry(TEST_COUNTRY_NAME + " " + i / 5)
                    .build();
                LOGGER.debug("saving venue {}", venue);
                venueRepository.save(venue);
                venues.add(venue);
            }
        } catch (Exception e) {
            LOGGER.error("error generating venue", e);
        }
        return venues;
    }
}


