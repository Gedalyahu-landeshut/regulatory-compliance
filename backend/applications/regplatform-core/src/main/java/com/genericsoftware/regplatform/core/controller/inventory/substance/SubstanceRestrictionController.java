package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CopySubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CopySubstanceRestrictionsRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CreateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionSearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.UpdateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.ValidateDuplicateSubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceRestrictionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/**
 * REST Controller for managing regulatory restrictions on substances.
 *
 * <p>
 * Provides endpoints for CRUD operations, validation, and search on restrictions. All endpoints require authentication
 * and proper authorization.
 *
 * <p>
 * Base path: /v1/substances/{substanceId}/restrictions
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/restrictions")
@RequiredArgsConstructor
@Slf4j
public class SubstanceRestrictionController {
    private final SubstanceRestrictionService substanceRestrictionService;

    /**
     * Creates a new regulatory restriction for a substance.
     *
     * <p>
     * POST /v1/substances/{substanceId}/restrictions
     *
     * @param substanceId the substance ID
     * @param request the creation request
     * @return 201 Created with restriction response and Location header
     */
    @PostMapping
    public ResponseEntity<SubstanceRestrictionResponse> create(@PathVariable UUID substanceId,
            @Valid @RequestBody CreateSubstanceRestrictionRequest request) {
        log.info("POST /v1/substances/{}/restrictions - Creating restriction", substanceId);
        SubstanceRestrictionResponse response = substanceRestrictionService.create(substanceId, request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a specific regulatory restriction.
     *
     * <p>
     * GET /v1/substances/{substanceId}/restrictions/{restrictionId}
     *
     * @param substanceId the substance ID
     * @param restrictionId the restriction ID
     * @return 200 OK with restriction response
     */
    @GetMapping("/{restrictionId}")
    public ResponseEntity<SubstanceRestrictionResponse> findById(@PathVariable UUID substanceId,
            @PathVariable UUID restrictionId) {
        log.debug("GET /v1/substances/{}/restrictions/{} - Retrieving restriction", substanceId, restrictionId);
        return ResponseEntity.ok(substanceRestrictionService.findById(substanceId, restrictionId));
    }

    /**
     * Lists all regulatory restrictions for a substance with pagination and filtering.
     *
     * <p>
     * GET /v1/substances/{substanceId}/restrictions
     *
     * <p>
     * Query parameters: - country: Filter by country code - substanceRestrictionType: Filter by restriction type -
     * page: Page number (0-indexed, default 0) - size: Page size (1-100, default 20) - sort: Sort specification
     * (default: createdDate,desc)
     *
     * @param substanceId the substance ID
     * @param country optional country code filter
     * @param substanceRestrictionType optional restriction type filter
     * @param pageable pagination and sorting information
     * @return 200 OK with page of restriction responses
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceRestrictionResponse>> findAll(@PathVariable UUID substanceId,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) SubstanceRestrictionType substanceRestrictionType,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.debug("GET /v1/substances/{}/restrictions - Pagination: {}", substanceId, pageable);

        if (country != null || substanceRestrictionType != null) {
            SubstanceRestrictionSearchCriteria criteria = new SubstanceRestrictionSearchCriteria(
                    country != null ? Optional.of(country) : Optional.empty(),
                    substanceRestrictionType != null ? Optional.of(substanceRestrictionType) : Optional.empty());
            return ResponseEntity.ok(substanceRestrictionService.search(criteria, pageable));
        }

        return ResponseEntity.ok(substanceRestrictionService.findAllBySubstance(substanceId, pageable));
    }

    /**
     * Updates an existing regulatory restriction.
     *
     * <p>
     * PUT /v1/substances/{substanceId}/restrictions/{restrictionId}
     *
     * <p>
     * Supports partial updates. Only provided fields will be modified.
     *
     * @param substanceId the substance ID
     * @param restrictionId the restriction ID
     * @param request the update request
     * @return 200 OK with updated restriction response
     */
    @PutMapping("/{restrictionId}")
    public ResponseEntity<SubstanceRestrictionResponse> update(@PathVariable UUID substanceId,
            @PathVariable UUID restrictionId, @Valid @RequestBody UpdateSubstanceRestrictionRequest request) {
        log.info("PUT /v1/substances/{}/restrictions/{} - Updating restriction", substanceId, restrictionId);
        return ResponseEntity.ok(substanceRestrictionService.update(substanceId, restrictionId, request));
    }

    /**
     * Deletes a regulatory restriction.
     *
     * <p>
     * DELETE /v1/substances/{substanceId}/restrictions/{restrictionId}
     *
     * @param substanceId the substance ID
     * @param restrictionId the restriction ID
     * @return 204 No Content
     */
    @DeleteMapping("/{restrictionId}")
    public ResponseEntity<Void> delete(@PathVariable UUID substanceId, @PathVariable UUID restrictionId) {
        log.info("DELETE /v1/substances/{}/restrictions/{} - Deleting restriction", substanceId, restrictionId);
        substanceRestrictionService.delete(substanceId, restrictionId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Validates if a restriction would be a duplicate.
     *
     * <p>
     * POST /v1/substances/{substanceId}/restrictions/validate-duplicate
     *
     * <p>
     * Pre-validation endpoint for UI to check before creating or updating.
     *
     * @param substanceId the substance ID
     * @param request the restriction data to validate
     * @return 200 OK with validation response
     */
    @PostMapping("/validate-duplicate")
    public ResponseEntity<ValidateDuplicateSubstanceRestrictionResponse> validateDuplicate(
            @PathVariable UUID substanceId, @Valid @RequestBody CreateSubstanceRestrictionRequest request) {
        log.debug("POST /v1/substances/{}/restrictions/validate-duplicate", substanceId);
        return ResponseEntity.ok(substanceRestrictionService.validateDuplicate(substanceId, request));
    }

    /**
     * Copies restrictions from source substance to multiple target substances.
     *
     * <p>
     * POST /v1/substances/{substanceId}/restrictions/copy
     *
     * <p>
     * Performs bulk copy operation with fail-fast behavior. All fields from source restrictions are copied as-is.
     * Duplicate detection is performed per target substance. If any error occurs (duplicate, not found, etc.), the
     * operation stops immediately and throws an exception.
     *
     * <p>
     * Example: Copying 2 restrictions to 5 target substances = 10 new restrictions created (if all succeed).
     *
     * @param substanceId the source substance ID to copy restrictions from
     * @param request the copy request with source restriction IDs and target substance IDs
     * @return 200 OK with list of created restriction IDs (if all succeed)
     * @throws com.genericsoftware.regplatform.core.exception.DuplicateResourceException if duplicate detected
     * @throws com.genericsoftware.regplatform.core.exception.ResourceNotFoundException if resource not found
     */
    @PostMapping("/copy")
    public ResponseEntity<CopySubstanceRestrictionResponse> copy(@PathVariable UUID substanceId,
            @Valid @RequestBody CopySubstanceRestrictionsRequest request) {
        log.info("POST /v1/substances/{}/restrictions/copy - Copying {} restrictions from substance {} to {} targets",
                substanceId, request.sourceRestrictionIds().size(), substanceId, request.targetSubstanceIds().size());

        CopySubstanceRestrictionResponse response = substanceRestrictionService.copy(substanceId, request);

        log.info("Copy operation completed successfully: {} restrictions created",
                response.createdRestrictionIds().size());

        return ResponseEntity.ok(response);
    }
}
