package com.genericsoftware.regplatform.core.validation;

import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Validator for {@link ValidProductType} annotation.
 *
 * <p>
 * Checks if a ProductType UUID exists in the database. This validator is invoked during Bean Validation processing,
 * typically at the controller layer when {@code @Valid} or {@code @Validated} is used.
 *
 * <p>
 * <strong>Null Handling:</strong> {@code null} values are considered valid. This allows the annotation to be used on
 * optional fields. Use {@code @NotNull} in addition to {@code @ValidProductType} if the field is mandatory.
 *
 * <p>
 * <strong>Performance Note:</strong> This validator performs a database query for each validation. For bulk operations,
 * consider caching or alternative validation strategies.
 *
 * <p>
 * <strong>Lazy Initialization:</strong> The repository is injected lazily to avoid circular dependency issues during
 * Spring context initialization.
 *
 * @since 1.0
 * @see ValidProductType
 */
@Component
public class ValidProductTypeValidator implements ConstraintValidator<ValidProductType, UUID> {

    private static final Logger logger = LoggerFactory.getLogger(ValidProductTypeValidator.class);

    private final ProductTypeRepository productTypeRepository;

    /**
     * Constructor with lazy repository injection to avoid circular dependencies.
     *
     * @param productTypeRepository the repository for ProductType entities
     */
    @Autowired
    public ValidProductTypeValidator(@Lazy ProductTypeRepository productTypeRepository) {
        this.productTypeRepository = productTypeRepository;
    }

    /**
     * Validates that the given UUID corresponds to an existing ProductType.
     *
     * @param value the UUID to validate (may be {@code null})
     * @param context the validation context
     * @return {@code true} if the value is {@code null} or references an existing ProductType, {@code false} otherwise
     */
    @Override
    public boolean isValid(UUID value, ConstraintValidatorContext context) {
        // Null values are valid - use @NotNull if field is required
        if (value == null) {
            return true;
        }

        boolean exists = productTypeRepository.existsById(value);

        if (!exists) {
            logger.debug("Validation failed: ProductType with ID {} does not exist", value);
        }

        return exists;
    }
}
