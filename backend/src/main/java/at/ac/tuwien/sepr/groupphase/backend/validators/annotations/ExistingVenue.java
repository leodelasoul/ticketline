package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistingVenueValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Event. Checks if Venue exists in database.
 */
@Documented
@Constraint(validatedBy = ExistingVenueValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistingVenue {
    String message() default "Venue does not exist in persistent database";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
