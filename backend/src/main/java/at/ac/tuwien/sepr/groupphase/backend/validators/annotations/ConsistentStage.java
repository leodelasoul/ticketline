package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ConsistentStageValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Reservation. Checks if Seat and Performance in given Reservation have the same Stage.
 */
@Documented
@Constraint(validatedBy = ConsistentStageValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ConsistentStage {
    String message() default "Seat and Performance have to have the same stage";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
