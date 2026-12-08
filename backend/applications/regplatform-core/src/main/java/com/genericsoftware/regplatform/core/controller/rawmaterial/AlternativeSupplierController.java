package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.AlternativeSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateAlternativeSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateAlternativeSupplierRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.AlternativeSupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * REST Controller for AlternativeSupplier endpoints.
 *
 * <p>
 * Provides CRUD operations for managing alternative suppliers for raw materials per site. All endpoints are nested
 * under the raw material resource path.
 * </p>
 *
 * <p>
 * Endpoints:
 * <ul>
 * <li>POST /v1/raw-materials/{rawMaterialId}/alternative-suppliers → Create (201 Created)</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/alternative-suppliers → List all (200 OK)</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/alternative-suppliers/{supplierId} → Get by ID (200 OK)</li>
 * <li>PUT /v1/raw-materials/{rawMaterialId}/alternative-suppliers/{supplierId} → Update (200 OK)</li>
 * <li>DELETE /v1/raw-materials/{rawMaterialId}/alternative-suppliers/{supplierId} → Delete (204 No Content)</li>
 * </ul>
 * </p>
 *
 * @since 5.1
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/alternative-suppliers")
@RequiredArgsConstructor
@Slf4j
public class AlternativeSupplierController {

    private final AlternativeSupplierService alternativeSupplierService;

    /**
     * Creates a new alternative supplier for a raw material.
     *
     * <p>
     * Returns 201 Created with Location header pointing to the created resource.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request containing supplier details
     * @return 201 Created with the created alternative supplier response
     */
    @PostMapping
    public ResponseEntity<AlternativeSupplierResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateAlternativeSupplierRequest request) {
        log.info("Creating alternative supplier for raw material: {}", rawMaterialId);

        AlternativeSupplierResponse response =
                alternativeSupplierService.createAlternativeSupplier(rawMaterialId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{supplierId}")
                .buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Gets all alternative suppliers for a raw material.
     *
     * <p>
     * Supports pagination with default sort by createdDate descending.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param page the page number (0-indexed, default 0)
     * @param size the page size (default 20)
     * @param sort the sort parameters (default: createdDate,desc)
     * @return 200 OK with paginated list of alternative suppliers
     */
    @GetMapping
    public ResponseEntity<Page<AlternativeSupplierResponse>> getAllByRawMaterial(@PathVariable UUID rawMaterialId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdDate,desc") String sort) {
        log.info("Fetching alternative suppliers for raw material: {}", rawMaterialId);

        Sort sortOrder = parseSortParameter(sort);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        Page<AlternativeSupplierResponse> result =
                alternativeSupplierService.getAllByRawMaterial(rawMaterialId, pageable);

        return ResponseEntity.ok(result);
    }

    /**
     * Gets a specific alternative supplier by ID.
     *
     * @param rawMaterialId the raw material ID
     * @param supplierId the alternative supplier ID
     * @return 200 OK with the alternative supplier response
     */
    @GetMapping("/{supplierId}")
    public ResponseEntity<AlternativeSupplierResponse> getById(@PathVariable UUID rawMaterialId,
            @PathVariable UUID supplierId) {
        log.info("Fetching alternative supplier {} for raw material {}", supplierId, rawMaterialId);

        AlternativeSupplierResponse response =
                alternativeSupplierService.getAlternativeSupplier(rawMaterialId, supplierId);

        return ResponseEntity.ok(response);
    }

    /**
     * Updates an alternative supplier with partial update support.
     *
     * <p>
     * Only fields present in the request body will be updated.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param supplierId the alternative supplier ID
     * @param request the update request with partial fields
     * @return 200 OK with the updated alternative supplier response
     */
    @PutMapping("/{supplierId}")
    public ResponseEntity<AlternativeSupplierResponse> update(@PathVariable UUID rawMaterialId,
            @PathVariable UUID supplierId, @Valid @RequestBody UpdateAlternativeSupplierRequest request) {
        log.info("Updating alternative supplier {} for raw material {}", supplierId, rawMaterialId);

        AlternativeSupplierResponse response =
                alternativeSupplierService.updateAlternativeSupplier(rawMaterialId, supplierId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an alternative supplier.
     *
     * @param rawMaterialId the raw material ID
     * @param supplierId the alternative supplier ID
     * @return 204 No Content
     */
    @DeleteMapping("/{supplierId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId, @PathVariable UUID supplierId) {
        log.info("Deleting alternative supplier {} for raw material {}", supplierId, rawMaterialId);

        alternativeSupplierService.deleteAlternativeSupplier(rawMaterialId, supplierId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Parses the sort parameter string into a Sort object.
     *
     * <p>
     * Expected format: "field,direction" or "field" (defaults to ascending). Multiple sorts can be separated by
     * semicolons: "field1,asc;field2,desc"
     * </p>
     *
     * @param sortParam the sort parameter string
     * @return the parsed Sort object
     */
    private Sort parseSortParameter(String sortParam) {
        if (sortParam == null || sortParam.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createdDate");
        }

        String[] sorts = sortParam.split(";");
        Sort.Order[] orders = new Sort.Order[sorts.length];

        for (int i = 0; i < sorts.length; i++) {
            String[] parts = sorts[i].trim().split(",");
            String field = parts[0].trim();
            Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim()) ? Sort.Direction.ASC
                    : Sort.Direction.DESC;
            orders[i] = new Sort.Order(direction, field);
        }

        return Sort.by(orders);
    }
}
