package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ConsistentSectorValidator;
import at.ac.tuwien.sepr.groupphase.backend.validators.StagesBelongToVenueValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Event creation. Checks if the Stages belong to the Venue in the Dto
 */
@Documented
@Constraint(validatedBy = StagesBelongToVenueValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface StagesBelongToVenue {
    String message() default "Stages have to belong to the selected venue";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
