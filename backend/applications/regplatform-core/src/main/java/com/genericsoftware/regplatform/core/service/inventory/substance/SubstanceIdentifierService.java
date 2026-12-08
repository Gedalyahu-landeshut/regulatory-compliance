package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.*;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceIdentifierMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceIdentifierRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.EinecsNumberRepository;
import com.genericsoftware.regplatform.core.service.referencedata.SharedReferenceDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing substance identifiers (CAS and EINECS numbers). Provides CRUD operations and business logic for
 * chemical identifiers.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceIdentifierService {

    private final SubstanceIdentifierRepository identifierRepository;
    private final SubstanceRepository substanceRepository;
    private final CasNumberRepository casNumberRepository;
    private final EinecsNumberRepository einecsNumberRepository;
    private final SharedReferenceDataService sharedReferenceDataService;

    /**
     * Create a new identifier for a substance.
     *
     * @param substanceId the substance ID
     * @param request the identifier request
     * @return the created identifier response
     */
    public SubstanceIdentifierResponse create(UUID substanceId, SubstanceIdentifierRequest request) {
        log.info("Creating identifier for substance: {}", substanceId);

        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Validate CAS and EINECS numbers before processing
        sharedReferenceDataService.validateCasNumbersForSubmission(request.casNumbers());
        sharedReferenceDataService.validateEinecsNumbersForSubmission(request.einecsNumbers());

        // Create the identifier
        SubstanceIdentifier identifier =
                SubstanceIdentifier.builder().substance(substance).source(request.source()).build();

        // Process CAS numbers
        if (request.casNumbers() != null && !request.casNumbers().isEmpty()) {
            for (String casValue : request.casNumbers()) {
                // Normalize to uppercase before storing
                String normalized = casValue != null ? casValue.trim().toUpperCase() : "";
                CasNumber casNumber = findOrCreateCasNumber(normalized);
                identifier.addCasNumber(casNumber);
            }
        }

        // Process EINECS numbers
        if (request.einecsNumbers() != null && !request.einecsNumbers().isEmpty()) {
            for (String einecsValue : request.einecsNumbers()) {
                // Normalize to uppercase before storing
                String normalized = einecsValue != null ? einecsValue.trim().toUpperCase() : "";
                EinecsNumber einecsNumber = findOrCreateEinecsNumber(normalized);
                identifier.addEinecsNumber(einecsNumber);
            }
        }

        // Flush reference data creates to ensure CAS/EINECS numbers are persisted before
        // adding them to the identifier. This prevents Hibernate from losing the relationship
        // mappings when inserting the junction table records.
        casNumberRepository.flush();
        einecsNumberRepository.flush();

        // Validate that at least one identifier exists
        if (!identifier.hasIdentifiers()) {
            throw new BusinessRuleException("exception.identifier.at.least.one");
        }

        SubstanceIdentifier saved = identifierRepository.save(identifier);
        log.debug("Created identifier: {}", saved.getId());

        return SubstanceIdentifierMapper.toResponse(saved);
    }

    /**
     * Find all identifiers for a substance.
     *
     * @param substanceId the substance ID
     * @return list of identifier responses
     */
    @Transactional(readOnly = true)
    public List<SubstanceIdentifierResponse> findAllBySubstanceId(UUID substanceId) {
        log.debug("Finding all identifiers for substance: {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        List<SubstanceIdentifier> identifiers = identifierRepository.findBySubstanceId(substanceId);
        return identifiers.stream().map(SubstanceIdentifierMapper::toResponse).collect(Collectors.toList());
    }

    /**
     * Find a specific identifier by ID.
     *
     * @param substanceId the substance ID
     * @param identifierId the identifier ID
     * @return the identifier response
     */
    @Transactional(readOnly = true)
    public SubstanceIdentifierResponse findById(UUID substanceId, UUID identifierId) {
        log.debug("Finding identifier: {} for substance: {}", identifierId, substanceId);

        SubstanceIdentifier identifier = identifierRepository.findById(identifierId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.identifier.not.found", identifierId));

        // Verify the identifier belongs to the specified substance
        if (!identifier.getSubstance().getId().equals(substanceId)) {
            throw new ResourceNotFoundException("exception.identifier.not.found.for.substance", identifierId,
                    substanceId);
        }

        return SubstanceIdentifierMapper.toResponse(identifier);
    }

    /**
     * Update an existing identifier.
     *
     * @param substanceId the substance ID
     * @param identifierId the identifier ID
     * @param request the update request
     * @return the updated identifier response
     */
    public SubstanceIdentifierResponse update(UUID substanceId, UUID identifierId, SubstanceIdentifierRequest request) {
        log.info("Updating identifier: {} for substance: {}", identifierId, substanceId);

        SubstanceIdentifier identifier = identifierRepository.findById(identifierId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.identifier.not.found", identifierId));

        // Verify the identifier belongs to the specified substance
        if (!identifier.getSubstance().getId().equals(substanceId)) {
            throw new ResourceNotFoundException("exception.identifier.not.found.for.substance", identifierId,
                    substanceId);
        }

        // Validate CAS and EINECS numbers before processing
        sharedReferenceDataService.validateCasNumbersForSubmission(request.casNumbers());
        sharedReferenceDataService.validateEinecsNumbersForSubmission(request.einecsNumbers());

        // Update source
        identifier.setSource(request.source());

        // Clear existing associations
        identifier.getCasNumbers().clear();
        identifier.getEinecsNumbers().clear();

        // Flush to database immediately to ensure deletions are executed before re-inserting
        // This prevents unique constraint violations when re-adding the same values
        identifierRepository.flush();

        // Process new CAS numbers
        if (request.casNumbers() != null && !request.casNumbers().isEmpty()) {
            for (String casValue : request.casNumbers()) {
                // Normalize to uppercase before storing
                String normalized = casValue != null ? casValue.trim().toUpperCase() : "";
                CasNumber casNumber = findOrCreateCasNumber(normalized);
                identifier.addCasNumber(casNumber);
            }
        }

        // Process new EINECS numbers
        if (request.einecsNumbers() != null && !request.einecsNumbers().isEmpty()) {
            for (String einecsValue : request.einecsNumbers()) {
                // Normalize to uppercase before storing
                String normalized = einecsValue != null ? einecsValue.trim().toUpperCase() : "";
                EinecsNumber einecsNumber = findOrCreateEinecsNumber(normalized);
                identifier.addEinecsNumber(einecsNumber);
            }
        }

        // Validate that at least one identifier exists
        if (!identifier.hasIdentifiers()) {
            throw new BusinessRuleException("exception.identifier.at.least.one");
        }

        SubstanceIdentifier saved = identifierRepository.save(identifier);
        log.debug("Updated identifier: {}", saved.getId());

        return SubstanceIdentifierMapper.toResponse(saved);
    }

    /**
     * Delete a specific identifier.
     *
     * @param substanceId the substance ID
     * @param identifierId the identifier ID
     */
    public void delete(UUID substanceId, UUID identifierId) {
        log.info("Deleting identifier: {} for substance: {}", identifierId, substanceId);

        SubstanceIdentifier identifier = identifierRepository.findById(identifierId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.identifier.not.found", identifierId));

        // Verify the identifier belongs to the specified substance
        if (!identifier.getSubstance().getId().equals(substanceId)) {
            throw new ResourceNotFoundException("exception.identifier.not.found.for.substance", identifierId,
                    substanceId);
        }

        identifierRepository.delete(identifier);
        log.debug("Deleted identifier: {}", identifierId);
    }

    /**
     * Delete all identifiers for a substance.
     *
     * @param substanceId the substance ID
     */
    public void deleteAllForSubstance(UUID substanceId) {
        log.info("Deleting all identifiers for substance: {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        identifierRepository.deleteBySubstanceId(substanceId);
        log.debug("Deleted all identifiers for substance: {}", substanceId);
    }

    /**
     * Find or create a CAS number.
     *
     * @param value the CAS number value
     * @return the CAS number entity
     */
    private CasNumber findOrCreateCasNumber(String value) {
        return casNumberRepository.findByValue(value).orElseGet(() -> {
            CasNumber casNumber = CasNumber.builder().value(value).build();
            return casNumberRepository.save(casNumber);
        });
    }

    /**
     * Find or create an EINECS number.
     *
     * @param value the EINECS number value
     * @return the EINECS number entity
     */
    private EinecsNumber findOrCreateEinecsNumber(String value) {
        return einecsNumberRepository.findByValue(value).orElseGet(() -> {
            EinecsNumber einecsNumber = EinecsNumber.builder().value(value).build();
            return einecsNumberRepository.save(einecsNumber);
        });
    }
}
