package at.ac.tuwien.sepr.groupphase.backend.validators;


import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistVenueId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given VenueId exists in Venue Table in Database.
 */
public class ExistVenueIdValidator implements ConstraintValidator<ExistVenueId, Long> {

    @Autowired
    private VenueRepository venueRepository;

    @Override
    public boolean isValid(Long venueId, ConstraintValidatorContext constraintValidatorContext) {
        if (venueId == null || venueRepository == null) {
            return true;
        }
        return venueRepository.existsById(venueId);
    }
}

