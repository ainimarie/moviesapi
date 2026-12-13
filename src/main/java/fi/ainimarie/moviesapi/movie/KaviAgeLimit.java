package fi.ainimarie.moviesapi.movie;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.util.Set;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * A Finnish (KAVI) age rating: 0 (S, all ages), 7, 12, 16 or 18.
 */
@Target(FIELD)
@Retention(RUNTIME)
@Constraint(validatedBy = KaviAgeLimit.Validator.class)
public @interface KaviAgeLimit {

    String message() default "must be one of 0, 7, 12, 16, 18";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<KaviAgeLimit, Integer> {

        private static final Set<Integer> KAVI_AGE_LIMITS = Set.of(0, 7, 12, 16, 18);

        @Override
        public boolean isValid(Integer ageLimit, ConstraintValidatorContext context) {
            // null is allowed: the age limit is optional
            return ageLimit == null || KAVI_AGE_LIMITS.contains(ageLimit);
        }
    }
}
