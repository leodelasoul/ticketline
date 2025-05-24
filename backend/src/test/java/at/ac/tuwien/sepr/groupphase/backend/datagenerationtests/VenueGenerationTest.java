package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;


import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest

class VenueGenerationTest {

    @Autowired
    private VenueRepository venueRepository;


    @Test
    void getAllGeneratedVenues() {
        List<Venue> venues = venueRepository.findAll();
        assertThat(venues).hasSize(25);
    }

    @Test
    void getFirstGeneratedVenue() {
        Venue venue = venueRepository.findVenueById(1L);
        assertThat(venue.getName()).isEqualTo("Venue 0");
        assertThat(venue.getStreet()).isEqualTo("Street 0");
        assertThat(venue.getCity()).isEqualTo("City 0");
        assertThat(venue.getCountry()).isEqualTo("Country 0");
        assertThat(venue.getZipCode()).isEqualTo("1010");
    }

    @Test
    void getSixthGeneratedVenue() {
        Venue venue = venueRepository.findVenueById(6L);
        assertThat(venue.getName()).isEqualTo("Venue 5");
        assertThat(venue.getStreet()).isEqualTo("Street 5");
        assertThat(venue.getCity()).isEqualTo("City 2");
        assertThat(venue.getCountry()).isEqualTo("Country 1");
        assertThat(venue.getZipCode()).isEqualTo("1012");
    }


}

