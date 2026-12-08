package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialInternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialInternalStatusRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialInternalStatusService;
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
 * REST controller for RawmaterialInternalStatus management.
 *
 * <p>
 * Provides endpoints for CRUD operations on raw material internal status associations via nested routes.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawmaterialId}/internal-status")
@RequiredArgsConstructor
public class RawmaterialInternalStatusController {

    private final RawmaterialInternalStatusService service;

    /**
     * Creates a new raw material internal status association.
     *
     * @param rawmaterialId the raw material ID
     * @param request the create request
     * @return 201 Created with the created raw material internal status response
     */
    @PostMapping
    public ResponseEntity<RawmaterialInternalStatusResponse> create(@PathVariable UUID rawmaterialId,
            @Valid @RequestBody CreateRawmaterialInternalStatusRequest request) {
        RawmaterialInternalStatusResponse response = service.create(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().build().toUri()).body(response);
    }

    /**
     * Retrieves the internal status for a raw material.
     *
     * @param rawmaterialId the raw material ID
     * @return 200 OK with the raw material internal status response
     */
    @GetMapping
    public ResponseEntity<RawmaterialInternalStatusResponse> getByRawmaterialId(@PathVariable UUID rawmaterialId) {
        return ResponseEntity.ok(service.getByRawmaterialId(rawmaterialId));
    }

    /**
     * Updates the raw material internal status.
     *
     * @param rawmaterialId the raw material ID
     * @param internalStatusId the internal status ID
     * @param request the update request
     * @return 200 OK with the updated raw material internal status response
     */
    @PutMapping("/{internalStatusId}")
    public ResponseEntity<RawmaterialInternalStatusResponse> update(@PathVariable UUID rawmaterialId,
            @PathVariable UUID internalStatusId, @Valid @RequestBody UpdateRawmaterialInternalStatusRequest request) {
        return ResponseEntity.ok(service.update(internalStatusId, request));
    }

    /**
     * Deletes the raw material internal status.
     *
     * @param rawmaterialId the raw material ID
     * @param internalStatusId the internal status ID
     * @return 204 No Content
     */
    @DeleteMapping("/{internalStatusId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawmaterialId, @PathVariable UUID internalStatusId) {
        service.delete(internalStatusId);
        return ResponseEntity.noContent().build();
    }
}
