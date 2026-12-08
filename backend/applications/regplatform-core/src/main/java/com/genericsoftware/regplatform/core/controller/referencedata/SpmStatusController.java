package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.SpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateSpmStatusRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.SpmStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * REST controller for SPM (Synthetic Polymer Microparticles) Status reference data endpoints.
 *
 * <p>
 * Provides endpoints for managing SPM status records used in raw material microplastic assessment and regulatory class.
 * All endpoints require authentication via Keycloak.
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials/spm-statuses")
@RequiredArgsConstructor
public class SpmStatusController {
    private static final Logger logger = LoggerFactory.getLogger(SpmStatusController.class);

    private final SpmStatusService spmStatusService;

    /**
     * Creates a new SPM Status record.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/reference-data/raw-materials/spm-statuses
     * Content-Type: application/json
     *
     * {
     *   "statusValue": "Banned",
     *   "statusJustification": "SPM banned in EU regulations",
     *   "assessmentMethod": "Laboratory analysis per ISO 21929",
     *   "results": "No SPM detected in raw material sample"
     * }
     * </pre>
     *
     * @param request the creation request containing SPM status details
     * @return 201 Created with the created SPM status and Location header
     */
    @PostMapping
    public ResponseEntity<SpmStatusResponse> create(@Valid @RequestBody CreateSpmStatusRequest request) {
        logger.info("POST /v1/reference-data/raw-materials/spm-statuses - Creating SPM status: {}",
                request.statusValue());
        SpmStatusResponse response = spmStatusService.create(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves an SPM Status by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/spm-statuses/{id}
     * </pre>
     *
     * @param id the SPM status ID
     * @return 200 OK with the SPM status details
     */
    @GetMapping("/{id}")
    public ResponseEntity<SpmStatusResponse> findById(@PathVariable UUID id) {
        logger.debug("GET /v1/reference-data/raw-materials/spm-statuses/{} - Retrieving SPM status", id);
        return ResponseEntity.ok(spmStatusService.findById(id));
    }

    /**
     * Retrieves an SPM Status by its status value.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET / v1 / reference - data / raw - materials / spm - statuses / status - value / Banned
     * </pre>
     *
     * @param statusValue the SPM status value (e.g., "Banned", "Derogation 4A")
     * @return 200 OK with the SPM status details
     */
    @GetMapping("/status-value/{statusValue}")
    public ResponseEntity<SpmStatusResponse> findByStatusValue(@PathVariable String statusValue) {
        logger.debug("GET /v1/reference-data/raw-materials/spm-statuses/status-value/{} - Retrieving SPM status",
                statusValue);
        return ResponseEntity.ok(spmStatusService.findByStatusValue(statusValue));
    }

    /**
     * Retrieves all SPM Status records with pagination.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/spm-statuses?page=0&size=20&sort=createdDate,desc
     * GET /v1/reference-data/raw-materials/spm-statuses?search=Banned&page=0&size=20
     * </pre>
     *
     * @param search optional search term for filtering statuses by statusValue (case-insensitive)
     * @param pageable the pagination parameters
     * @return 200 OK with paginated SPM statuses
     */
    @GetMapping
    public ResponseEntity<Page<SpmStatusResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/raw-materials/spm-statuses - Search: {} Pagination: {}", search, pageable);
        return ResponseEntity.ok(spmStatusService.findAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an existing SPM Status record.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/reference-data/raw-materials/spm-statuses/{id}
     * Content-Type: application/json
     *
     * {
     *   "statusValue": "Derogation 4A",
     *   "statusJustification": "Updated regulatory status",
     *   "assessmentMethod": "Updated methodology",
     *   "results": "Updated test results"
     * }
     * </pre>
     *
     * @param id the SPM status ID to update
     * @param request the update request containing optional fields
     * @return 200 OK with the updated SPM status
     */
    @PutMapping("/{id}")
    public ResponseEntity<SpmStatusResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSpmStatusRequest request) {
        logger.info("PUT /v1/reference-data/raw-materials/spm-statuses/{} - Updating SPM status", id);
        return ResponseEntity.ok(spmStatusService.update(id, request));
    }

    /**
     * Deletes an SPM Status record by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/reference-data/raw-materials/spm-statuses/{id}
     * </pre>
     *
     * @param id the SPM status ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        logger.info("DELETE /v1/reference-data/raw-materials/spm-statuses/{} - Deleting SPM status", id);
        spmStatusService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
