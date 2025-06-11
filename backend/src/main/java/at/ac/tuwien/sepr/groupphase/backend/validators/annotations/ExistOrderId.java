package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistOrderIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of OrderId. Checks if given id is present in Order Table in Database.
 */
@Constraint(validatedBy = ExistOrderIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistOrderId {
    String message() default "Assigned Order needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
