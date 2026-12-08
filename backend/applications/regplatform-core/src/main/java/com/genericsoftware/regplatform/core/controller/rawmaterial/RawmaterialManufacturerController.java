package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialManufacturerResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialManufacturerService;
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
 * REST Controller for RawmaterialManufacturer endpoints.
 *
 * <p>
 * Provides CRUD operations for managing raw material manufacturer associations via nested routes. Enforces one-to-one
 * relationship through service validation.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawmaterialId}/manufacturer")
@RequiredArgsConstructor
public class RawmaterialManufacturerController {

    private final RawmaterialManufacturerService service;

    /**
     * Creates a new raw material manufacturer association.
     *
     * @param rawmaterialId the raw material ID
     * @param request the create request
     * @return response with 201 Created status and the created association
     */
    @PostMapping
    public ResponseEntity<RawmaterialManufacturerResponse> create(@PathVariable UUID rawmaterialId,
            @Valid @RequestBody CreateRawmaterialManufacturerRequest request) {
        RawmaterialManufacturerResponse response = service.create(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().build().toUri()).body(response);
    }

    /**
     * Retrieves the manufacturer for a raw material.
     *
     * @param rawmaterialId the raw material ID
     * @return response with 200 OK status and the manufacturer association
     */
    @GetMapping
    public ResponseEntity<RawmaterialManufacturerResponse> getByRawmaterialId(@PathVariable UUID rawmaterialId) {
        return ResponseEntity.ok(service.getByRawmaterialId(rawmaterialId));
    }

    /**
     * Updates the raw material manufacturer association.
     *
     * @param rawmaterialId the raw material ID
     * @param request the update request
     * @return response with 200 OK status and the updated association
     */
    @PutMapping
    public ResponseEntity<RawmaterialManufacturerResponse> update(@PathVariable UUID rawmaterialId,
            @Valid @RequestBody UpdateRawmaterialManufacturerRequest request) {
        return ResponseEntity.ok(service.update(rawmaterialId, request));
    }

    /**
     * Deletes the raw material manufacturer association.
     *
     * @param rawmaterialId the raw material ID
     * @return response with 204 No Content status
     */
    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawmaterialId) {
        service.delete(rawmaterialId);
        return ResponseEntity.noContent().build();
    }
}
