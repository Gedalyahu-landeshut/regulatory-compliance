package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialCountryOriginRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialCountryOriginResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialCountryOriginRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialCountryOriginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing raw material country origin sourcing.
 *
 * <p>
 * Provides endpoints for creating, retrieving, updating, and deleting raw material country origin data. All endpoints
 * require authentication and return RFC 7807 ProblemDetail on errors.
 *
 * @since 4.1.1
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/country-origins")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialCountryOriginController {

    private final RawMaterialCountryOriginService service;

    /**
     * Creates a new country origin entry for a raw material.
     *
     * <p>
     * Returns 201 Created on success.
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request
     * @return the created country origin response
     * @since 4.1.1
     */
    @PostMapping
    public ResponseEntity<RawMaterialCountryOriginResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialCountryOriginRequest request) {
        log.info("POST /v1/raw-materials/{}/country-origins - Creating country origin", rawMaterialId);
        RawMaterialCountryOriginResponse response = service.create(rawMaterialId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves a country origin by its ID.
     *
     * @param rawMaterialId the raw material ID
     * @param countryOriginId the country origin ID
     * @return the country origin response
     * @since 4.1.1
     */
    @GetMapping("/{countryOriginId}")
    public ResponseEntity<RawMaterialCountryOriginResponse> findById(@PathVariable UUID rawMaterialId,
            @PathVariable UUID countryOriginId) {
        log.debug("GET /v1/raw-materials/{}/country-origins/{} - Retrieving country origin", rawMaterialId,
                countryOriginId);
        return ResponseEntity.ok(service.findById(countryOriginId));
    }

    /**
     * Retrieves all country origins for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of country origins
     * @since 4.1.1
     */
    @GetMapping
    public ResponseEntity<List<RawMaterialCountryOriginResponse>> findByRawMaterialId(
            @PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/country-origins - Retrieving country origins", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates an existing country origin.
     *
     * @param rawMaterialId the raw material ID
     * @param countryOriginId the country origin ID
     * @param request the update request
     * @return the updated country origin response
     * @since 4.1.1
     */
    @PutMapping("/{countryOriginId}")
    public ResponseEntity<RawMaterialCountryOriginResponse> update(@PathVariable UUID rawMaterialId,
            @PathVariable UUID countryOriginId, @Valid @RequestBody UpdateRawMaterialCountryOriginRequest request) {
        log.info("PUT /v1/raw-materials/{}/country-origins/{} - Updating country origin", rawMaterialId,
                countryOriginId);
        RawMaterialCountryOriginResponse response = service.update(countryOriginId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a country origin.
     *
     * @param rawMaterialId the raw material ID
     * @param countryOriginId the country origin ID
     * @return 204 No Content response
     * @since 4.1.1
     */
    @DeleteMapping("/{countryOriginId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId, @PathVariable UUID countryOriginId) {
        log.info("DELETE /v1/raw-materials/{}/country-origins/{} - Deleting country origin", rawMaterialId,
                countryOriginId);
        service.delete(countryOriginId);
        return ResponseEntity.noContent().build();
    }
}
