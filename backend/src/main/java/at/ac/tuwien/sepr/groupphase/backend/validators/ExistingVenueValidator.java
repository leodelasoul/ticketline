package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistingVenue;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given Event has existing Venue.
 */
public class ExistingVenueValidator implements ConstraintValidator<ExistingVenue, VenueDetailDto> {
    @Autowired
    private VenueRepository venueRepository;

    @Override
    public boolean isValid(VenueDetailDto venueDetailDto, ConstraintValidatorContext context) {
        if (venueDetailDto == null || venueRepository == null) {
            return true;
        }
        Venue venue = venueRepository.findVenueById(venueDetailDto.getId());

        return venue != null;
    }
}
