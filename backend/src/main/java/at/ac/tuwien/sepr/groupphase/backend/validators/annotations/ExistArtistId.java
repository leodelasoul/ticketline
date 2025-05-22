package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistArtistIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Validator Bean for field Validation of ArtistId. Checks if given id is present in Artist Table in Database.
 */
@Constraint(validatedBy = ExistArtistIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistArtistId {
    String message() default "Assigned Artist needs to exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
