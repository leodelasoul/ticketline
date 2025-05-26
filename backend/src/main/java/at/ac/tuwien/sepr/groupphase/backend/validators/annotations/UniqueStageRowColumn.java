package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.UniqueStageRowColumnValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Seat. Checks if Row, Column and Stage is Unique for each Seat.
 */
@Documented
@Constraint(validatedBy = UniqueStageRowColumnValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueStageRowColumn {
    String message() default "Combination of seat row and column must be unique for each stage";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
