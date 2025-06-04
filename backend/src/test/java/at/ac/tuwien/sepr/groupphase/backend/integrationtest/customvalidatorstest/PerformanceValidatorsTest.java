package at.ac.tuwien.sepr.groupphase.backend.integrationtest.customvalidatorstest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Order(2)

public class PerformanceValidatorsTest extends BaseIntegrationTest {

    @Autowired
    private Validator validator;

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
