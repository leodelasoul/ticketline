package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
@Disabled
class StageGenerationTest {

    @Autowired
    private StageRepository stageRepository;

    @Test
    void getAllGeneratedStages() {
        List<Stage> orders = stageRepository.findAll();
        assertThat(orders).hasSize(60);
    }

    @Test
    void getFirstGeneratedStages() {
        Stage stage = stageRepository.findStageById(1L);
        assertThat(stage.getName()).isEqualTo("Stage 1");
        assertThat(stage.getVenue().getId()).isEqualTo(2L);
        assertThat(stage.getVenue().getName()).isEqualTo("Venue 1");
    }

    @Test
    void getSecondGeneratedStages() {
        Stage stage = stageRepository.findStageById(2L);
        assertThat(stage.getName()).isEqualTo("Stage 2");
        assertThat(stage.getVenue().getId()).isEqualTo(3L);
        assertThat(stage.getVenue().getName()).isEqualTo("Venue 2");
    }
}
