package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.CreateSpecRowRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.CreateSpecVersionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecRowResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecVersionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecVersionSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.UpdateSpecRowRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSpecificationService;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for raw material specification versions and rows.
 *
 * <p>
 * Base path: {@code /v1/raw-materials/{rawMaterialId}/specification-versions}
 * </p>
 *
 * @since 4.2
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/specification-versions")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialSpecificationController {

    private final RawMaterialSpecificationService service;

    // =========================================================================
    // Version endpoints
    // =========================================================================

    /**
     * Lists all specification versions for a raw material (summaries).
     *
     * <p>
     * GET /v1/raw-materials/{rawMaterialId}/specification-versions
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with list of version summaries
     */
    @GetMapping
    public ResponseEntity<List<SpecVersionSummaryResponse>> listVersions(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/specification-versions", rawMaterialId);
        return ResponseEntity.ok(service.listVersions(rawMaterialId));
    }

    /**
     * Creates a new specification version for a raw material.
     *
     * <p>
     * POST /v1/raw-materials/{rawMaterialId}/specification-versions
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request (optional copyFromVersionId)
     * @return 201 Created with the full version response and Location header
     */
    @PostMapping
    public ResponseEntity<SpecVersionResponse> createVersion(@PathVariable UUID rawMaterialId,
            @RequestBody(required = false) CreateSpecVersionRequest request) {
        log.info("POST /v1/raw-materials/{}/specification-versions", rawMaterialId);
        SpecVersionResponse response = service.createVersion(rawMaterialId, request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a specification version with all its rows.
     *
     * <p>
     * GET /v1/raw-materials/{rawMaterialId}/specification-versions/{versionId}
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @return 200 OK with the full version response
     */
    @GetMapping("/{versionId}")
    public ResponseEntity<SpecVersionResponse> getVersion(@PathVariable UUID rawMaterialId,
            @PathVariable UUID versionId) {
        log.debug("GET /v1/raw-materials/{}/specification-versions/{}", rawMaterialId, versionId);
        return ResponseEntity.ok(service.getVersion(rawMaterialId, versionId));
    }

    /**
     * Deletes a specification version and all its rows.
     *
     * <p>
     * DELETE /v1/raw-materials/{rawMaterialId}/specification-versions/{versionId}
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @return 204 No Content
     */
    @DeleteMapping("/{versionId}")
    public ResponseEntity<Void> deleteVersion(@PathVariable UUID rawMaterialId, @PathVariable UUID versionId) {
        log.info("DELETE /v1/raw-materials/{}/specification-versions/{}", rawMaterialId, versionId);
        service.deleteVersion(rawMaterialId, versionId);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // Row endpoints
    // =========================================================================

    /**
     * Adds a specification row to a version.
     *
     * <p>
     * POST /v1/raw-materials/{rawMaterialId}/specification-versions/{versionId}/rows
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @param request the row creation request
     * @return 201 Created with the row response and Location header
     */
    @PostMapping("/{versionId}/rows")
    public ResponseEntity<SpecRowResponse> addRow(@PathVariable UUID rawMaterialId, @PathVariable UUID versionId,
            @Valid @RequestBody CreateSpecRowRequest request) {
        log.info("POST /v1/raw-materials/{}/specification-versions/{}/rows", rawMaterialId, versionId);
        SpecRowResponse response = service.addRow(rawMaterialId, versionId, request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{rowId}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Updates a specification row.
     *
     * <p>
     * PUT /v1/raw-materials/{rawMaterialId}/specification-versions/{versionId}/rows/{rowId}
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @param rowId the row ID
     * @param request the update request
     * @return 200 OK with the updated row response
     */
    @PutMapping("/{versionId}/rows/{rowId}")
    public ResponseEntity<SpecRowResponse> updateRow(@PathVariable UUID rawMaterialId, @PathVariable UUID versionId,
            @PathVariable UUID rowId, @RequestBody UpdateSpecRowRequest request) {
        log.info("PUT /v1/raw-materials/{}/specification-versions/{}/rows/{}", rawMaterialId, versionId, rowId);
        return ResponseEntity.ok(service.updateRow(rawMaterialId, versionId, rowId, request));
    }

    /**
     * Deletes a specification row.
     *
     * <p>
     * DELETE /v1/raw-materials/{rawMaterialId}/specification-versions/{versionId}/rows/{rowId}
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @param rowId the row ID
     * @return 204 No Content
     */
    @DeleteMapping("/{versionId}/rows/{rowId}")
    public ResponseEntity<Void> deleteRow(@PathVariable UUID rawMaterialId, @PathVariable UUID versionId,
            @PathVariable UUID rowId) {
        log.info("DELETE /v1/raw-materials/{}/specification-versions/{}/rows/{}", rawMaterialId, versionId, rowId);
        service.deleteRow(rawMaterialId, versionId, rowId);
        return ResponseEntity.noContent().build();
    }
}
