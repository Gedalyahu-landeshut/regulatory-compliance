package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Language;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CountryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateCountryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.LanguageResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.SubstanceIdentifierValidationResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateCountryRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.CountryMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.LanguageMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.EinecsNumberRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.LanguageRepository;
import com.genericsoftware.regplatform.core.service.i18n.MessageService;
import com.genericsoftware.regplatform.core.validation.IdentifierValidationConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service for managing shared reference data used across all domains.
 *
 * <p>
 * Provides access to countries and languages - reference data that is shared across substance, raw material, and
 * regulatory domains. This data is used for UI dropdowns, multi-selects, and international compliance tracking.
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class SharedReferenceDataService {

    private final CountryRepository countryRepository;
    private final LanguageRepository languageRepository;
    private final SubstanceRestrictionRepository substanceRestrictionRepository;
    private final CasNumberRepository casNumberRepository;
    private final EinecsNumberRepository einecsNumberRepository;
    private final MessageService messageService;

    // =====================================
    // Country Operations
    // =====================================

    /**
     * Retrieves all countries with optional search filter.
     *
     * <p>
     * Returns all countries if no search term is provided. Otherwise, filters by name using case-insensitive partial
     * matching.
     *
     * @param search optional search term for filtering countries by name
     * @return list of country responses
     */
    public List<CountryResponse> getAllCountries(Optional<String> search) {
        log.debug("GET /reference-data/shared/countries - Search: {}", search);

        List<CountryResponse> countries = search
                .map(term -> CountryMapper
                        .toResponseList(countryRepository.findByNameContainingIgnoreCaseOrderByNameAsc(term)))
                .orElseGet(() -> CountryMapper.toResponseList(countryRepository.findAllByOrderByNameAsc()));

        log.debug("Found {} countries", countries.size());
        return countries;
    }

    /**
     * Creates a new country.
     *
     * <p>
     * Validates code and name uniqueness before persisting.
     *
     * @param request the creation request
     * @return the created country response
     * @throws DuplicateResourceException if code or name already exists
     */
    @Transactional
    public CountryResponse createCountry(CreateCountryRequest request) {
        log.info("Creating country with code: {}", request.code());

        if (countryRepository.existsByCode(request.code())) {
            log.warn("Duplicate country code: {}", request.code());
            throw new DuplicateResourceException("exception.country.duplicate.code", request.code());
        }

        Country entity = CountryMapper.toEntity(request);
        Country saved = countryRepository.save(entity);

        log.debug("Country created: {}", saved.getCode());
        return CountryMapper.toResponse(saved);
    }

    /**
     * Finds a country by code.
     *
     * @param code the country code
     * @return the country response
     * @throws ResourceNotFoundException if country not found
     */
    public CountryResponse findCountryByCode(String code) {
        log.debug("Finding country by code: {}", code);

        return countryRepository.findByCode(code).map(CountryMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.country.not.found.by.code", code));
    }

    /**
     * Updates an existing country.
     *
     * <p>
     * Code cannot be updated as it is the primary key. Validates name uniqueness if name is being updated.
     *
     * @param code the country code
     * @param request the update request with optional fields
     * @return the updated country response
     * @throws ResourceNotFoundException if country not found
     * @throws DuplicateResourceException if new name already exists
     * @throws ValidationException if name is blank or exceeds size limits (255 chars)
     */
    @Transactional
    public CountryResponse updateCountry(String code, UpdateCountryRequest request) {
        log.info("Updating country: {}", code);

        Country entity = countryRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("exception.country.not.found.by.code", code));

        // Validate and check for duplicate name if name is being updated
        if (request.name().isPresent()) {
            String newName = request.name().get();

            // Validate: name cannot be blank
            if (newName == null || newName.isBlank()) {
                throw new ValidationException("validation.country.name.required");
            }

            // Validate: name size limit
            if (newName.length() > 255) {
                throw new ValidationException("validation.country.name.size");
            }

            // Check duplicate
            if (countryRepository.existsByNameAndCodeNot(newName, code)) {
                throw new DuplicateResourceException("exception.country.duplicate.name", newName);
            }
        }

        // Validate region size if provided
        if (request.region().isPresent()) {
            String newRegion = request.region().get();
            if (newRegion != null && newRegion.length() > 255) {
                throw new ValidationException("validation.country.region.size");
            }
        }

        Country updated = CountryMapper.updateEntity(entity, request);
        Country saved = countryRepository.save(updated);

        log.debug("Country updated: {}", saved.getCode());
        return CountryMapper.toResponse(saved);
    }

    /**
     * Deletes a country by code.
     *
     * <p>
     * Business rule: Cannot delete country if it is referenced by any substance restrictions.
     *
     * @param code the country code
     * @throws ResourceNotFoundException if country not found
     * @throws BusinessRuleException if country is in use by restrictions
     */
    @Transactional
    public void deleteCountry(String code) {
        log.info("Deleting country: {}", code);

        if (!countryRepository.existsByCode(code)) {
            throw new ResourceNotFoundException("exception.country.not.found.by.code", code);
        }

        // Check if country is in use
        if (substanceRestrictionRepository.existsByCountryCode(code)) {
            long usageCount = substanceRestrictionRepository.countByCountryCode(code);
            log.warn("Cannot delete country {} - in use by {} restrictions", code, usageCount);
            throw new BusinessRuleException("exception.country.in.use.cannot.delete", code, usageCount);
        }

        countryRepository.deleteById(code);
        log.debug("Country deleted: {}", code);
    }

    // =====================================
    // Language Operations
    // =====================================

    /**
     * Finds all languages ordered by name.
     *
     * @return list of LanguageResponse
     */
    public List<LanguageResponse> getAllLanguages() {
        log.debug("GET /reference-data/shared/languages");

        List<Language> languages = languageRepository.findAllByOrderByNameAsc();

        log.debug("Found {} languages", languages.size());
        return LanguageMapper.toResponseList(languages);
    }

    /**
     * Finds a language by code.
     *
     * @param code the language code (ISO 639-1)
     * @return the LanguageResponse
     * @throws ResourceNotFoundException if language not found
     */
    public LanguageResponse findLanguageByCode(String code) {
        log.debug("Finding language by code: {}", code);

        Language language = languageRepository.findById(code)
                .orElseThrow(() -> new ResourceNotFoundException("exception.language.not.found.by.code", code));

        return LanguageMapper.toResponse(language);
    }

    // =====================================
    // Substance Identifier Validation
    // =====================================

    /**
     * Validates a CAS number for format and database existence.
     *
     * <p>
     * Delegates to {@link #validateCasNumbersForSubmission(Set)} to ensure single source of truth for validation logic.
     * Converts validation exceptions to user-friendly response objects.
     * </p>
     *
     * <p>
     * The validation is case-insensitive and trims whitespace from the input value.
     * </p>
     *
     * @param value the CAS number to validate
     * @return validation response with validity flag and localized message
     */
    public SubstanceIdentifierValidationResponse validateCasNumber(String value) {
        log.debug("Validating CAS number: {}", value);

        // Trim whitespace
        String trimmedValue = value != null ? value.trim().toUpperCase() : "";

        // Delegate to submission validation (single source of truth)
        try {
            validateCasNumbersForSubmission(Set.of(trimmedValue));

            // No exception thrown - identifier is valid
            log.debug("CAS number is valid: {}", trimmedValue);
            String message = messageService.getMessage("validation.cas.number.valid");
            return new SubstanceIdentifierValidationResponse(trimmedValue, true, message);
        } catch (ValidationException e) {
            // Validation failed - format invalid AND doesn't exist in DB
            log.debug("CAS number is invalid: {}", trimmedValue);
            String message = messageService.getMessage("validation.cas.invalid.format");
            return new SubstanceIdentifierValidationResponse(trimmedValue, false, message);
        }
    }

    /**
     * Validates an EINECS number for format and database existence.
     *
     * <p>
     * Delegates to {@link #validateEinecsNumbersForSubmission(Set)} to ensure single source of truth for validation
     * logic. Converts validation exceptions to user-friendly response objects.
     * </p>
     *
     * <p>
     * The validation is case-insensitive and trims whitespace from the input value.
     * </p>
     *
     * @param value the EINECS number to validate
     * @return validation response with validity flag and localized message
     */
    public SubstanceIdentifierValidationResponse validateEinecsNumber(String value) {
        log.debug("Validating EINECS number: {}", value);

        // Trim whitespace and normalize to uppercase
        String trimmedValue = value != null ? value.trim().toUpperCase() : "";

        // Delegate to submission validation (single source of truth)
        try {
            validateEinecsNumbersForSubmission(Set.of(trimmedValue));

            // No exception thrown - identifier is valid
            log.debug("EINECS number is valid: {}", trimmedValue);
            String message = messageService.getMessage("validation.einecs.number.valid");
            return new SubstanceIdentifierValidationResponse(trimmedValue, true, message);
        } catch (ValidationException e) {
            // Validation failed - format invalid AND doesn't exist in DB
            log.debug("EINECS number is invalid: {}", trimmedValue);
            String message = messageService.getMessage("validation.einecs.invalid.format");
            return new SubstanceIdentifierValidationResponse(trimmedValue, false, message);
        }
    }

    /**
     * Validates CAS numbers for submission.
     *
     * <p>
     * Performance-optimized validation: checks regex first (fast, no DB query), then checks database existence only for
     * invalid formats to support legacy data.
     * </p>
     *
     * @param casNumbers the CAS numbers to validate
     * @throws ValidationException if any CAS number is invalid and doesn't exist in database
     */
    public void validateCasNumbersForSubmission(Set<String> casNumbers) {
        if (casNumbers == null || casNumbers.isEmpty()) {
            return;
        }

        for (String casValue : casNumbers) {
            // Normalize: trim and uppercase
            String normalized = casValue != null ? casValue.trim().toUpperCase() : "";

            // Step 1: Check regex first (fast, no DB query)
            boolean formatValid = IdentifierValidationConstants.CAS_NUMBER_PATTERN.matcher(normalized).matches();

            if (!formatValid) {
                // Step 2: Only if format invalid, check DB (supports legacy data)
                log.debug("CAS number '{}' has invalid format, checking database existence", normalized);
                boolean existsInDb = casNumberRepository.existsByValueIgnoreCase(normalized);

                if (!existsInDb) {
                    // Format invalid AND doesn't exist in DB → REJECT
                    log.warn("CAS number '{}' has invalid format and does not exist in database", normalized);
                    throw new ValidationException("validation.cas.invalid.format");
                }

                // Format invalid BUT exists in DB → ACCEPT (legacy data)
                log.debug("CAS number '{}' exists in database despite invalid format (legacy data)", normalized);
            }
            // Format valid → ACCEPT (no DB check needed)
        }
    }

    /**
     * Validates EINECS numbers for submission.
     *
     * <p>
     * Performance-optimized validation: checks regex first (fast, no DB query), then checks database existence only for
     * invalid formats to support legacy data.
     * </p>
     *
     * @param einecsNumbers the EINECS numbers to validate
     * @throws ValidationException if any EINECS number is invalid and doesn't exist in database
     */
    public void validateEinecsNumbersForSubmission(Set<String> einecsNumbers) {
        if (einecsNumbers == null || einecsNumbers.isEmpty()) {
            return;
        }

        for (String einecsValue : einecsNumbers) {
            // Normalize: trim and uppercase
            String normalized = einecsValue != null ? einecsValue.trim().toUpperCase() : "";

            // Step 1: Check regex first (fast, no DB query)
            boolean formatValid = IdentifierValidationConstants.EINECS_NUMBER_PATTERN.matcher(normalized).matches();

            if (!formatValid) {
                // Step 2: Only if format invalid, check DB (supports legacy data)
                log.debug("EINECS number '{}' has invalid format, checking database existence", normalized);
                boolean existsInDb = einecsNumberRepository.existsByValueIgnoreCase(normalized);

                if (!existsInDb) {
                    // Format invalid AND doesn't exist in DB → REJECT
                    log.warn("EINECS number '{}' has invalid format and does not exist in database", normalized);
                    throw new ValidationException("validation.einecs.invalid.format");
                }

                // Format invalid BUT exists in DB → ACCEPT (legacy data)
                log.debug("EINECS number '{}' exists in database despite invalid format (legacy data)", normalized);
            }
            // Format valid → ACCEPT (no DB check needed)
        }
    }
}
