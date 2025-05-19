package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.EnumSubset;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class EnumSubsetValidator implements ConstraintValidator<EnumSubset, EventType> {

    private Set<EventType> allowed;

    @Override
    public void initialize(EnumSubset constraintAnnotation) {
        allowed = Set.of(constraintAnnotation.anyOf());
    }

    @Override
    public boolean isValid(EventType value, ConstraintValidatorContext context) {
        return value == null || allowed.contains(value);
    }
}
