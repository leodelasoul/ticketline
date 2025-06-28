package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistSectorIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of SectorId. Checks if given id is present in Sector Table in Database.
 */
@Constraint(validatedBy = ExistSectorIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistSectorId {
    String message() default "Assigned Sector needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
