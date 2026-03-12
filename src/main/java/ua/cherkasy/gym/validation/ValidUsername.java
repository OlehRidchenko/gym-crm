package ua.cherkasy.gym.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = {})
@Pattern(
        regexp = "^[a-zA-Z0-9._]{5,20}$"
)
@ReportAsSingleViolation
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidUsername {
    String message() default
            "Username must be 5-20 characters long and contain only letters, digits, '.' or '_'";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
