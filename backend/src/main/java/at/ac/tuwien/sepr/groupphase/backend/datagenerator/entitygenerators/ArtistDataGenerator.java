package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.lang.invoke.MethodHandles;

/**
 * Class for data generation for Artist.
 */
@Component
public class ArtistDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_ARTISTS_TO_GENERATE = 50;
    private static final int NUMBER_OF_BANDS_TO_GENERATE = 10;
    private static final String TEST_BAND_NAME = "Band Name Test";
    private static final String TEST_ARTIST_NAME = "Artist Test";
    private final ArtistRepository artistRepository;

    @Autowired
    public ArtistDataGenerator(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (artistRepository.count() > 0) {
            LOGGER.info("Artists already generated");
        } else {
            int artists = generateArtists();
            int bands = generateBands();
            LOGGER.info("Successfully generated {} artists and {} bands", artists, bands);
        }
    }

    private int generateArtists() {
        int count = 0;
        try {
            LOGGER.info("generating {} artists entries", NUMBER_OF_ARTISTS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_ARTISTS_TO_GENERATE; i++) {
                Artist artist = Artist.builder()
                    .name(TEST_ARTIST_NAME + " " + i)
                    .build();
                LOGGER.debug("saving artist {}", artist);
                artistRepository.save(artist);
                count++;
            }
        } catch (Exception e) {
            LOGGER.error("error generating artists", e);
        }
        return count;
    }

    private int generateBands() {
        int count = 0;
        try {
            LOGGER.info("generating {} bands entries", NUMBER_OF_BANDS_TO_GENERATE);
            for (int i = 0; i < NUMBER_OF_BANDS_TO_GENERATE; i++) {
                Artist artist = Artist.builder()
                    .name(TEST_BAND_NAME + " " + i)
                    .build();
                LOGGER.debug("saving band {}", artist);
                artistRepository.save(artist);
                count++;
            }
        } catch (Exception e) {
            LOGGER.error("error generating bands", e);
        }
        return count;
    }

}
