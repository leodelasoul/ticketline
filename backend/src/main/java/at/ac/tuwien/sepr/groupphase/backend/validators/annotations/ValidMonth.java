package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ValidMonthValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Documented
@Constraint(validatedBy = ValidMonthValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidMonth {
    String message() default "Invalid month. Must be a valid month name (e.g., January)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
