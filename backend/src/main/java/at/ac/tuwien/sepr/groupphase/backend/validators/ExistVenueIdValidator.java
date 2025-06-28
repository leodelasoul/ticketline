package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistVenueId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

public class ExistVenueIdValidator implements ConstraintValidator<ExistVenueId, Long> {
    
    private final VenueRepository venueRepository;
    
    @Autowired
    public ExistVenueIdValidator(VenueRepository venueRepository, 
                                 StageRepository stageRepository) {
        this.venueRepository = venueRepository;
    }
    
    @Override
    public boolean isValid(Long value, ConstraintValidatorContext context) {
        // Skip validation if ID == null (for creation)
        if (value == null) {
            return true;
        }
        
        // For updates, check if venue exists
        return venueRepository.existsById(value);
    }
}