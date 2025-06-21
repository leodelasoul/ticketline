package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.ExistReservationNumberValidator;
import at.ac.tuwien.sepr.groupphase.backend.validators.ExistSeatIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

@Constraint(validatedBy = ExistReservationNumberValidator.class)
@Target({FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistReservationNumber {
    String message() default "Reservation number must exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
