package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.ElementType.ANNOTATION_TYPE;

import at.ac.tuwien.sepr.groupphase.backend.validators.UniqueStageRowColumnSectorValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = UniqueStageRowColumnSectorValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueStageRowColumnSector {
    String message() default "Combination of stage, row, column and sector must be unique for SEATING type";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}