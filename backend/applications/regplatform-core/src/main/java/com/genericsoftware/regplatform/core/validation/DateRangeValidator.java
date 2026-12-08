package com.genericsoftware.regplatform.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

/**
 * Validator for {@link ValidDateRange}.
 *
 * <p>
 * Expects the validated object to expose {@code validFrom()} and {@code validTo()} via reflection (Java record accessor
 * methods). Passes when either date is {@code null}; fails when both are present and {@code validFrom} is not strictly
 * before {@code validTo}.
 *
 * @since 1.0
 */
public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        try {
            LocalDate from = invoke(value, "validFrom");
            LocalDate to = invoke(value, "validTo");

            if (from == null || to == null) {
                return true;
            }

            if (!from.isBefore(to)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("{validation.offer.date.range}").addPropertyNode("validTo")
                        .addConstraintViolation();
                return false;
            }

            return true;

        } catch (ReflectiveOperationException e) {
            return true;
        }
    }

    private LocalDate invoke(Object target, String methodName) throws ReflectiveOperationException {
        Object result = target.getClass().getMethod(methodName).invoke(target);
        if (result == null) {
            return null;
        }
        // Handle Optional<LocalDate> (used in update requests)
        if (result instanceof java.util.Optional<?> opt) {
            return opt.map(v -> (LocalDate) v).orElse(null);
        }
        return (LocalDate) result;
    }
}
