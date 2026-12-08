package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UnitResponse;
import com.genericsoftware.regplatform.core.service.referencedata.RawMaterialReferenceDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for unit reference data endpoints.
 *
 * <p>
 * Provides endpoints for managing units with CRUD operations. All endpoints require authentication via Keycloak.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/units")
@RequiredArgsConstructor
public class UnitController {
    private static final Logger logger = LoggerFactory.getLogger(UnitController.class);

    private final RawMaterialReferenceDataService rawMaterialReferenceDataService;

    /**
     * Creates a new Unit.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/reference-data/units
     * Content-Type: application/json
     *
     * {
     *   "code": "Kg",
     *   "name": "Kilogram",
     *   "type": "WEIGHT",
     *   "isDefault": true
     * }
     * </pre>
     *
     * @param request the creation request
     * @return 201 Created with the created unit and Location header
     */
    @PostMapping
    public ResponseEntity<UnitResponse> createUnit(@Valid @RequestBody CreateUnitRequest request) {
        logger.info("POST /v1/reference-data/units - Creating unit: {}", request.code());
        UnitResponse response = rawMaterialReferenceDataService.createUnit(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a Unit by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/units/{id}
     * </pre>
     *
     * @param id the unit ID
     * @return 200 OK with the unit details
     */
    @GetMapping("/{id}")
    public ResponseEntity<UnitResponse> findUnitById(@PathVariable UUID id) {
        logger.debug("GET /v1/reference-data/units/{} - Retrieving unit", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findUnitById(id));
    }

    /**
     * Retrieves all Units with pagination.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/units?page=0&size=20&sort=createdDate,desc
     * </pre>
     *
     * @param pageable the pagination parameters
     * @return 200 OK with paginated units
     */
    @GetMapping
    public ResponseEntity<Page<UnitResponse>> findAllUnits(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/units - Search: {} Pagination: {}", search, pageable);
        return ResponseEntity
                .ok(rawMaterialReferenceDataService.findAllUnitsFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an existing Unit.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/reference-data/units/{id}
     * Content-Type: application/json
     *
     * {
     *   "name": "Updated Kilogram",
     *   "isDefault": false
     * }
     * </pre>
     *
     * @param id the unit ID to update
     * @param request the update request
     * @return 200 OK with the updated unit
     */
    @PutMapping("/{id}")
    public ResponseEntity<UnitResponse> updateUnit(@PathVariable UUID id,
            @Valid @RequestBody UpdateUnitRequest request) {
        logger.info("PUT /v1/reference-data/units/{} - Updating unit", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.updateUnit(id, request));
    }

    /**
     * Deletes a Unit by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/reference-data/units/{id}
     * </pre>
     *
     * @param id the unit ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUnit(@PathVariable UUID id) {
        logger.info("DELETE /v1/reference-data/units/{} - Deleting unit", id);
        rawMaterialReferenceDataService.deleteUnit(id);
        return ResponseEntity.noContent().build();
    }
}
