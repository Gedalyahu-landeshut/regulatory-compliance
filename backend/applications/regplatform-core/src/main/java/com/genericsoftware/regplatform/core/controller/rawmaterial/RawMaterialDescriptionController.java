package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDescriptionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialDescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * REST controller for raw material descriptions.
 *
 * <p>
 * Provides endpoints for managing raw material descriptions including creation, retrieval, updates, and deletion.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/descriptions")
@RequiredArgsConstructor
public class RawMaterialDescriptionController {
    private static final Logger logger = LoggerFactory.getLogger(RawMaterialDescriptionController.class);

    private final RawMaterialDescriptionService service;

    /**
     * Creates a new raw material description.
     *
     * <p>
     * Example:
     *
     * <pre>
     * curl -X POST /v1/raw-materials/{rawMaterialId}/descriptions \
     *   -H "Content-Type: application/json" \
     *   -d '{
     *     "description": "High-quality product description",
     *     "productTypeId": "650e8400-e29b-41d4-a716-446655440001",
     *     "launchDate": "2025-01-01"
     *   }'
     * </pre>
     *
     * @param rawMaterialId the raw material ID from path
     * @param request the creation request
     * @return 201 Created with the description response
     */
    @PostMapping
    public ResponseEntity<RawMaterialDescriptionResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialDescriptionRequest request) {
        logger.info("POST /v1/raw-materials/{}/descriptions - Creating description", rawMaterialId);

        RawMaterialDescriptionResponse response = service.create(rawMaterialId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().buildAndExpand().toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a raw material description.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * curl -X GET /v1/raw-materials/{rawMaterialId}/descriptions
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with the description response
     */
    @GetMapping
    public ResponseEntity<RawMaterialDescriptionResponse> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        logger.debug("GET /v1/raw-materials/{}/descriptions - Retrieving description", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates a raw material description.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * curl -X PUT /v1/raw-materials/{rawMaterialId}/descriptions \
     *   -H "Content-Type: application/json" \
     *   -d '{
     *     "description": "Updated description",
     *     "productTypeId": null,
     *     "launchDate": null
     *   }'
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request with optional fields
     * @return 200 OK with the updated description response
     */
    @PutMapping
    public ResponseEntity<RawMaterialDescriptionResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateRawMaterialDescriptionRequest request) {
        logger.info("PUT /v1/raw-materials/{}/descriptions - Updating description", rawMaterialId);
        return ResponseEntity.ok(service.update(rawMaterialId, request));
    }

    /**
     * Deletes a raw material description.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * curl -X DELETE /v1/raw-materials/{rawMaterialId}/descriptions
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @return 204 No Content
     */
    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId) {
        logger.info("DELETE /v1/raw-materials/{}/descriptions - Deleting description", rawMaterialId);
        service.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
