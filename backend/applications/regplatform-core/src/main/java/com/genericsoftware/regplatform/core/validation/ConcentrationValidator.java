package com.genericsoftware.regplatform.core.validation;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ConcentrationValueDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

/**
 * Validator for {@link ValidConcentration} annotation.
 *
 * <p>
 * Validates concentration values based on their unit:
 * <ul>
 * <li>PERCENT: 0 to 100</li>
 * <li>PPM (Parts Per Million): 0 to 1,000,000</li>
 * <li>PPB (Parts Per Billion): 0 to 1,000,000,000</li>
 * </ul>
 *
 * <p>
 * All values must have no more than 6 decimal places.
 *
 * @since 1.0
 */
public class ConcentrationValidator implements ConstraintValidator<ValidConcentration, ConcentrationValueDto> {

    private static final BigDecimal MAX_PERCENT = new BigDecimal("100");
    private static final BigDecimal MAX_PPM = new BigDecimal("1000000");
    private static final BigDecimal MAX_PPB = new BigDecimal("1000000000");
    private static final int MAX_SCALE = 6;

    @Override
    public boolean isValid(ConcentrationValueDto dto, ConstraintValidatorContext context) {
        // Null values are valid (handled by @NotNull if required)
        if (dto == null || dto.value() == null || dto.unit() == null) {
            return true;
        }

        BigDecimal value = dto.value();
        ConcentrationUnit unit = dto.unit();

        // Disable default constraint violation
        context.disableDefaultConstraintViolation();

        // Check decimal scale (max 6 decimal places)
        if (value.scale() > MAX_SCALE) {
            context.buildConstraintViolationWithTemplate("{validation.concentration.scale.exceeded}")
                    .addConstraintViolation();
            return false;
        }

        // Check unit-specific max values
        BigDecimal maxValue = getMaxValueForUnit(unit);
        if (value.compareTo(maxValue) > 0) {
            String messageKey = getMessageKeyForUnit(unit);
            context.buildConstraintViolationWithTemplate("{" + messageKey + "}").addConstraintViolation();
            return false;
        }

        return true;
    }

    private BigDecimal getMaxValueForUnit(ConcentrationUnit unit) {
        return switch (unit) {
            case PERCENT -> MAX_PERCENT;
            case PPM -> MAX_PPM;
            case PPB -> MAX_PPB;
        };
    }

    private String getMessageKeyForUnit(ConcentrationUnit unit) {
        return switch (unit) {
            case PERCENT -> "validation.concentration.percent.max";
            case PPM -> "validation.concentration.ppm.max";
            case PPB -> "validation.concentration.ppb.max";
        };
    }
}
