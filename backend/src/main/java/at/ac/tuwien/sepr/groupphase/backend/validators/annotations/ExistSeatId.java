package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistSeatIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of SeatId. Checks if given id is present in Seat Table in Database.
 */
@Constraint(validatedBy = ExistSeatIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistSeatId {
    String message() default "Assigned Seat needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
