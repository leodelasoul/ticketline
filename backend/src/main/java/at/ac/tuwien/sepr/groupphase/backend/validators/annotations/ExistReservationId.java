package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistReservationIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

@Constraint(validatedBy = ExistReservationIdValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistReservationId {
    String message() default "Reservation id must be in the system";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
