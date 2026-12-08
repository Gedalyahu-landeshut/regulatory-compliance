package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialNaturalIndexRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialNaturalIndexResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialNaturalIndexRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialNaturalIndexService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing raw material natural index data.
 *
 * <p>
 * Provides endpoints for creating, retrieving, and updating raw material natural index indicators including ISO 16128
 * and COSMOS standards. All endpoints require authentication and return RFC 7807 ProblemDetail on errors.
 *
 * @since 4.1.1
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/natural-index")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialNaturalIndexController {

    private final RawMaterialNaturalIndexService service;

    /**
     * Creates a new natural index for a raw material.
     *
     * <p>
     * Returns 201 Created on success. Each raw material can have only one natural index.
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request
     * @return the created natural index response
     * @since 4.1.1
     */
    @PostMapping
    public ResponseEntity<RawMaterialNaturalIndexResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialNaturalIndexRequest request) {
        log.info("POST /v1/raw-materials/{}/natural-index - Creating natural index", rawMaterialId);
        RawMaterialNaturalIndexResponse response = service.create(rawMaterialId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves the natural index for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return the natural index response
     * @since 4.1.1
     */
    @GetMapping
    public ResponseEntity<RawMaterialNaturalIndexResponse> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/natural-index - Retrieving natural index", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates an existing natural index.
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request with optional fields
     * @return the updated natural index response
     * @since 4.1.1
     */
    @PutMapping
    public ResponseEntity<RawMaterialNaturalIndexResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateRawMaterialNaturalIndexRequest request) {
        log.info("PUT /v1/raw-materials/{}/natural-index - Updating natural index", rawMaterialId);
        RawMaterialNaturalIndexResponse response = service.update(rawMaterialId, request);
        return ResponseEntity.ok(response);
    }
}
