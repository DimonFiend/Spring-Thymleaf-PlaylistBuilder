package Ilya_Dima.ex4.validators;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * defines UniqueEmail atributte.
 */
@Constraint(validatedBy = UniqueEmailValidator.class)
@Documented
@Target({ FIELD })
@Retention(RUNTIME)
public @interface UniqueEmail {
    String message() default "This email is already registered.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
