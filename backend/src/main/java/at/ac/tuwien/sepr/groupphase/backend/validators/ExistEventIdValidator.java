package at.ac.tuwien.sepr.groupphase.backend.validators;


import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistEventId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given EventId exists in Event Table in Database.
 */
public class ExistEventIdValidator implements ConstraintValidator<ExistEventId, Long> {

    @Autowired
    private EventRepository eventRepository;

    @Override
    public boolean isValid(Long eventId, ConstraintValidatorContext constraintValidatorContext) {
        if (eventId == null || eventRepository == null) {
            return true;
        }
        return eventRepository.existsById(eventId);
    }
}
