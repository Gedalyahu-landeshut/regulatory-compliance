package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.CountryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateCountryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.LanguageResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.SubstanceIdentifierValidationResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateCountryRequest;
import com.genericsoftware.regplatform.core.service.referencedata.SharedReferenceDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for shared reference data used across all domains.
 *
 * <p>
 * Provides endpoints for countries and languages - reference data shared across substance, raw material, and regulatory
 * domains. This data is used for international compliance tracking, document language management, and regulatory
 * restrictions.
 * </p>
 *
 * <p>
 * Base path: /v1/reference-data/shared
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/shared")
@RequiredArgsConstructor
@Slf4j
public class SharedReferenceDataController {

    private final SharedReferenceDataService sharedReferenceDataService;

    // =====================================
    // Country Endpoints
    // =====================================

    /**
     * Retrieves all countries/geographic areas with optional search filter.
     *
     * <p>
     * GET /v1/reference-data/shared/countries
     * </p>
     *
     * <p>
     * Query parameters: - search: Optional search term for filtering countries by name (case-insensitive)
     * </p>
     *
     * @param search optional search term
     * @return 200 OK with list of country responses
     */
    @GetMapping("/countries")
    public ResponseEntity<List<CountryResponse>> getCountries(@RequestParam(required = false) String search) {
        log.debug("GET /v1/reference-data/shared/countries - Search: {}", search);
        return ResponseEntity.ok(sharedReferenceDataService.getAllCountries(Optional.ofNullable(search)));
    }

    /**
     * Creates a new country.
     *
     * <p>
     * POST /v1/reference-data/shared/countries
     * </p>
     *
     * @param request the creation request with validation
     * @return 201 Created with country response and Location header
     */
    @PostMapping("/countries")
    public ResponseEntity<CountryResponse> createCountry(@Valid @RequestBody CreateCountryRequest request) {
        log.info("POST /v1/reference-data/shared/countries - Creating country: {}", request.code());
        CountryResponse response = sharedReferenceDataService.createCountry(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{code}").buildAndExpand(response.code())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a country by code.
     *
     * <p>
     * GET /v1/reference-data/shared/countries/{code}
     * </p>
     *
     * @param code the country code
     * @return 200 OK with country response
     */
    @GetMapping("/countries/{code}")
    public ResponseEntity<CountryResponse> getCountryByCode(@PathVariable String code) {
        log.debug("GET /v1/reference-data/shared/countries/{} - Retrieving country", code);
        return ResponseEntity.ok(sharedReferenceDataService.findCountryByCode(code));
    }

    /**
     * Updates an existing country.
     *
     * <p>
     * PUT /v1/reference-data/shared/countries/{code}
     * </p>
     *
     * <p>
     * Code cannot be updated as it is the primary key.
     * </p>
     *
     * @param code the country code
     * @param request the update request with optional fields
     * @return 200 OK with updated country response
     */
    @PutMapping("/countries/{code}")
    public ResponseEntity<CountryResponse> updateCountry(@PathVariable String code,
            @Valid @RequestBody UpdateCountryRequest request) {
        log.info("PUT /v1/reference-data/shared/countries/{} - Updating country", code);
        return ResponseEntity.ok(sharedReferenceDataService.updateCountry(code, request));
    }

    /**
     * Deletes a country by code.
     *
     * <p>
     * DELETE /v1/reference-data/shared/countries/{code}
     * </p>
     *
     * <p>
     * Business rule: Cannot delete country if it is referenced by any substance restrictions.
     * </p>
     *
     * @param code the country code
     * @return 204 No Content
     */
    @DeleteMapping("/countries/{code}")
    public ResponseEntity<Void> deleteCountry(@PathVariable String code) {
        log.info("DELETE /v1/reference-data/shared/countries/{} - Deleting country", code);
        sharedReferenceDataService.deleteCountry(code);
        return ResponseEntity.noContent().build();
    }

    // =====================================
    // Language Endpoints
    // =====================================

    /**
     * Retrieves all languages ordered by name.
     *
     * <p>
     * GET /v1/reference-data/shared/languages
     * </p>
     *
     * @return 200 OK with list of languages
     */
    @GetMapping("/languages")
    public ResponseEntity<List<LanguageResponse>> getAllLanguages() {
        log.debug("GET /v1/reference-data/shared/languages");
        return ResponseEntity.ok(sharedReferenceDataService.getAllLanguages());
    }

    /**
     * Retrieves a language by code.
     *
     * <p>
     * GET /v1/reference-data/shared/languages/{code}
     * </p>
     *
     * @param code the language code (ISO 639-1)
     * @return 200 OK with the language
     */
    @GetMapping("/languages/{code}")
    public ResponseEntity<LanguageResponse> getLanguageByCode(@PathVariable String code) {
        log.debug("GET /v1/reference-data/shared/languages/{}", code);
        return ResponseEntity.ok(sharedReferenceDataService.findLanguageByCode(code));
    }

    // =====================================
    // Substance Identifier Validation Endpoints
    // =====================================

    /**
     * Validates a CAS number for format and database existence.
     *
     * <p>
     * GET /v1/reference-data/shared/cas-numbers/validate?value={value}
     * </p>
     *
     * <p>
     * This endpoint validates a CAS number using a two-step process: 1. Database existence check (priority) - if the
     * value exists in the database, it is considered valid regardless of format 2. Format validation - if not in
     * database, validates against the CAS number regex pattern (XXXXX-XX-X)
     * </p>
     *
     * <p>
     * The validation is case-insensitive and trims whitespace from the input value.
     * </p>
     *
     * @param value the CAS number to validate (query parameter)
     * @return 200 OK with validation response (always 200, details in response body)
     */
    @GetMapping("/cas-numbers/validate")
    public ResponseEntity<SubstanceIdentifierValidationResponse> validateCasNumber(
            @RequestParam(required = true) String value) {
        log.debug("GET /v1/reference-data/shared/cas-numbers/validate?value={}", value);
        return ResponseEntity.ok(sharedReferenceDataService.validateCasNumber(value));
    }

    /**
     * Validates an EINECS number for format and database existence.
     *
     * <p>
     * GET /v1/reference-data/shared/einecs-numbers/validate?value={value}
     * </p>
     *
     * <p>
     * This endpoint validates an EINECS number using a two-step process: 1. Database existence check (priority) - if
     * the value exists in the database, it is considered valid regardless of format 2. Format validation - if not in
     * database, validates against the EINECS number regex pattern (XXX-XXX-X)
     * </p>
     *
     * <p>
     * The validation is case-insensitive and trims whitespace from the input value.
     * </p>
     *
     * @param value the EINECS number to validate (query parameter)
     * @return 200 OK with validation response (always 200, details in response body)
     */
    @GetMapping("/einecs-numbers/validate")
    public ResponseEntity<SubstanceIdentifierValidationResponse> validateEinecsNumber(
            @RequestParam(required = true) String value) {
        log.debug("GET /v1/reference-data/shared/einecs-numbers/validate?value={}", value);
        return ResponseEntity.ok(sharedReferenceDataService.validateEinecsNumber(value));
    }
}
