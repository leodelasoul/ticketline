package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistEventIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of EventId. Checks if given id is present in Event Table in Database.
 */
@Constraint(validatedBy = ExistEventIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistEventId {
    String message() default "Assigned Event needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
