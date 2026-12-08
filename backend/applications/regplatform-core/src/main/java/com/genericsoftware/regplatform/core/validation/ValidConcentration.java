package com.genericsoftware.regplatform.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validates concentration values based on their unit.
 *
 * <p>
 * Validates that concentration values are within acceptable ranges for their unit and have no more than 6 decimal
 * places:
 * <ul>
 * <li>PERCENT: 0.000000 to 100.000000</li>
 * <li>PPM: 0.000000 to 1000000.000000</li>
 * <li>PPB: 0.000000 to 1000000000.000000</li>
 * </ul>
 *
 * <p>
 * This annotation can be applied to
 * {@link com.genericsoftware.regplatform.core.dto.inventory.impurity.ConcentrationValueDto} objects to validate both value
 * and unit together.
 *
 * @since 1.0
 */
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ConcentrationValidator.class)
@Documented
public @interface ValidConcentration {

    String message() default "{validation.concentration.invalid}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
