package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialOriginTypeRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginTypeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialOriginTypeRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialOriginTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing raw material origin types.
 *
 * <p>
 * Provides endpoints for creating, retrieving, updating, and deleting raw material origin type breakdowns (Végétal,
 * Animal, Minéral, Synthétique). All endpoints require authentication and return RFC 7807 ProblemDetail on errors.
 *
 * @since 4.2.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/origin-types")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialOriginTypeController {

    private final RawMaterialOriginTypeService service;

    /**
     * Creates a new origin type entry for a raw material.
     *
     * <p>
     * Returns 201 Created on success.
     *
     * @param rawMaterialId the raw material ID from the request path
     * @param request the creation request
     * @return the created origin type response
     * @since 4.2.0
     */
    @PostMapping
    public ResponseEntity<RawMaterialOriginTypeResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialOriginTypeRequest request) {
        log.info("POST /v1/raw-materials/{}/origin-types - Creating origin type", rawMaterialId);
        RawMaterialOriginTypeResponse response = service.create(rawMaterialId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves an origin type by its ID.
     *
     * @param rawMaterialId the raw material ID
     * @param originTypeId the origin type ID
     * @return the origin type response
     * @since 4.2.0
     */
    @GetMapping("/{originTypeId}")
    public ResponseEntity<RawMaterialOriginTypeResponse> findById(@PathVariable UUID rawMaterialId,
            @PathVariable UUID originTypeId) {
        log.debug("GET /v1/raw-materials/{}/origin-types/{} - Retrieving origin type", rawMaterialId, originTypeId);
        return ResponseEntity.ok(service.findById(originTypeId));
    }

    /**
     * Retrieves all origin types for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of origin types
     * @since 4.2.0
     */
    @GetMapping
    public ResponseEntity<List<RawMaterialOriginTypeResponse>> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/origin-types - Retrieving origin types", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates an existing origin type.
     *
     * @param rawMaterialId the raw material ID
     * @param originTypeId the origin type ID
     * @param request the update request
     * @return the updated origin type response
     * @since 4.2.0
     */
    @PutMapping("/{originTypeId}")
    public ResponseEntity<RawMaterialOriginTypeResponse> update(@PathVariable UUID rawMaterialId,
            @PathVariable UUID originTypeId, @Valid @RequestBody UpdateRawMaterialOriginTypeRequest request) {
        log.info("PUT /v1/raw-materials/{}/origin-types/{} - Updating origin type", rawMaterialId, originTypeId);
        RawMaterialOriginTypeResponse response = service.update(originTypeId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an origin type.
     *
     * @param rawMaterialId the raw material ID
     * @param originTypeId the origin type ID
     * @return 204 No Content response
     * @since 4.2.0
     */
    @DeleteMapping("/{originTypeId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId, @PathVariable UUID originTypeId) {
        log.info("DELETE /v1/raw-materials/{}/origin-types/{} - Deleting origin type", rawMaterialId, originTypeId);
        service.delete(originTypeId);
        return ResponseEntity.noContent().build();
    }
}
