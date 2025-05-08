package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentVenue;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.LazyInitializationException;

public class ConsistenVenueValidator implements ConstraintValidator<ConsistentVenue, Performance> {

    @Override
    public boolean isValid(Performance performance, ConstraintValidatorContext context) {
        if (performance == null) {
            return false;
        }
        try {
            Venue eventVenue = performance.getEvent().getVenue();
            Venue stageVenue = performance.getStage().getVenue();
            return eventVenue.equals(stageVenue);
        } catch (LazyInitializationException e) {
            return true;
        }



    }
}
