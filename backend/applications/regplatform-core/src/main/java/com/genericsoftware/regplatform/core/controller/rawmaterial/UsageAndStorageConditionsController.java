package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UsageAndStorageConditionsResponse;
import com.genericsoftware.regplatform.core.service.rawmaterial.UsageAndStorageConditionsService;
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
 * REST controller for raw material usage and storage conditions.
 *
 * <p>
 * Provides endpoints for managing usage and storage conditions including creation, retrieval, updates, and deletion.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/usage-storage")
@RequiredArgsConstructor
public class UsageAndStorageConditionsController {
    private static final Logger logger = LoggerFactory.getLogger(UsageAndStorageConditionsController.class);

    private final UsageAndStorageConditionsService service;

    /**
     * Creates usage and storage conditions for a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/raw-materials/{rawMaterialId}/usage-storage
     * Content-Type: application/json
     *
     * {
     *   "incompatibility": "Incompatible with oils",
     *   "formulationGuidance": "Mix with water first",
     *   "storageConditions": "Store at room temperature",
     *   "shelfLifeMonths": 24,
     *   "density": 1.0500,
     *   "solubility": "Soluble in water",
     *   "carbonFootprint": 0.5000,
     *   "carbonFootprintUnitId": "650e8400-e29b-41d4-a716-446655440001",
     *   "usagePercentageMin": 0.50,
     *   "usagePercentageMax": 5.00,
     *   "disposalInformation": "Dispose as per local regulations"
     * }
     * </pre>
     *
     * @param rawMaterialId the raw material ID from path
     * @param request the creation request
     * @return 201 Created with the conditions response
     */
    @PostMapping
    public ResponseEntity<UsageAndStorageConditionsResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateUsageAndStorageConditionsRequest request) {
        logger.info("POST /v1/raw-materials/{}/usage-storage - Creating conditions", rawMaterialId);

        UsageAndStorageConditionsResponse response = service.create(rawMaterialId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().buildAndExpand().toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves usage and storage conditions for a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/raw-materials/{rawMaterialId}/usage-storage
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with the conditions response
     */
    @GetMapping
    public ResponseEntity<UsageAndStorageConditionsResponse> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        logger.debug("GET /v1/raw-materials/{}/usage-storage - Retrieving conditions", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Updates usage and storage conditions for a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/raw-materials/{rawMaterialId}/usage-storage
     * Content-Type: application/json
     *
     * {
     *   "density": 1.0600,
     *   "shelfLifeMonths": 36
     * }
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request with optional fields
     * @return 200 OK with the updated conditions response
     */
    @PutMapping
    public ResponseEntity<UsageAndStorageConditionsResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateUsageAndStorageConditionsRequest request) {
        logger.info("PUT /v1/raw-materials/{}/usage-storage - Updating conditions", rawMaterialId);
        return ResponseEntity.ok(service.update(rawMaterialId, request));
    }

    /**
     * Deletes usage and storage conditions for a raw material.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/raw-materials/{rawMaterialId}/usage-storage
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @return 204 No Content
     */
    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId) {
        logger.info("DELETE /v1/raw-materials/{}/usage-storage - Deleting conditions", rawMaterialId);
        service.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
