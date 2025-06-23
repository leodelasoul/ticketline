package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;

import at.ac.tuwien.sepr.groupphase.backend.validators.EventTypeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = EventTypeValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEventType {
    String message() default "Event type must be MOVIE, CONCERT, THEATER, or KEYNOTE";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}