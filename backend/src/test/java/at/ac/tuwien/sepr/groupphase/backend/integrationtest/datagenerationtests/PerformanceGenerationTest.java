package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
@Disabled
class PerformanceGenerationTest {

    @Autowired
    private PerformanceRepository performanceRepository;

    @Test
    void getAllGeneratedPerformances() {
        List<Performance> performances = performanceRepository.findAll();
        assertThat(performances).hasSize(100);
    }

    @Test
    void getFirstGeneratedPerformance() {
        Performance performance = performanceRepository.findPerformanceById(1L);
        assertThat(performance.getArtist().getName()).isEqualTo("Artist Test 0");
        assertThat(performance.getEvent().getName()).isEqualTo("Event 1");
        assertThat(performance.getStage().getName()).isEqualTo("Stage 1");
        assertThat(performance.getGenre()).isEqualTo("Genre 0");
        assertThat(performance.getDuration()).isEqualTo(1);
        assertThat(performance.getStartTime().toLocalDate()).isEqualTo(LocalDate.now().minusDays(2));
    }

    @Test
    void getSecondGeneratedPerformance() {
        Performance performance = performanceRepository.findPerformanceById(2L);
        assertThat(performance.getArtist().getName()).isEqualTo("Artist Test 1");
        assertThat(performance.getEvent().getName()).isEqualTo("Event 2");
        assertThat(performance.getStage().getName()).isEqualTo("Stage 2");
        assertThat(performance.getGenre()).isEqualTo("Genre 1");
        assertThat(performance.getDuration()).isEqualTo(2);
        assertThat(performance.getStartTime().toLocalDate()).isEqualTo(LocalDate.now().minusDays(1).plusMonths(1));
    }
}

