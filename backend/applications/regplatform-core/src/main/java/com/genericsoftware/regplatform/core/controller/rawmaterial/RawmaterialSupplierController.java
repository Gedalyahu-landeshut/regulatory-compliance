package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialSupplierService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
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

/**
 * REST Controller for RawmaterialSupplier endpoints.
 *
 * <p>
 * Provides CRUD operations for managing raw material supplier associations via nested routes. Enforces one-to-one
 * relationship through service validation.
 * </p>
 *
 * @since 3.1.1
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawmaterialId}/supplier")
@RequiredArgsConstructor
public class RawmaterialSupplierController {

    private final RawmaterialSupplierService service;

    /**
     * Creates a new raw material supplier association.
     *
     * @param rawmaterialId the raw material ID
     * @param request the create raw material supplier request
     * @return response with 201 Created status and the created association
     */
    @PostMapping
    public ResponseEntity<RawmaterialSupplierResponse> create(@PathVariable UUID rawmaterialId,
            @Valid @RequestBody CreateRawmaterialSupplierRequest request) {
        RawmaterialSupplierResponse response = service.create(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().build().toUri()).body(response);
    }

    /**
     * Retrieves the supplier for a raw material.
     *
     * @param rawmaterialId the raw material ID
     * @return response with 200 OK status and the supplier association
     */
    @GetMapping
    public ResponseEntity<RawmaterialSupplierResponse> getByRawmaterialId(@PathVariable UUID rawmaterialId) {
        return ResponseEntity.ok(service.getByRawmaterialId(rawmaterialId));
    }

    /**
     * Updates the raw material supplier association.
     *
     * @param rawmaterialId the raw material ID
     * @param supplierId the supplier ID
     * @param request the update raw material supplier request
     * @return response with 200 OK status and the updated association
     */
    @PutMapping("/{supplierId}")
    public ResponseEntity<RawmaterialSupplierResponse> update(@PathVariable UUID rawmaterialId,
            @PathVariable UUID supplierId, @Valid @RequestBody UpdateRawmaterialSupplierRequest request) {
        return ResponseEntity.ok(service.update(supplierId, request));
    }

    /**
     * Deletes the raw material supplier association.
     *
     * @param rawmaterialId the raw material ID
     * @param supplierId the supplier ID
     * @return response with 204 No Content status
     */
    @DeleteMapping("/{supplierId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawmaterialId, @PathVariable UUID supplierId) {
        service.delete(supplierId);
        return ResponseEntity.noContent().build();
    }
}
