package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceApplicationAndUseResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.service.referencedata.SubstanceReferenceDataService;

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
import java.util.UUID;

/**
 * REST Controller for substance-specific reference data used in regulatory restrictions.
 *
 * <p>
 * Provides endpoints for restriction types and substance applications and uses. For shared reference data (countries,
 * languages), see SharedReferenceDataController. Reference data should be cached on the frontend for performance.
 * </p>
 *
 * <p>
 * Base path: /v1/reference-data/substances
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/substances")
@RequiredArgsConstructor
@Slf4j
public class SubstanceReferenceDataController {
    private final SubstanceReferenceDataService substanceReferenceDataService;

    /**
     * Retrieves all restriction types.
     *
     * <p>
     * GET /v1/reference-data/substances/restriction-types
     * </p>
     *
     * <p>
     * Returns the enum values: LISTED, UNLISTED, REGULATED, FORBIDDEN, AUTHORIZED
     * </p>
     *
     * @return 200 OK with list of restriction type names
     */
    @GetMapping("/restriction-types")
    public ResponseEntity<List<String>> getRestrictionTypes() {
        log.debug("GET /v1/reference-data/substances/restriction-types");
        return ResponseEntity.ok(substanceReferenceDataService.getRestrictionTypes());
    }

    /**
     * Retrieves all substanceApplicationsAndUses/uses with optional filters.
     *
     * <p>
     * GET /v1/reference-data/applications-and-uses
     *
     * <p>
     * Query parameters: - search: Optional search term for filtering substanceApplicationsAndUses by name
     * (case-insensitive) - category: Optional category filter (PRODUCT_FORM, TARGET_AREA, AGE_GROUP, OTHER)
     *
     * @param search optional search term
     * @param category optional category filter
     * @return 200 OK with list of application responses
     */
    @GetMapping("/applications-and-uses")
    public ResponseEntity<List<SubstanceApplicationAndUseResponse>> getApplicationsAndUses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SubstanceApplicationAndUseCategory category) {
        log.debug("GET /v1/reference-data/substances/applications-and-uses - Search: {}, Category: {}", search,
                category);
        return ResponseEntity.ok(substanceReferenceDataService
                .getSubstanceApplicationsAndUses(Optional.ofNullable(search), Optional.ofNullable(category)));
    }

    // =====================================
    // SubstanceApplicationAndUse CRUD Endpoints
    // =====================================

    /**
     * Creates a new substance application and use.
     *
     * <p>
     * POST /v1/reference-data/substances/applications-and-uses
     *
     * @param request the creation request with validation
     * @return 201 Created with application response and Location header
     */
    @PostMapping("/applications-and-uses")
    public ResponseEntity<SubstanceApplicationAndUseResponse> createSubstanceApplicationAndUse(
            @Valid @RequestBody CreateSubstanceApplicationAndUseRequest request) {
        log.info("POST /v1/reference-data/substances/applications-and-uses - Creating application: {}", request.name());
        SubstanceApplicationAndUseResponse response =
                substanceReferenceDataService.createSubstanceApplicationAndUse(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a substance application and use by ID.
     *
     * <p>
     * GET /v1/reference-data/substances/applications-and-uses/{id}
     *
     * @param id the application ID
     * @return 200 OK with application response
     */
    @GetMapping("/applications-and-uses/{id}")
    public ResponseEntity<SubstanceApplicationAndUseResponse> getSubstanceApplicationAndUseById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/substances/applications-and-uses/{} - Retrieving application", id);
        return ResponseEntity.ok(substanceReferenceDataService.findSubstanceApplicationAndUseById(id));
    }

    /**
     * Retrieves a substance application and use by exact name.
     *
     * <p>
     * GET /v1/reference-data/substances/applications-and-uses/name/{name}
     *
     * @param name the application name
     * @return 200 OK with application response
     */
    @GetMapping("/applications-and-uses/name/{name}")
    public ResponseEntity<SubstanceApplicationAndUseResponse> getSubstanceApplicationAndUseByName(
            @PathVariable String name) {
        log.debug("GET /v1/reference-data/substances/applications-and-uses/name/{} - Retrieving application by name",
                name);
        return ResponseEntity.ok(substanceReferenceDataService.findSubstanceApplicationAndUseByName(name));
    }

    /**
     * Updates an existing substance application and use.
     *
     * <p>
     * PUT /v1/reference-data/substances/applications-and-uses/{id}
     *
     * @param id the application ID
     * @param request the update request with optional fields
     * @return 200 OK with updated application response
     */
    @PutMapping("/applications-and-uses/{id}")
    public ResponseEntity<SubstanceApplicationAndUseResponse> updateSubstanceApplicationAndUse(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceApplicationAndUseRequest request) {
        log.info("PUT /v1/reference-data/substances/applications-and-uses/{} - Updating application", id);
        return ResponseEntity.ok(substanceReferenceDataService.updateSubstanceApplicationAndUse(id, request));
    }

    /**
     * Deletes a substance application and use by ID.
     *
     * <p>
     * DELETE /v1/reference-data/substances/applications-and-uses/{id}
     *
     * <p>
     * Business rule: Cannot delete application if it is referenced by any substance restrictions.
     *
     * @param id the application ID
     * @return 204 No Content
     */
    @DeleteMapping("/applications-and-uses/{id}")
    public ResponseEntity<Void> deleteSubstanceApplicationAndUse(@PathVariable UUID id) {
        log.info("DELETE /v1/reference-data/substances/applications-and-uses/{} - Deleting application", id);
        substanceReferenceDataService.deleteSubstanceApplicationAndUse(id);
        return ResponseEntity.noContent().build();
    }
}
