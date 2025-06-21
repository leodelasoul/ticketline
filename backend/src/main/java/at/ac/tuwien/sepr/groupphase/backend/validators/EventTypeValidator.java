package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidEventType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;

public class EventTypeValidator implements ConstraintValidator<ValidEventType, EventType> {
    @Override
    public boolean isValid(EventType value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return Arrays.asList(EventType.MOVIE, EventType.CONCERT, EventType.THEATER, EventType.KEYNOTE)
            .contains(value);
    }
}