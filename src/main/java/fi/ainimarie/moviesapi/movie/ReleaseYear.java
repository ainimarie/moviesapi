package fi.ainimarie.moviesapi.movie;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.time.Year;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * A release year from 1888 to next year.
 * The upper bound moves every year, so {@code @Max} can't express it.
 */
@Target(FIELD)
@Retention(RUNTIME)
@Constraint(validatedBy = ReleaseYear.Validator.class)
public @interface ReleaseYear {

    String message() default "must be between 1888 and next year";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ReleaseYear, Integer> {

        private static final int FIRST_FILM_YEAR = 1888;

        @Override
        public boolean isValid(Integer year, ConstraintValidatorContext context) {
            // null is left to @NotNull
            return year == null || (year >= FIRST_FILM_YEAR && year <= Year.now().getValue() + 1);
        }
    }
}
