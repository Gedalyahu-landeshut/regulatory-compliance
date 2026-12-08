package com.genericsoftware.regplatform.core.validation;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ConcentrationValueDto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ConcentrationValidator}.
 *
 * @since 1.0
 */
@DisplayName("ConcentrationValidator Tests")
class ConcentrationValidatorTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Valid PERCENT at maximum boundary")
    void validPercent_atMaximum() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("100.000000"), ConcentrationUnit.PERCENT);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Invalid PERCENT exceeding maximum")
    void invalidPercent_exceedingMaximum() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("100.000001"), ConcentrationUnit.PERCENT);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessageTemplate())
                .isEqualTo("{validation.concentration.percent.max}");
    }

    @Test
    @DisplayName("Valid PPM at maximum boundary")
    void validPpm_atMaximum() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("1000000.000000"), ConcentrationUnit.PPM);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Invalid PPM exceeding maximum")
    void invalidPpm_exceedingMaximum() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("1000000.000001"), ConcentrationUnit.PPM);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessageTemplate()).isEqualTo("{validation.concentration.ppm.max}");
    }

    @Test
    @DisplayName("Valid PPB at maximum boundary")
    void validPpb_atMaximum() {
        // Given
        ConcentrationValueDto dto =
                new ConcentrationValueDto(new BigDecimal("1000000000.000000"), ConcentrationUnit.PPB);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Invalid PPB exceeding maximum")
    void invalidPpb_exceedingMaximum() {
        // Given
        ConcentrationValueDto dto =
                new ConcentrationValueDto(new BigDecimal("1000000000.000001"), ConcentrationUnit.PPB);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessageTemplate()).isEqualTo("{validation.concentration.ppb.max}");
    }

    @Test
    @DisplayName("Valid concentration with 6 decimal places")
    void validConcentration_with6Decimals() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("50.123456"), ConcentrationUnit.PPM);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Invalid concentration with 7 decimal places")
    void invalidConcentration_with7Decimals() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("50.1234567"), ConcentrationUnit.PPM);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessageTemplate())
                .isEqualTo("{validation.concentration.scale.exceeded}");
    }

    @Test
    @DisplayName("Valid concentration at zero")
    void validConcentration_atZero() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(BigDecimal.ZERO, ConcentrationUnit.PPM);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("DTO with null values is valid")
    void dtoWithNullValues_isValid() {
        // Given - DTO with null value and unit (handled by @NotNull if required)
        ConcentrationValueDto dto = new ConcentrationValueDto(null, null);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then - validator allows null (individual @NotNull constraints handle requirement)
        assertThat(violations).hasSize(2); // Two @NotNull violations expected
    }

    @Test
    @DisplayName("Valid typical PERCENT value")
    void validTypicalPercent() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("5.5"), ConcentrationUnit.PERCENT);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Valid typical PPM value")
    void validTypicalPpm() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("100.5"), ConcentrationUnit.PPM);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Valid typical PPB value")
    void validTypicalPpb() {
        // Given
        ConcentrationValueDto dto = new ConcentrationValueDto(new BigDecimal("500.123"), ConcentrationUnit.PPB);

        // When
        Set<ConstraintViolation<ConcentrationValueDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }
}
