package com.genericsoftware.regplatform.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validates that {@code validFrom} is strictly before {@code validTo} when both are present.
 *
 * <p>
 * Apply at class level on any record that exposes {@code validFrom()} and {@code validTo()} of type
 * {@link java.time.LocalDate}. The check is skipped when either date is {@code null}.
 *
 * @since 1.0
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateRangeValidator.class)
@Documented
public @interface ValidDateRange {

    String message() default "{validation.offer.date.range}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
