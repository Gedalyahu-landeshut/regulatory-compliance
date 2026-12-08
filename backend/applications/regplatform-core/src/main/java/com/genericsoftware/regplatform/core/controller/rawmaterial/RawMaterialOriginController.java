package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialOriginRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialOriginRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialOriginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing raw material geographic origins.
 *
 * <p>
 * Provides endpoints for creating, retrieving, updating, and deleting raw material origin breakdowns. All endpoints
 * require authentication and return RFC 7807 ProblemDetail on errors.
 *
 * @since 4.1.1
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/origins")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialOriginController {

    private final RawMaterialOriginService service;

    /**
     * Creates a new origin entry for a raw material.
     *
     * <p>
     * Returns 201 Created on success.
     *
     * @param rawMaterialId the raw material ID from the request path
     * @param request the creation request
     * @return the created origin response
     * @since 4.1.1
     */
    @PostMapping
    public ResponseEntity<RawMaterialOriginResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialOriginRequest request) {
        log.info("POST /v1/raw-materials/{}/origins - Creating origin", rawMaterialId);
        RawMaterialOriginResponse response = service.create(rawMaterialId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves an origin by its ID.
     *
     * @param rawMaterialId the raw material ID
     * @param originId the origin ID
     * @return the origin response
     * @since 4.1.1
     */
    @GetMapping("/{originId}")
    public ResponseEntity<RawMaterialOriginResponse> findById(@PathVariable UUID rawMaterialId,
            @PathVariable UUID originId) {
        log.debug("GET /v1/raw-materials/{}/origins/{} - Retrieving origin", rawMaterialId, originId);
        return ResponseEntity.ok(service.findById(originId));
    }

    /**
     * Retrieves all origins for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of origins
     * @since 4.1.1
     */
    @GetMapping
    public ResponseEntity<List<RawMaterialOriginResponse>> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/origins - Retrieving origins", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates an existing origin.
     *
     * @param rawMaterialId the raw material ID
     * @param originId the origin ID
     * @param request the update request
     * @return the updated origin response
     * @since 4.1.1
     */
    @PutMapping("/{originId}")
    public ResponseEntity<RawMaterialOriginResponse> update(@PathVariable UUID rawMaterialId,
            @PathVariable UUID originId, @Valid @RequestBody UpdateRawMaterialOriginRequest request) {
        log.info("PUT /v1/raw-materials/{}/origins/{} - Updating origin", rawMaterialId, originId);
        RawMaterialOriginResponse response = service.update(originId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an origin.
     *
     * @param rawMaterialId the raw material ID
     * @param originId the origin ID
     * @return 204 No Content response
     * @since 4.1.1
     */
    @DeleteMapping("/{originId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId, @PathVariable UUID originId) {
        log.info("DELETE /v1/raw-materials/{}/origins/{} - Deleting origin", rawMaterialId, originId);
        service.delete(originId);
        return ResponseEntity.noContent().build();
    }
}
