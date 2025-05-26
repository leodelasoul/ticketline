package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.UniquePerformanceSeatWhenActiveStatusValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Reservation. Checks if Seat and Performance combination is unique when status is bought or pickUp.
 */
@Documented
@Constraint(validatedBy = UniquePerformanceSeatWhenActiveStatusValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniquePerformanceSeatWhenActiveStatus {
    String message() default "There cant be more than one active reservation for one seat and certain performance";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
