package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialSpmStatusRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSpmStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * REST controller for raw material SPM (Synthetic Polymer Microparticles) status assessment endpoints.
 *
 * <p>
 * Provides endpoints for managing SPM status assessments linked to raw materials. All endpoints require authentication
 * via Keycloak.
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/spm-status")
@RequiredArgsConstructor
public class RawMaterialSpmStatusController {

    private final RawMaterialSpmStatusService service;

    /**
     * Assigns an SPM status assessment to a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/raw-materials/{rawMaterialId}/spm-status
     * Content-Type: application/json
     *
     * {
     *   "spmStatusId": "550e8400-e29b-41d4-a716-446655440000",
     *   "statusJustification": "SPM banned in EU",
     *   "assessmentMethod": "Laboratory analysis",
     *   "results": "No SPM detected"
     * }
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request
     * @return 201 Created with the created assessment and Location header
     */
    @PostMapping
    public ResponseEntity<RawMaterialSpmStatusResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialSpmStatusRequest request) {
        RawMaterialSpmStatusResponse response = service.create(rawMaterialId, request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves the SPM status assessment for a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/raw-materials/{rawMaterialId}/spm-status
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with the SPM status assessment details
     */
    @GetMapping
    public ResponseEntity<RawMaterialSpmStatusResponse> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates the SPM status assessment for a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/raw-materials/{rawMaterialId}/spm-status
     * Content-Type: application/json
     *
     * {
     *   "statusJustification": "Updated justification",
     *   "assessmentMethod": "Updated method",
     *   "results": "Updated results"
     * }
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request with optional fields
     * @return 200 OK with the updated SPM status assessment
     */
    @PutMapping
    public ResponseEntity<RawMaterialSpmStatusResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateRawMaterialSpmStatusRequest request) {
        return ResponseEntity.ok(service.update(rawMaterialId, request));
    }

    /**
     * Removes the SPM status assessment from a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/raw-materials/{rawMaterialId}/spm-status
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @return 204 No Content
     */
    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId) {
        service.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
