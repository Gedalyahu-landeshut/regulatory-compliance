package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateUnitTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UnitTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateUnitTypeRequest;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for unit type reference data endpoints.
 *
 * <p>
 * Unit types (e.g. Weight, Volume) categorise units; the specification-row dialog uses them to narrow its unit
 * dropdown. All endpoints require authentication via Keycloak.
 *
 * @since 4.3
 */
@RestController
@RequestMapping("/v1/reference-data/unit-types")
@RequiredArgsConstructor
public class UnitTypeController {
    private static final Logger logger = LoggerFactory.getLogger(UnitTypeController.class);

    private final RawMaterialReferenceDataService rawMaterialReferenceDataService;

    /**
     * Creates a new UnitType.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/reference-data/unit-types
     * Content-Type: application/json
     *
     * {
     *   "code": "WEIGHT",
     *   "name": "Weight"
     * }
     * </pre>
     *
     * @param request the creation request
     * @return 201 Created with the created unit type and Location header
     */
    @PostMapping
    public ResponseEntity<UnitTypeResponse> createUnitType(@Valid @RequestBody CreateUnitTypeRequest request) {
        logger.info("POST /v1/reference-data/unit-types - Creating unit type: {}", request.code());
        UnitTypeResponse response = rawMaterialReferenceDataService.createUnitType(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a UnitType by ID.
     *
     * @param id the unit type ID
     * @return 200 OK with the unit type details
     */
    @GetMapping("/{id}")
    public ResponseEntity<UnitTypeResponse> findUnitTypeById(@PathVariable UUID id) {
        logger.debug("GET /v1/reference-data/unit-types/{} - Retrieving unit type", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findUnitTypeById(id));
    }

    /**
     * Retrieves all UnitTypes with pagination, an optional search filter, and an optional exact code filter.
     *
     * <p>
     * {@code codes} takes precedence over {@code search}. It exists so a caller that knows which types it needs can say
     * so and have the server return just those, instead of pulling every type down and filtering in the browser:
     *
     * <pre>
     * GET /v1/reference-data/unit-types?codes=WEIGHT,VOLUME
     * </pre>
     *
     * @param search optional case-insensitive search term matched against code or name
     * @param codes optional exact, case-insensitive unit type codes (repeated or comma-separated)
     * @param pageable the pagination parameters
     * @return 200 OK with paginated unit types
     */
    @GetMapping
    public ResponseEntity<Page<UnitTypeResponse>> findAllUnitTypes(@RequestParam(required = false) String search,
            @RequestParam(required = false) List<String> codes,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/unit-types - Search: {} Codes: {} Pagination: {}", search, codes,
                pageable);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findAllUnitTypesFiltered(Optional.ofNullable(search),
                Optional.ofNullable(codes), pageable));
    }

    /**
     * Updates an existing UnitType.
     *
     * @param id the unit type ID to update
     * @param request the update request
     * @return 200 OK with the updated unit type
     */
    @PutMapping("/{id}")
    public ResponseEntity<UnitTypeResponse> updateUnitType(@PathVariable UUID id,
            @Valid @RequestBody UpdateUnitTypeRequest request) {
        logger.info("PUT /v1/reference-data/unit-types/{} - Updating unit type", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.updateUnitType(id, request));
    }

    /**
     * Deletes a UnitType by ID.
     *
     * @param id the unit type ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUnitType(@PathVariable UUID id) {
        logger.info("DELETE /v1/reference-data/unit-types/{} - Deleting unit type", id);
        rawMaterialReferenceDataService.deleteUnitType(id);
        return ResponseEntity.noContent().build();
    }
}
