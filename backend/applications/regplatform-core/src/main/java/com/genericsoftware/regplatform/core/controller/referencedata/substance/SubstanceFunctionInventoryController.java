package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFunctionInventoryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFunctionInventoryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFunctionInventoryRequest;
import com.genericsoftware.regplatform.core.service.referencedata.substance.SubstanceFunctionInventoryService;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller for SubstanceFunctionInventory reference data management.
 *
 * <p>
 * Provides endpoints for CRUD operations on substance function inventories (official regulatory inventories like EU,
 * US, etc).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/substance/function-inventory")
@RequiredArgsConstructor
public class SubstanceFunctionInventoryController {

    private final SubstanceFunctionInventoryService service;

    /**
     * Creates a new substance function inventory.
     *
     * @param request the create request
     * @return 201 Created with the created substance function inventory response
     */
    @PostMapping
    public ResponseEntity<SubstanceFunctionInventoryResponse> create(
            @Valid @RequestBody CreateSubstanceFunctionInventoryRequest request) {
        SubstanceFunctionInventoryResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a substance function inventory by ID.
     *
     * @param id the substance function inventory ID
     * @return 200 OK with the substance function inventory response
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubstanceFunctionInventoryResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all substance function inventories with pagination.
     *
     * @param search optional search term for filtering inventories by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of substance function inventory responses
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceFunctionInventoryResponse>> getAll(
            @RequestParam(required = false) String search, @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates a substance function inventory.
     *
     * @param id the substance function inventory ID
     * @param request the update request
     * @return 200 OK with the updated substance function inventory response
     */
    @PutMapping("/{id}")
    public ResponseEntity<SubstanceFunctionInventoryResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceFunctionInventoryRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a substance function inventory.
     *
     * @param id the substance function inventory ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
