package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFamilyResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFamilyRequest;
import com.genericsoftware.regplatform.core.service.referencedata.substance.SubstanceFamilyService;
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
 * REST controller for SubstanceFamily management.
 *
 * <p>
 * Provides endpoints for CRUD operations on substance families.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/substance/family")
@RequiredArgsConstructor
public class SubstanceFamilyController {

    private final SubstanceFamilyService service;

    /**
     * Creates a new substance family.
     *
     * @param request the create request
     * @return 201 Created with the created substance family response
     */
    @PostMapping
    public ResponseEntity<SubstanceFamilyResponse> create(@Valid @RequestBody CreateSubstanceFamilyRequest request) {
        SubstanceFamilyResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a substance family by ID.
     *
     * @param id the substance family ID
     * @return 200 OK with the substance family response
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubstanceFamilyResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all substance families with pagination.
     *
     * @param search optional search term for filtering families by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of substance family responses
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceFamilyResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates a substance family.
     *
     * @param id the substance family ID
     * @param request the update request
     * @return 200 OK with the updated substance family response
     */
    @PutMapping("/{id}")
    public ResponseEntity<SubstanceFamilyResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceFamilyRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a substance family.
     *
     * @param id the substance family ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
