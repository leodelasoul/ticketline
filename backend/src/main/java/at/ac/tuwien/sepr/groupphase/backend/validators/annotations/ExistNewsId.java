package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistNewsIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of NewsId. Checks if given id is present in News Table in Database.
 */
@Constraint(validatedBy = ExistNewsIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistNewsId {
    String message() default "Assigned News needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
