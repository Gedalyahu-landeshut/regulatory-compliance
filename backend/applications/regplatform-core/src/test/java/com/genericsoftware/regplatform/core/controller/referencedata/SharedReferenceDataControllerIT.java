package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.EinecsNumber;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.EinecsNumberRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for SharedReferenceDataController validation endpoints.
 *
 * <p>
 * Tests CAS and EINECS number validation endpoints with real database and Keycloak authentication.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("SharedReferenceDataController Validation Integration Tests")
class SharedReferenceDataControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private CasNumberRepository casNumberRepository;

    @Autowired
    private EinecsNumberRepository einecsNumberRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        casNumberRepository.deleteAll();
        einecsNumberRepository.deleteAll();
    }

    @Nested
    @DisplayName("CAS Number Validation Endpoint")
    class CasNumberValidation {

        @Test
        @DisplayName("Validate returns 200 with valid=true when CAS exists in database")
        void validate_returns200WithValidTrue_when_casExistsInDatabase() throws Exception {
            // Given
            String casNumber = "7439-92-1";
            casNumberRepository.save(CasNumber.builder().value(casNumber).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.value").value(casNumber))
                    .andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("CAS number is valid"));
        }

        @Test
        @DisplayName("Validate returns 200 with valid=true when CAS format is valid")
        void validate_returns200WithValidTrue_when_casFormatValid() throws Exception {
            // Given - Valid format is acceptable even if not in database
            String casNumber = "123456-78-9";
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.value").value(casNumber))
                    .andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("CAS number is valid"));
        }

        @Test
        @DisplayName("Validate returns 200 with valid=false when CAS format invalid")
        void validate_returns200WithValidFalse_when_casFormatInvalid() throws Exception {
            // Given
            String casNumber = "invalid-cas";
            String uppercase = "INVALID-CAS";
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.value").value(uppercase))
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid CAS number format. Expected format: XXXXX-XX-X"));
        }

        @Test
        @DisplayName("Validate returns 200 with valid=true when CAS exists despite invalid format (legacy data)")
        void validate_returns200WithValidTrue_when_casExistsDespiteInvalidFormat() throws Exception {
            // Given - Legacy CAS number with non-standard format
            String casNumber = "legacy-cas-123";
            String uppercase = "LEGACY-CAS-123";
            casNumberRepository.save(CasNumber.builder().value(uppercase).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then - Database existence takes precedence
            mockMvc.perform(
                    get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.value").value(uppercase))
                    .andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("CAS number is valid"));
        }

        @Test
        @DisplayName("Validate handles case-insensitive validation correctly")
        void validate_handlesCaseInsensitive_when_casHasWhitespace() throws Exception {
            // Given - CAS with whitespace
            String casNumber = "  7439-92-1  ";
            String trimmed = "7439-92-1";
            casNumberRepository.save(CasNumber.builder().value(trimmed).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then - Should normalize and find in database
            mockMvc.perform(
                    get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.value").value(trimmed))
                    .andExpect(jsonPath("$.valid").value(true));
        }

        @Test
        @DisplayName("Validate returns 401 when not authenticated")
        void validate_returns401_when_notAuthenticated() throws Exception {
            // Given
            String casNumber = "7439-92-1";

            // When & Then
            mockMvc.perform(get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Validate returns French message when Accept-Language is fr")
        void validate_returnsFrenchMessage_when_acceptLanguageIsFr() throws Exception {
            // Given
            String casNumber = "7439-92-1";
            casNumberRepository.save(CasNumber.builder().value(casNumber).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "fr");

            // When & Then
            mockMvc.perform(
                    get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("Le numéro CAS est valide"));
        }

        @Test
        @DisplayName("Validate handles values with slashes correctly")
        void validate_handlesSlashes_when_valueContainsSlash() throws Exception {
            // Given - Value with slash (common user input for "not applicable")
            String casNumber = "n/a";
            String uppercase = "N/A";
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then - API call should succeed (200 OK), validation runs and returns invalid format
            mockMvc.perform(
                    get("/v1/reference-data/shared/cas-numbers/validate").param("value", casNumber).headers(headers))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.value").value(uppercase))
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid CAS number format. Expected format: XXXXX-XX-X"));
        }
    }

    @Nested
    @DisplayName("EINECS Number Validation Endpoint")
    class EinecsNumberValidation {

        @Test
        @DisplayName("Validate returns 200 with valid=true when EINECS exists in database")
        void validate_returns200WithValidTrue_when_einecsExistsInDatabase() throws Exception {
            // Given
            String einecsNumber = "200-001-8";
            einecsNumberRepository.save(EinecsNumber.builder().value(einecsNumber).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.value").value(einecsNumber))
                    .andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("EINECS number is valid"));
        }

        @Test
        @DisplayName("Validate returns 200 with valid=true when EINECS format is valid")
        void validate_returns200WithValidTrue_when_einecsFormatValid() throws Exception {
            // Given - Valid format is acceptable even if not in database
            String einecsNumber = "234-567-8";
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.value").value(einecsNumber))
                    .andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("EINECS number is valid"));
        }

        @Test
        @DisplayName("Validate returns 200 with valid=false when EINECS format invalid")
        void validate_returns200WithValidFalse_when_einecsFormatInvalid() throws Exception {
            // Given
            String einecsNumber = "invalid-einecs";
            String uppercase = "INVALID-EINECS";
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.value").value(uppercase))
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid EINECS number format. Expected format: XXX-XXX-X"));
        }

        @Test
        @DisplayName("Validate returns 200 with valid=false when EINECS starts with invalid digit")
        void validate_returns200WithValidFalse_when_einecsStartsWithInvalidDigit() throws Exception {
            // Given - EINECS must start with 2-5
            String einecsNumber = "100-001-8";
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.value").value(einecsNumber))
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid EINECS number format. Expected format: XXX-XXX-X"));
        }

        @Test
        @DisplayName("Validate returns 200 with valid=true when EINECS exists despite invalid format (legacy data)")
        void validate_returns200WithValidTrue_when_einecsExistsDespiteInvalidFormat() throws Exception {
            // Given - Legacy EINECS number with non-standard format
            String einecsNumber = "legacy-einecs-123";
            String uppercase = "LEGACY-EINECS-123";
            einecsNumberRepository.save(EinecsNumber.builder().value(uppercase).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then - Database existence takes precedence
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.value").value(uppercase))
                    .andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("EINECS number is valid"));
        }

        @Test
        @DisplayName("Validate handles case-insensitive validation correctly")
        void validate_handlesCaseInsensitive_when_einecsHasWhitespace() throws Exception {
            // Given - EINECS with whitespace
            String einecsNumber = "  200-001-8  ";
            String trimmed = "200-001-8";
            einecsNumberRepository.save(EinecsNumber.builder().value(trimmed).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then - Should normalize and find in database
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.value").value(trimmed))
                    .andExpect(jsonPath("$.valid").value(true));
        }

        @Test
        @DisplayName("Validate returns 401 when not authenticated")
        void validate_returns401_when_notAuthenticated() throws Exception {
            // Given
            String einecsNumber = "200-001-8";

            // When & Then
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Validate returns French message when Accept-Language is fr")
        void validate_returnsFrenchMessage_when_acceptLanguageIsFr() throws Exception {
            // Given
            String einecsNumber = "200-001-8";
            einecsNumberRepository.save(EinecsNumber.builder().value(einecsNumber).build());
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "fr");

            // When & Then
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.valid").value(true))
                    .andExpect(jsonPath("$.message").value("Le numéro EINECS est valide"));
        }

        @Test
        @DisplayName("Validate handles values with slashes correctly")
        void validate_handlesSlashes_when_valueContainsSlash() throws Exception {
            // Given - Value with slash (common user input for "not applicable")
            String einecsNumber = "not/applicable";
            String uppercase = "NOT/APPLICABLE";
            HttpHeaders headers = authHelper.sysadminHeaders();
            headers.set("Accept-Language", "en");

            // When & Then - API call should succeed (200 OK), validation runs and returns invalid format
            mockMvc.perform(get("/v1/reference-data/shared/einecs-numbers/validate").param("value", einecsNumber)
                    .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.value").value(uppercase))
                    .andExpect(jsonPath("$.valid").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid EINECS number format. Expected format: XXX-XXX-X"));
        }
    }
}
