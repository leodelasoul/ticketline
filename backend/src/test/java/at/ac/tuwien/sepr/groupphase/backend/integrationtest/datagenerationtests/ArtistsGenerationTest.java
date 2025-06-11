package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;


import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
@Disabled
class ArtistsGenerationTest {

    @Autowired
    private ArtistRepository artistRepository;

    @Test
    void getAllGeneratedArtists() {
        List<Artist> artists = artistRepository.findAll();
        assertThat(artists).hasSize(60);
    }

    @Test
    void getFirstGeneratedArtist() {
        Artist artist = artistRepository.findArtistById(1L);
        assertThat(artist.getName()).isEqualTo("Artist Test 0");
    }

    @Test
    void getFirstGeneratedBand() {
        Artist artist = artistRepository.findArtistById(51L);
        assertThat(artist.getName()).isEqualTo("Band Name Test 0");
    }
}

