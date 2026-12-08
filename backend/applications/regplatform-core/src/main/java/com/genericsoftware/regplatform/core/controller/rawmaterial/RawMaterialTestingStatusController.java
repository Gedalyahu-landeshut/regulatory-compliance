package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialTestingStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialTestingStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * REST controller for managing raw material testing status records.
 *
 * <p>
 * Provides CRUD endpoints for animal testing compliance information associated with raw materials.
 *
 * <p>
 * Base path: {@code /v1/raw-materials/{rawMaterialId}/animal-testing-status}
 *
 * <p>
 * Endpoints:
 * <ul>
 * <li>POST /v1/raw-materials/{rawMaterialId}/animal-testing-status → 201 Created</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/animal-testing-status → 200 OK</li>
 * <li>PUT /v1/raw-materials/{rawMaterialId}/animal-testing-status → 200 OK</li>
 * <li>DELETE /v1/raw-materials/{rawMaterialId}/animal-testing-status → 204 No Content</li>
 * </ul>
 *
 * <p>
 * Alternative endpoints by testing status ID:
 * <ul>
 * <li>GET /v1/animal-testing-status/{id} → 200 OK</li>
 * <li>PUT /v1/animal-testing-status/{id} → 200 OK</li>
 * <li>DELETE /v1/animal-testing-status/{id} → 204 No Content</li>
 * </ul>
 *
 * @see RawMaterialTestingStatusService
 * @since 1.1
 */
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialTestingStatusController {

    private final RawMaterialTestingStatusService service;

    /**
     * Creates a new testing status record for a raw material.
     *
     * <p>
     * HTTP: POST /v1/raw-materials/{rawMaterialId}/animal-testing-status
     *
     * @param rawMaterialId the ID of the raw material
     * @param request the create request with testing status data
     * @return 201 Created with Location header and response body
     */
    @PostMapping("/raw-materials/{rawMaterialId}/animal-testing-status")
    public ResponseEntity<RawMaterialTestingStatusResponse> createTestingStatus(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialTestingStatusRequest request) {
        log.info("POST /v1/raw-materials/{}/animal-testing-status - Creating testing status", rawMaterialId);

        RawMaterialTestingStatusResponse response = service.createTestingStatus(rawMaterialId, request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves the testing status for a raw material.
     *
     * <p>
     * HTTP: GET /v1/raw-materials/{rawMaterialId}/animal-testing-status
     *
     * @param rawMaterialId the ID of the raw material
     * @return 200 OK with testing status response
     */
    @GetMapping("/raw-materials/{rawMaterialId}/animal-testing-status")
    public ResponseEntity<RawMaterialTestingStatusResponse> getTestingStatus(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/animal-testing-status - Retrieving testing status", rawMaterialId);

        return ResponseEntity.ok(service.getTestingStatus(rawMaterialId));
    }

    /**
     * Retrieves a testing status record by its ID.
     *
     * <p>
     * HTTP: GET /v1/animal-testing-status/{id}
     *
     * @param id the ID of the testing status record
     * @return 200 OK with testing status response
     */
    @GetMapping("/animal-testing-status/{id}")
    public ResponseEntity<RawMaterialTestingStatusResponse> getTestingStatusById(@PathVariable UUID id) {
        log.debug("GET /v1/animal-testing-status/{} - Retrieving testing status by ID", id);

        return ResponseEntity.ok(service.getTestingStatusById(id));
    }

    /**
     * Updates a testing status record for a raw material.
     *
     * <p>
     * HTTP: PUT /v1/raw-materials/{rawMaterialId}/animal-testing-status
     *
     * <p>
     * Supports partial updates - only provided fields will be updated.
     *
     * @param rawMaterialId the ID of the raw material
     * @param request the update request with optional fields
     * @return 200 OK with updated testing status response
     */
    @PutMapping("/raw-materials/{rawMaterialId}/animal-testing-status")
    public ResponseEntity<RawMaterialTestingStatusResponse> updateTestingStatus(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateRawMaterialTestingStatusRequest request) {
        log.info("PUT /v1/raw-materials/{}/animal-testing-status - Updating testing status", rawMaterialId);

        return ResponseEntity.ok(service.updateTestingStatus(rawMaterialId, request));
    }

    /**
     * Updates a testing status record by its ID.
     *
     * <p>
     * HTTP: PUT /v1/animal-testing-status/{id}
     *
     * <p>
     * Supports partial updates - only provided fields will be updated.
     *
     * @param id the ID of the testing status record
     * @param request the update request with optional fields
     * @return 200 OK with updated testing status response
     */
    @PutMapping("/animal-testing-status/{id}")
    public ResponseEntity<RawMaterialTestingStatusResponse> updateTestingStatusById(@PathVariable UUID id,
            @Valid @RequestBody UpdateRawMaterialTestingStatusRequest request) {
        log.info("PUT /v1/animal-testing-status/{} - Updating testing status by ID", id);

        return ResponseEntity.ok(service.updateTestingStatusById(id, request));
    }

    /**
     * Deletes a testing status record for a raw material.
     *
     * <p>
     * HTTP: DELETE /v1/raw-materials/{rawMaterialId}/animal-testing-status
     *
     * <p>
     * Note: The raw material itself is not deleted, only its testing status.
     *
     * @param rawMaterialId the ID of the raw material
     * @return 204 No Content
     */
    @DeleteMapping("/raw-materials/{rawMaterialId}/animal-testing-status")
    public ResponseEntity<Void> deleteTestingStatus(@PathVariable UUID rawMaterialId) {
        log.info("DELETE /v1/raw-materials/{}/animal-testing-status - Deleting testing status", rawMaterialId);

        service.deleteTestingStatus(rawMaterialId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a testing status record by its ID.
     *
     * <p>
     * HTTP: DELETE /v1/animal-testing-status/{id}
     *
     * @param id the ID of the testing status record
     * @return 204 No Content
     */
    @DeleteMapping("/animal-testing-status/{id}")
    public ResponseEntity<Void> deleteTestingStatusById(@PathVariable UUID id) {
        log.info("DELETE /v1/animal-testing-status/{} - Deleting testing status by ID", id);

        service.deleteTestingStatusById(id);
        return ResponseEntity.noContent().build();
    }
}
