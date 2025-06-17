package at.ac.tuwien.sepr.groupphase.backend.validators.annotations;


import at.ac.tuwien.sepr.groupphase.backend.validators.UniqueEmaiInSystemForUser;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = UniqueEmaiInSystemForUser.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
public @interface UniqueEmail {
    String message() default "This email address already exists";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};


    String idField() default "";


}