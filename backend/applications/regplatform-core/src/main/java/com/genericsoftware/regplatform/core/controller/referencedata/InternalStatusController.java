package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.InternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateInternalStatusRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.InternalStatusService;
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
 * REST controller for InternalStatus management.
 *
 * <p>
 * Provides endpoints for CRUD operations on internal statuses (reference data).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials/internal-statuses")
@RequiredArgsConstructor
public class InternalStatusController {

    private final InternalStatusService service;

    /**
     * Creates a new internal status.
     *
     * @param request the create request
     * @return 201 Created with the created internal status response
     */
    @PostMapping
    public ResponseEntity<InternalStatusResponse> create(@Valid @RequestBody CreateInternalStatusRequest request) {
        InternalStatusResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves an internal status by ID.
     *
     * @param id the internal status ID
     * @return 200 OK with the internal status response
     */
    @GetMapping("/{id}")
    public ResponseEntity<InternalStatusResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all internal statuses with pagination.
     *
     * @param search optional search term for filtering statuses by code or name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of internal status responses
     */
    @GetMapping
    public ResponseEntity<Page<InternalStatusResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an internal status.
     *
     * @param id the internal status ID
     * @param request the update request
     * @return 200 OK with the updated internal status response
     */
    @PutMapping("/{id}")
    public ResponseEntity<InternalStatusResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateInternalStatusRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes an internal status.
     *
     * @param id the internal status ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
