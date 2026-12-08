package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSupplierRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SupplierResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSupplierRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

/**
 * REST Controller for Supplier reference data endpoints.
 *
 * <p>
 * Provides CRUD operations for managing suppliers with RESTful API endpoints.
 * </p>
 *
 * @since 3.1.1
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService service;

    /**
     * Creates a new supplier.
     *
     * @param request the create supplier request
     * @return response with 201 Created status and the created supplier
     */
    @PostMapping
    public ResponseEntity<SupplierResponse> create(@Valid @RequestBody CreateSupplierRequest request) {
        SupplierResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a supplier by ID.
     *
     * @param id the supplier ID
     * @return response with 200 OK status and the supplier
     */
    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all suppliers with pagination.
     *
     * @param pageable the pagination parameters
     * @return response with 200 OK status and a page of suppliers
     */
    @GetMapping
    public ResponseEntity<Page<SupplierResponse>> getAll(@PageableDefault(size = 20, sort = "createdDate",
            direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable));
    }

    /**
     * Updates an existing supplier.
     *
     * @param id the supplier ID
     * @param request the update supplier request
     * @return response with 200 OK status and the updated supplier
     */
    @PutMapping("/{id}")
    public ResponseEntity<SupplierResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSupplierRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a supplier.
     *
     * @param id the supplier ID
     * @return response with 204 No Content status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
