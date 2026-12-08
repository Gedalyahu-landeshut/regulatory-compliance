package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CopySubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CopySubstanceRestrictionsRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CreateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.DuplicateRestrictionDetail;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionSearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.UpdateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.ValidateDuplicateSubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.exception.DuplicateSubstanceRestrictionException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.SubstanceRestrictionMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.specification.RegulatoryRestrictionSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing regulatory restrictions on substances.
 *
 * <p>
 * Provides CRUD operations, duplicate detection, bulk copy functionality, and search capabilities for regulatory
 * restrictions. All modifications are tracked via audit fields.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceRestrictionService {

    private final SubstanceRestrictionRepository substanceRestrictionRepository;
    private final SubstanceRepository substanceRepository;
    private final CountryRepository countryRepository;
    private final SubstanceApplicationAndUseRepository substanceApplicationAndUseRepository;

    /**
     * Creates a new regulatory restriction for a substance.
     *
     * <p>
     * Validates that substance, country, and substanceApplicationsAndUses exist. Checks for duplicates before creating.
     * Throws DuplicateResourceException if identical restriction exists.
     *
     * @param substanceId the substance ID
     * @param request the creation request
     * @return the created restriction response
     * @throws ResourceNotFoundException if substance, country, or substanceApplicationsAndUses not found
     * @throws DuplicateSubstanceRestrictionException if identical restriction already exists
     */
    public SubstanceRestrictionResponse create(UUID substanceId, CreateSubstanceRestrictionRequest request) {
        log.info("Creating restriction for substance: {}, country: {}, type: {}", substanceId, request.countryCode(),
                request.substanceRestrictionType());

        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException(Map.of("id", substanceId, "type", "substance")));

        Country country = countryRepository.findByCode(request.countryCode()).orElseThrow(
                () -> new ResourceNotFoundException(Map.of("id", request.countryCode(), "type", "country")));

        List<SubstanceApplicationAndUse> substanceApplicationsAndUses = resolveApplications(request.applicationIds());

        // Build temporary restriction for duplicate check
        SubstanceRestriction tempRestriction = SubstanceRestriction.builder()
                .maximumPercentage(request.maximumPercentage()).observations(request.observations())
                .internalComment(request.internalComment()).labelingRequirements(request.labelingRequirements())
                .regulatoryReference(request.regulatoryReference()).dateOfRevision(request.dateOfRevision())
                .source(request.source()).regulatoryCategory(request.regulatoryCategory())
                .safetyConcern(request.safetyConcern()).initialListingDate(request.initialListingDate())
                .allowedUntil(request.allowedUntil()).build();

        List<DuplicateRestrictionDetail> duplicates = checkForDuplicates(substanceId, request.countryCode(),
                request.substanceRestrictionType().name(), substanceApplicationsAndUses, null, tempRestriction);

        if (!duplicates.isEmpty()) {
            log.warn("Duplicate restriction(s) found: {}", duplicates.size());
            throw new DuplicateSubstanceRestrictionException("exception.duplicate.restriction", duplicates,
                    duplicates.size());
        }

        SubstanceRestriction entity =
                SubstanceRestrictionMapper.toEntity(request, substance, country, substanceApplicationsAndUses);
        SubstanceRestriction saved = substanceRestrictionRepository.save(entity);

        log.debug("Restriction created with ID: {}", saved.getId());
        return SubstanceRestrictionMapper.toResponse(saved);
    }

    /**
     * Finds a restriction by ID and verifies it belongs to the specified substance.
     *
     * @param substanceId the substance ID
     * @param restrictionId the restriction ID
     * @return the restriction response
     * @throws ResourceNotFoundException if restriction not found or doesn't belong to substance
     */
    @Transactional(readOnly = true)
    public SubstanceRestrictionResponse findById(UUID substanceId, UUID restrictionId) {
        log.debug("Finding restriction: {} for substance: {}", restrictionId, substanceId);

        SubstanceRestriction restriction = substanceRestrictionRepository
                .findByIdAndSubstanceId(restrictionId, substanceId).orElseThrow(() -> new ResourceNotFoundException(
                        Map.of("id", restrictionId, "secondaryId", substanceId, "type", "restriction")));

        return SubstanceRestrictionMapper.toResponse(restriction);
    }

    /**
     * Finds all restrictions for a substance with pagination.
     *
     * @param substanceId the substance ID
     * @param pageable pagination information
     * @return page of restriction responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceRestrictionResponse> findAllBySubstance(UUID substanceId, Pageable pageable) {
        log.debug("Finding restrictions for substance: {}, page: {}", substanceId, pageable);

        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException(Map.of("id", substanceId, "type", "substance"));
        }

        Page<SubstanceRestriction> restrictions =
                substanceRestrictionRepository.findBySubstanceId(substanceId, pageable);
        return restrictions.map(SubstanceRestrictionMapper::toResponse);
    }

    /**
     * Searches restrictions with dynamic filters.
     *
     * @param criteria search criteria
     * @param pageable pagination information
     * @return page of matching restriction responses
     */
    @Transactional(readOnly = true)
    public Page<SubstanceRestrictionResponse> search(SubstanceRestrictionSearchCriteria criteria, Pageable pageable) {
        log.debug("Searching restrictions with criteria: {}", criteria);

        Page<SubstanceRestriction> restrictions = substanceRestrictionRepository
                .findAll(RegulatoryRestrictionSpecification.bySearchCriteria(criteria), pageable);

        return restrictions.map(SubstanceRestrictionMapper::toResponse);
    }

    /**
     * Updates an existing regulatory restriction.
     *
     * <p>
     * Supports partial updates via Optional fields. Validates that restriction belongs to substance. Checks for
     * duplicates after update.
     *
     * @param substanceId the substance ID
     * @param restrictionId the restriction ID
     * @param request the update request
     * @return the updated restriction response
     * @throws ResourceNotFoundException if restriction not found or doesn't belong to substance
     * @throws DuplicateSubstanceRestrictionException if update would create a duplicate
     */
    public SubstanceRestrictionResponse update(UUID substanceId, UUID restrictionId,
            UpdateSubstanceRestrictionRequest request) {
        log.info("Updating restriction: {} for substance: {}", restrictionId, substanceId);

        SubstanceRestriction restriction = substanceRestrictionRepository
                .findByIdAndSubstanceId(restrictionId, substanceId).orElseThrow(() -> new ResourceNotFoundException(
                        Map.of("id", restrictionId, "secondaryId", substanceId, "type", "restriction")));

        Country country = null;
        if (request.countryCode().isPresent()) {
            country = countryRepository.findByCode(request.countryCode().get()).orElseThrow(
                    () -> new ResourceNotFoundException(Map.of("id", request.countryCode().get(), "type", "country")));
        }

        List<SubstanceApplicationAndUse> substanceApplicationsAndUses = null;
        if (request.applicationIds().isPresent()) {
            substanceApplicationsAndUses = resolveApplications(request.applicationIds().get());
        }

        String finalCountryCode = request.countryCode().orElse(restriction.getCountry().getCode());
        String finalRestrictionType = request.substanceRestrictionType().map(Enum::name)
                .orElse(restriction.getSubstanceRestrictionType().name());
        List<SubstanceApplicationAndUse> finalSubstanceApplicationsAndUses =
                substanceApplicationsAndUses != null ? substanceApplicationsAndUses
                        : restriction.getSubstanceApplicationsAndUses();

        // Build temporary restriction with final values for duplicate check
        SubstanceRestriction tempRestriction = SubstanceRestriction.builder()
                .maximumPercentage(request.maximumPercentage().orElse(restriction.getMaximumPercentage()))
                .observations(request.observations().orElse(restriction.getObservations()))
                .internalComment(request.internalComment().orElse(restriction.getInternalComment()))
                .labelingRequirements(request.labelingRequirements().orElse(restriction.getLabelingRequirements()))
                .regulatoryReference(request.regulatoryReference().orElse(restriction.getRegulatoryReference()))
                .dateOfRevision(request.dateOfRevision().orElse(restriction.getDateOfRevision()))
                .source(request.source().orElse(restriction.getSource()))
                .regulatoryCategory(request.regulatoryCategory().orElse(restriction.getRegulatoryCategory()))
                .safetyConcern(request.safetyConcern().orElse(restriction.getSafetyConcern()))
                .initialListingDate(request.initialListingDate().orElse(restriction.getInitialListingDate()))
                .allowedUntil(request.allowedUntil().orElse(restriction.getAllowedUntil())).build();

        List<DuplicateRestrictionDetail> duplicates = checkForDuplicates(substanceId, finalCountryCode,
                finalRestrictionType, finalSubstanceApplicationsAndUses, restrictionId, tempRestriction);

        if (!duplicates.isEmpty()) {
            log.warn("Duplicate restriction(s) found during update: {}", duplicates.size());
            throw new DuplicateSubstanceRestrictionException("exception.duplicate.restriction", duplicates,
                    duplicates.size());
        }

        SubstanceRestriction updated =
                SubstanceRestrictionMapper.updateEntity(restriction, request, country, substanceApplicationsAndUses);
        SubstanceRestriction saved = substanceRestrictionRepository.save(updated);

        log.debug("Restriction updated: {}", saved.getId());
        return SubstanceRestrictionMapper.toResponse(saved);
    }

    /**
     * Deletes a regulatory restriction.
     *
     * @param substanceId the substance ID
     * @param restrictionId the restriction ID
     * @throws ResourceNotFoundException if restriction not found or doesn't belong to substance
     */
    public void delete(UUID substanceId, UUID restrictionId) {
        log.info("Deleting restriction: {} for substance: {}", restrictionId, substanceId);

        if (!substanceRestrictionRepository.existsByIdAndSubstanceId(restrictionId, substanceId)) {
            throw new ResourceNotFoundException(
                    Map.of("id", restrictionId, "secondaryId", substanceId, "type", "restriction"));
        }

        substanceRestrictionRepository.deleteById(restrictionId);
        log.debug("Restriction deleted: {}", restrictionId);
    }

    /**
     * Validates if a restriction would be a duplicate.
     *
     * <p>
     * Pre-validation endpoint for UI to check before creating/updating. Returns HTTP 200 with success response if no
     * duplicate exists. Throws DuplicateResourceException (HTTP 409) if duplicate detected.
     *
     * @param substanceId the substance ID
     * @param request the restriction data to validate
     * @return validation response indicating no duplicate found
     * @throws DuplicateResourceException if duplicate restriction exists
     */
    @Transactional(readOnly = true)
    public ValidateDuplicateSubstanceRestrictionResponse validateDuplicate(UUID substanceId,
            CreateSubstanceRestrictionRequest request) {
        log.debug("Validating duplicate for substance: {}, country: {}", substanceId, request.countryCode());

        List<SubstanceApplicationAndUse> substanceApplicationsAndUses =
                request.applicationIds() != null ? resolveApplications(request.applicationIds())
                        : Collections.emptyList();

        // Build temporary restriction for duplicate check
        SubstanceRestriction tempRestriction = SubstanceRestriction.builder()
                .maximumPercentage(request.maximumPercentage()).observations(request.observations())
                .internalComment(request.internalComment()).labelingRequirements(request.labelingRequirements())
                .regulatoryReference(request.regulatoryReference()).dateOfRevision(request.dateOfRevision())
                .source(request.source()).regulatoryCategory(request.regulatoryCategory())
                .safetyConcern(request.safetyConcern()).initialListingDate(request.initialListingDate())
                .allowedUntil(request.allowedUntil()).build();

        List<DuplicateRestrictionDetail> duplicates = checkForDuplicates(substanceId, request.countryCode(),
                request.substanceRestrictionType().name(), substanceApplicationsAndUses, null, tempRestriction);

        if (!duplicates.isEmpty()) {
            log.debug("Found {} duplicate restriction(s)", duplicates.size());
            return new ValidateDuplicateSubstanceRestrictionResponse(true, duplicates,
                    "Found " + duplicates.size() + " duplicate restriction(s)");
        }

        return new ValidateDuplicateSubstanceRestrictionResponse(false, Collections.emptyList(), "No duplicate found");
    }

    /**
     * Copies restrictions from source substance to multiple target substances.
     *
     * <p>
     * Performs bulk copy with fail-fast behavior. For each source restriction × target substance, creates a new
     * restriction. Operation stops immediately if any error occurs (duplicate, not found, etc.) and throws the
     * exception.
     *
     * @param sourceSubstanceId the substance ID to copy restrictions from (provided via URL path)
     * @param request the copy request with source restrictions and target substance IDs
     * @return copy response with list of created restriction IDs
     * @throws ResourceNotFoundException if source substance, source restrictions, or target substance not found
     * @throws DuplicateSubstanceRestrictionException if any restriction would be duplicate in target substance
     */
    public CopySubstanceRestrictionResponse copy(UUID sourceSubstanceId, CopySubstanceRestrictionsRequest request) {
        log.info("Copying {} restrictions from substance {} to {} target substances",
                request.sourceRestrictionIds().size(), sourceSubstanceId, request.targetSubstanceIds().size());

        // Validate source substance exists
        if (!substanceRepository.existsById(sourceSubstanceId)) {
            throw new ResourceNotFoundException(Map.of("id", sourceSubstanceId, "type", "source.substance"));
        }

        // Load all source restrictions
        List<SubstanceRestriction> sourceRestrictions = request.sourceRestrictionIds().stream()
                .map(id -> substanceRestrictionRepository.findByIdAndSubstanceId(id, sourceSubstanceId).orElseThrow(
                        () -> new ResourceNotFoundException(Map.of("id", id, "type", "source.restriction"))))
                .toList();

        // Load all target substances in one query for better performance
        List<Substance> targetSubstances = substanceRepository.findAllById(request.targetSubstanceIds());

        // Validate all target substances exist
        if (targetSubstances.size() != request.targetSubstanceIds().size()) {
            Set<UUID> foundIds = targetSubstances.stream().map(Substance::getId).collect(Collectors.toSet());
            List<UUID> missingIds = request.targetSubstanceIds().stream().filter(id -> !foundIds.contains(id)).toList();

            throw new ResourceNotFoundException(Map.of("ids", missingIds.toString(), "type", "target.substance"));
        }

        // Copy restrictions to each target substance
        List<SubstanceRestriction> newRestrictions = new ArrayList<>();

        for (Substance targetSubstance : targetSubstances) {
            for (SubstanceRestriction sourceRestriction : sourceRestrictions) {
                // Check for duplicates - throws DuplicateResourceException if found
                List<DuplicateRestrictionDetail> duplicates =
                        checkForDuplicates(targetSubstance.getId(), sourceRestriction.getCountry().getCode(),
                                sourceRestriction.getSubstanceRestrictionType().name(),
                                sourceRestriction.getSubstanceApplicationsAndUses(), null, sourceRestriction);

                if (!duplicates.isEmpty()) {
                    log.warn("Duplicate restriction(s) found during copy to target substance {}: {}",
                            targetSubstance.getId(), duplicates.size());
                    throw new DuplicateSubstanceRestrictionException("exception.duplicate.restriction", duplicates,
                            duplicates.size());
                }

                // Create new restriction for target substance
                SubstanceRestriction newRestriction = SubstanceRestriction.builder().substance(targetSubstance)
                        .country(sourceRestriction.getCountry())
                        .substanceRestrictionType(sourceRestriction.getSubstanceRestrictionType())
                        .maximumPercentage(sourceRestriction.getMaximumPercentage())
                        .substanceApplicationsAndUses(
                                new ArrayList<>(sourceRestriction.getSubstanceApplicationsAndUses()))
                        .observations(sourceRestriction.getObservations())
                        .internalComment(sourceRestriction.getInternalComment())
                        .labelingRequirements(sourceRestriction.getLabelingRequirements())
                        .regulatoryReference(sourceRestriction.getRegulatoryReference())
                        .dateOfRevision(sourceRestriction.getDateOfRevision()).source(sourceRestriction.getSource())
                        .regulatoryCategory(sourceRestriction.getRegulatoryCategory())
                        .safetyConcern(sourceRestriction.getSafetyConcern())
                        .initialListingDate(sourceRestriction.getInitialListingDate())
                        .allowedUntil(sourceRestriction.getAllowedUntil()).build();

                newRestrictions.add(newRestriction);
            }
        }

        // Bulk save all restrictions for better performance
        List<SubstanceRestriction> savedRestrictions = substanceRestrictionRepository.saveAll(newRestrictions);
        List<UUID> createdRestrictionIds =
                savedRestrictions.stream().map(SubstanceRestriction::getId).collect(Collectors.toList());

        log.info("Copy completed successfully: {} restrictions created", createdRestrictionIds.size());
        return new CopySubstanceRestrictionResponse(createdRestrictionIds);
    }

    /**
     * Resolves application IDs to SubstanceApplicationAndUse entities.
     *
     * @param applicationIds list of application IDs
     * @return list of SubstanceApplicationAndUse entities
     * @throws ResourceNotFoundException if any application ID is not found
     */
    private List<SubstanceApplicationAndUse> resolveApplications(List<UUID> applicationIds) {
        if (applicationIds == null || applicationIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<SubstanceApplicationAndUse> substanceApplicationsAndUses =
                substanceApplicationAndUseRepository.findAllById(applicationIds);

        if (substanceApplicationsAndUses.size() != applicationIds.size()) {
            Set<UUID> foundIds = substanceApplicationsAndUses.stream().map(SubstanceApplicationAndUse::getId)
                    .collect(Collectors.toSet());
            List<UUID> missingIds = applicationIds.stream().filter(id -> !foundIds.contains(id)).toList();

            throw new ResourceNotFoundException(Map.of("ids", missingIds.toString()));
        }

        return substanceApplicationsAndUses;
    }

    /**
     * Checks for duplicate restrictions and returns ALL duplicates found.
     *
     * <p>
     * A restriction is considered duplicate if it has identical values for ALL fields except audit columns (id,
     * createdDate, modifiedDate, createdBy, modifiedBy). This includes substance, country, restriction type, all
     * optional fields, and substanceApplicationsAndUses (order-independent comparison).
     *
     * @param substanceId the substance ID
     * @param countryCode the country code
     * @param restrictionType the restriction type
     * @param substanceApplicationsAndUses the list of substanceApplicationsAndUses
     * @param excludeId optional ID to exclude (for update operations)
     * @param sourceRestriction the source restriction to compare against
     * @return list of all duplicate restriction details (empty if no duplicates)
     */
    private List<DuplicateRestrictionDetail> checkForDuplicates(UUID substanceId, String countryCode,
            String restrictionType, List<SubstanceApplicationAndUse> substanceApplicationsAndUses, UUID excludeId,
            SubstanceRestriction sourceRestriction) {
        // Find ALL potential duplicates via repository
        List<SubstanceRestriction> potentialDuplicates =
                substanceRestrictionRepository.findAllPotentialDuplicates(substanceId, countryCode,
                        SubstanceRestrictionType.valueOf(restrictionType), sourceRestriction.getMaximumPercentage(),
                        sourceRestriction.getObservations(), sourceRestriction.getInternalComment(),
                        sourceRestriction.getLabelingRequirements(), sourceRestriction.getRegulatoryReference(),
                        sourceRestriction.getDateOfRevision(), sourceRestriction.getSource(),
                        sourceRestriction.getRegulatoryCategory(), sourceRestriction.getSafetyConcern(),
                        sourceRestriction.getInitialListingDate(), sourceRestriction.getAllowedUntil(), excludeId);

        // Filter by applicationsAndUses in Java (order-independent comparison)
        Set<UUID> newAppIds = substanceApplicationsAndUses.stream().map(SubstanceApplicationAndUse::getId)
                .collect(Collectors.toSet());

        return potentialDuplicates.stream().filter(duplicate -> {
            Set<UUID> existingAppIds = duplicate.getSubstanceApplicationsAndUses().stream()
                    .map(SubstanceApplicationAndUse::getId).collect(Collectors.toSet());
            return existingAppIds.equals(newAppIds);
        }).map(this::toDuplicateDetail).toList();
    }

    /**
     * Converts a SubstanceRestriction entity to DuplicateRestrictionDetail DTO.
     *
     * @param restriction the restriction entity
     * @return duplicate restriction detail DTO
     */
    private DuplicateRestrictionDetail toDuplicateDetail(SubstanceRestriction restriction) {
        List<UUID> applicationIds =
                restriction.getSubstanceApplicationsAndUses().stream().map(SubstanceApplicationAndUse::getId).toList();

        return new DuplicateRestrictionDetail(restriction.getId(), restriction.getSubstance().getId(),
                restriction.getCountry().getCode(), restriction.getSubstanceRestrictionType(),
                restriction.getMaximumPercentage(), applicationIds, restriction.getObservations(),
                restriction.getInternalComment(), restriction.getLabelingRequirements(),
                restriction.getRegulatoryReference(), restriction.getDateOfRevision(), restriction.getSource(),
                restriction.getRegulatoryCategory(), restriction.getSafetyConcern(),
                restriction.getInitialListingDate(), restriction.getAllowedUntil(), restriction.getCreatedDate(),
                restriction.getCreatedBy());
    }
}
