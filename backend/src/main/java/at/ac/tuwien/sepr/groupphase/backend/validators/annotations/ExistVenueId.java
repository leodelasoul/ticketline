package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistVenueIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of VenueId. Checks if given id is present in Venue Table in Database.
 */
@Constraint(validatedBy = ExistVenueIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistVenueId {
    String message() default "Assigned Venue needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
