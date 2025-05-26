package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistStageIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of StageId. Checks if given id is present in Stage Table in Database.
 */
@Constraint(validatedBy = ExistStageIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistStageId {
    String message() default "Assigned Stage needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
