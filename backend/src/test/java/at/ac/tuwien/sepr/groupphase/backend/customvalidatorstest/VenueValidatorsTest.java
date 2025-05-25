package at.ac.tuwien.sepr.groupphase.backend.customvalidatorstest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class VenueValidatorsTest {
    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private Validator validator;

    @Test
    void existingVenueHasNoViolations() {
        Venue venue = venueRepository.findVenueById(1L);
        VenueDetailDto venueDetailDto = new VenueDetailDto();
        venueDetailDto.setId(venue.getId());

        Set<ConstraintViolation<VenueDetailDto>> violations = validator.validate(venueDetailDto);
        assertThat(violations).isEmpty();
    }

    @Test
    void nonExistingVenueHasViolations() {
        VenueDetailDto venueDetailDto = new VenueDetailDto();
        venueDetailDto.setId(-1L);

        Set<ConstraintViolation<VenueDetailDto>> violations = validator.validate(venueDetailDto);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Venue does not exist in persistent database");
    }

}
