package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.OrderOnlyWhenBoughtOrCacelledValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;

/**
 * Validator Bean for type Validation of Reservation. Checks if Order is assigned only to bought or cancelled Reservations.
 */
@Documented
@Constraint(validatedBy = OrderOnlyWhenBoughtOrCacelledValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface OrderOnlyWhenBoughtOrCacelled {
    String message() default "No order should exist for reserved tickets";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}


