package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.UniqueOrderValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Invoice. Checks if Order in given Invoice is Unique in database.
 */
@Documented
@Constraint(validatedBy = UniqueOrderValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueOrder {
    String message() default "Order needs to be unique for each invoice";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}