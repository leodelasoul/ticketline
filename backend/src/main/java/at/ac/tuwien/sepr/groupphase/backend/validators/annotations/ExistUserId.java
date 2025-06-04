package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistUserIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of UserId. Checks if given id is present in User Table in Database.
 */
@Constraint(validatedBy = ExistUserIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistUserId {
    String message() default "Assigned User needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
