package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.SubstanceIdentifierValidationResponse;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.EinecsNumberRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.LanguageRepository;
import com.genericsoftware.regplatform.core.service.i18n.MessageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for SharedReferenceDataService validation methods.
 *
 * <p>
 * Tests CAS and EINECS number validation logic with various scenarios including format validation, database existence
 * checks, and case-insensitive handling.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SharedReferenceDataService Validation Tests")
class SharedReferenceDataServiceTest {

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private LanguageRepository languageRepository;

    @Mock
    private SubstanceRestrictionRepository substanceRestrictionRepository;

    @Mock
    private CasNumberRepository casNumberRepository;

    @Mock
    private EinecsNumberRepository einecsNumberRepository;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private SharedReferenceDataService service;

    // =====================================
    // CAS Number Validation Tests
    // =====================================

    @Test
    @DisplayName("validateCasNumber returns valid=true when CAS is valid")
    void validateCasNumber_returnsValid_when_valid() {
        // Given
        String casNumber = "7439-92-1";
        when(messageService.getMessage("validation.cas.number.valid")).thenReturn("CAS number is valid");

        // When
        SubstanceIdentifierValidationResponse result = service.validateCasNumber(casNumber);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(casNumber);
        assertThat(result.valid()).isTrue();
        assertThat(result.message()).isEqualTo("CAS number is valid");
    }

    @Test
    @DisplayName("validateCasNumber returns valid=false when format invalid")
    void validateCasNumber_returnsInvalid_when_formatInvalid() {
        // Given
        String casNumber = "invalid-cas";
        String uppercase = "INVALID-CAS";
        when(casNumberRepository.existsByValueIgnoreCase(uppercase)).thenReturn(false);
        when(messageService.getMessage("validation.cas.invalid.format"))
                .thenReturn("Invalid CAS number format. Expected format: XXXXX-XX-X");

        // When
        SubstanceIdentifierValidationResponse result = service.validateCasNumber(casNumber);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(uppercase);
        assertThat(result.valid()).isFalse();
        assertThat(result.message()).isEqualTo("Invalid CAS number format. Expected format: XXXXX-XX-X");
    }

    @Test
    @DisplayName("validateCasNumber returns valid=true when CAS exists in database even with invalid format")
    void validateCasNumber_returnsValid_when_existsInDatabaseDespiteInvalidFormat() {
        // Given - Legacy data might not match current format
        String casNumber = "legacy-cas-123";
        String uppercase = "LEGACY-CAS-123";
        when(casNumberRepository.existsByValueIgnoreCase(uppercase)).thenReturn(true);
        when(messageService.getMessage("validation.cas.number.valid")).thenReturn("CAS number is valid");

        // When
        SubstanceIdentifierValidationResponse result = service.validateCasNumber(casNumber);

        // Then - Database existence takes precedence over format validation
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(uppercase);
        assertThat(result.valid()).isTrue();
        assertThat(result.message()).isEqualTo("CAS number is valid");
    }

    @Test
    @DisplayName("validateCasNumber normalizes to uppercase")
    void validateCasNumber_normalizesToUppercase_when_inputHasWhitespaceAndLowercase() {
        // Given - Input with whitespace and mixed case
        String casNumber = "  7439-92-1  ";
        String trimmed = "7439-92-1";
        when(messageService.getMessage("validation.cas.number.valid")).thenReturn("CAS number is valid");

        // When
        SubstanceIdentifierValidationResponse result = service.validateCasNumber(casNumber);

        // Then - Should normalize (trim + uppercase)
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(trimmed);
        assertThat(result.valid()).isTrue();
        assertThat(result.message()).isEqualTo("CAS number is valid");
    }

    // =====================================
    // EINECS Number Validation Tests
    // =====================================

    @Test
    @DisplayName("validateEinecsNumber returns valid=true when EINECS is valid")
    void validateEinecsNumber_returnsValid_when_valid() {
        // Given
        String einecsNumber = "200-001-8";
        when(messageService.getMessage("validation.einecs.number.valid")).thenReturn("EINECS number is valid");

        // When
        SubstanceIdentifierValidationResponse result = service.validateEinecsNumber(einecsNumber);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(einecsNumber);
        assertThat(result.valid()).isTrue();
        assertThat(result.message()).isEqualTo("EINECS number is valid");
    }

    @Test
    @DisplayName("validateEinecsNumber returns valid=false when format invalid")
    void validateEinecsNumber_returnsInvalid_when_formatInvalid() {
        // Given
        String einecsNumber = "invalid-einecs";
        String uppercase = "INVALID-EINECS";
        when(einecsNumberRepository.existsByValueIgnoreCase(uppercase)).thenReturn(false);
        when(messageService.getMessage("validation.einecs.invalid.format"))
                .thenReturn("Invalid EINECS number format. Expected format: XXX-XXX-X");

        // When
        SubstanceIdentifierValidationResponse result = service.validateEinecsNumber(einecsNumber);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(uppercase);
        assertThat(result.valid()).isFalse();
        assertThat(result.message()).isEqualTo("Invalid EINECS number format. Expected format: XXX-XXX-X");
    }

    @Test
    @DisplayName("validateEinecsNumber returns valid=false when EINECS starts with invalid digit")
    void validateEinecsNumber_returnsInvalid_when_startsWithInvalidDigit() {
        // Given - EINECS must start with 2-5
        String einecsNumber = "100-001-8";
        when(einecsNumberRepository.existsByValueIgnoreCase(einecsNumber)).thenReturn(false);
        when(messageService.getMessage("validation.einecs.invalid.format"))
                .thenReturn("Invalid EINECS number format. Expected format: XXX-XXX-X");

        // When
        SubstanceIdentifierValidationResponse result = service.validateEinecsNumber(einecsNumber);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(einecsNumber);
        assertThat(result.valid()).isFalse();
        assertThat(result.message()).isEqualTo("Invalid EINECS number format. Expected format: XXX-XXX-X");
    }

    @Test
    @DisplayName("validateEinecsNumber returns valid=true when EINECS exists in database even with invalid format")
    void validateEinecsNumber_returnsValid_when_existsInDatabaseDespiteInvalidFormat() {
        // Given - Legacy data might not match current format
        String einecsNumber = "legacy-einecs-123";
        String uppercase = "LEGACY-EINECS-123";
        when(einecsNumberRepository.existsByValueIgnoreCase(uppercase)).thenReturn(true);
        when(messageService.getMessage("validation.einecs.number.valid")).thenReturn("EINECS number is valid");

        // When
        SubstanceIdentifierValidationResponse result = service.validateEinecsNumber(einecsNumber);

        // Then - Database existence takes precedence over format validation
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(uppercase);
        assertThat(result.valid()).isTrue();
        assertThat(result.message()).isEqualTo("EINECS number is valid");
    }

    @Test
    @DisplayName("validateEinecsNumber normalizes to uppercase")
    void validateEinecsNumber_normalizesToUppercase_when_inputHasWhitespaceAndLowercase() {
        // Given - Input with whitespace
        String einecsNumber = "  200-001-8  ";
        String trimmed = "200-001-8";
        when(messageService.getMessage("validation.einecs.number.valid")).thenReturn("EINECS number is valid");

        // When
        SubstanceIdentifierValidationResponse result = service.validateEinecsNumber(einecsNumber);

        // Then - Should normalize (trim + uppercase)
        assertThat(result).isNotNull();
        assertThat(result.value()).isEqualTo(trimmed);
        assertThat(result.valid()).isTrue();
        assertThat(result.message()).isEqualTo("EINECS number is valid");
    }
}
