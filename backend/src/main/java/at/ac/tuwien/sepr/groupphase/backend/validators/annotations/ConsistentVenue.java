package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ConsistenVenueValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Performance. Checks if Stage and Event in given Performance have the same Venue.
 */
@Documented
@Constraint(validatedBy = ConsistenVenueValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ConsistentVenue {
    String message() default "Stage and Event have to have the same venue";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

