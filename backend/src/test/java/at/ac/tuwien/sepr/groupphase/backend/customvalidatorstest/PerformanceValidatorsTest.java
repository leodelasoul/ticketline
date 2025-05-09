package at.ac.tuwien.sepr.groupphase.backend.customvalidatorstest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class PerformanceValidatorsTest {

    @Autowired
    private Validator validator;

    @Autowired
    private PerformanceRepository performanceRepository;
    @Autowired
    private StageRepository stageRepository;

    @Test
    void validPerformanceHasNoViolations() {
        PerformanceMinimalDto performanceDTO = new PerformanceMinimalDto();
        performanceDTO.setStageId(1L);
        performanceDTO.setEventId(1L);

        Set<ConstraintViolation<PerformanceMinimalDto>> violations = validator.validate(performanceDTO);
        assertThat(violations).isEmpty();
    }

    @Test
    void invalidPerformanceHasViolations() {
        PerformanceMinimalDto performanceDTO = new PerformanceMinimalDto();
        performanceDTO.setStageId(1L);
        performanceDTO.setEventId(10L);

        Set<ConstraintViolation<PerformanceMinimalDto>> violations = validator.validate(performanceDTO);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Stage and Event have to have the same venue");
    }
}
