package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistPerformanceIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of PerformanceId. Checks if given id is present in Performance Table in Database.
 */
@Constraint(validatedBy = ExistPerformanceIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistPerformanceId {
    String message() default "Assigned Performance needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
