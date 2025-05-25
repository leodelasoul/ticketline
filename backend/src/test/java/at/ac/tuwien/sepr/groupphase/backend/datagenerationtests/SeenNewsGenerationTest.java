package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;


import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNewsId;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class SeenNewsGenerationTest {

    @Autowired
    private SeenNewsRepository seenNewsRepository;

    @Test
    void getAllGeneratedSeenNews() {
        List<SeenNews> seenNews = seenNewsRepository.findAll();
        assertThat(seenNews).hasSize(10);
    }

    @Test
    void getFirstGeneratedSeenNews() {
        SeenNews seenNews = seenNewsRepository.findSeenNewsById(new SeenNewsId(1L, 1L));
        assertThat(seenNews).isNotNull();
    }

    @Test
    void getNonExistingGeneratedSeenNews() {
        SeenNews seenNews = seenNewsRepository.findSeenNewsById(new SeenNewsId(100L, 1L));
        assertThat(seenNews).isNull();
    }
}

