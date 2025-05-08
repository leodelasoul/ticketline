package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.UniqueOrderValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;

@Constraint(validatedBy = UniqueOrderValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueOrder {
    String message() default "Order needs to be unique for each invoice";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}