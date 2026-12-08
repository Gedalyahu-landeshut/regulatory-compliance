package com.genericsoftware.regplatform.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validation annotation to ensure a ProductType UUID reference exists in the database.
 *
 * <p>
 * This annotation validates that the provided UUID corresponds to an existing ProductType entity. It is designed for
 * optional fields - {@code null} values are considered valid.
 *
 * <p>
 * Example usage:
 *
 * <pre>
 * public record CreateRawMaterialRequest(&#64;NotBlank String commercialName, &#64;ValidProductType UUID productTypeId // Validates
 *                                                                                                              // existence
 * ) {
 * }
 * </pre>
 *
 * <p>
 * The validation is performed at the DTO level before the request reaches the service layer, providing:
 * <ul>
 * <li>Early failure detection</li>
 * <li>Clear, user-friendly error messages</li>
 * <li>Prevention of partial transaction execution</li>
 * <li>Consistent validation behavior across all endpoints</li>
 * </ul>
 *
 * @since 1.0
 * @see ValidProductTypeValidator
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidProductTypeValidator.class)
@Documented
public @interface ValidProductType {

    /**
     * The error message to return when validation fails.
     *
     * @return the error message key from messages.properties
     */
    String message() default "{validation.product.type.invalid}";

    /**
     * Allows the specification of validation groups.
     *
     * @return the validation groups
     */
    Class<?>[] groups() default {};

    /**
     * Can be used by clients of the Bean Validation API to assign custom payload objects to a constraint.
     *
     * @return the payload
     */
    Class<? extends Payload>[] payload() default {};
}
