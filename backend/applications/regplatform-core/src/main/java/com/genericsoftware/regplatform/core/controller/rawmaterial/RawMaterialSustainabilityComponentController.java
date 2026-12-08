package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialSustainabilityComponentRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSustainabilityComponentResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialSustainabilityComponentRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSustainabilityComponentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing raw material sustainability components.
 *
 * <p>
 * Provides endpoints for creating, retrieving, updating, and deleting raw material sustainability components including
 * plant species and certifications. All endpoints require authentication and return RFC 7807 ProblemDetail on errors.
 *
 * @since 4.1.1
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/sustainability-components")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialSustainabilityComponentController {

    private final RawMaterialSustainabilityComponentService service;

    /**
     * Creates a new sustainability component for a raw material.
     *
     * <p>
     * Returns 201 Created on success.
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request
     * @return the created sustainability component response
     * @since 4.1.1
     */
    @PostMapping
    public ResponseEntity<RawMaterialSustainabilityComponentResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialSustainabilityComponentRequest request) {
        log.info("POST /v1/raw-materials/{}/sustainability-components - Creating component", rawMaterialId);
        RawMaterialSustainabilityComponentResponse response = service.create(rawMaterialId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves a sustainability component by its ID.
     *
     * @param rawMaterialId the raw material ID
     * @param componentId the component ID
     * @return the sustainability component response
     * @since 4.1.1
     */
    @GetMapping("/{componentId}")
    public ResponseEntity<RawMaterialSustainabilityComponentResponse> findById(@PathVariable UUID rawMaterialId,
            @PathVariable UUID componentId) {
        log.debug("GET /v1/raw-materials/{}/sustainability-components/{} - Retrieving component", rawMaterialId,
                componentId);
        return ResponseEntity.ok(service.findById(componentId));
    }

    /**
     * Retrieves all sustainability components for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of sustainability components
     * @since 4.1.1
     */
    @GetMapping
    public ResponseEntity<List<RawMaterialSustainabilityComponentResponse>> findByRawMaterialId(
            @PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/sustainability-components - Retrieving components", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates an existing sustainability component.
     *
     * @param rawMaterialId the raw material ID
     * @param componentId the component ID
     * @param request the update request
     * @return the updated sustainability component response
     * @since 4.1.1
     */
    @PutMapping("/{componentId}")
    public ResponseEntity<RawMaterialSustainabilityComponentResponse> update(@PathVariable UUID rawMaterialId,
            @PathVariable UUID componentId,
            @Valid @RequestBody UpdateRawMaterialSustainabilityComponentRequest request) {
        log.info("PUT /v1/raw-materials/{}/sustainability-components/{} - Updating component", rawMaterialId,
                componentId);
        RawMaterialSustainabilityComponentResponse response = service.update(componentId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a sustainability component.
     *
     * @param rawMaterialId the raw material ID
     * @param componentId the component ID
     * @return 204 No Content response
     * @since 4.1.1
     */
    @DeleteMapping("/{componentId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId, @PathVariable UUID componentId) {
        log.info("DELETE /v1/raw-materials/{}/sustainability-components/{} - Deleting component", rawMaterialId,
                componentId);
        service.delete(componentId);
        return ResponseEntity.noContent().build();
    }
}
