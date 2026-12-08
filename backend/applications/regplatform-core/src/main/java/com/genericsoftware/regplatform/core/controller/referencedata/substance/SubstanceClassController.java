package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceClassResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceClassRequest;
import com.genericsoftware.regplatform.core.service.referencedata.substance.SubstanceClassService;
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
 * REST controller for SubstanceClass management.
 *
 * <p>
 * Provides endpoints for CRUD operations on substance classes.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/substance/class")
@RequiredArgsConstructor
public class SubstanceClassController {

    private final SubstanceClassService service;

    /**
     * Creates a new class.
     *
     * @param request the create request
     * @return 201 Created with the created class response
     */
    @PostMapping
    public ResponseEntity<SubstanceClassResponse> create(@Valid @RequestBody CreateSubstanceClassRequest request) {
        SubstanceClassResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a class by ID.
     *
     * @param id the class ID
     * @return 200 OK with the class response
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubstanceClassResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all classes with pagination.
     *
     * @param search optional search term for filtering classes by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of class responses
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceClassResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates a class.
     *
     * @param id the class ID
     * @param request the update request
     * @return 200 OK with the updated class response
     */
    @PutMapping("/{id}")
    public ResponseEntity<SubstanceClassResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceClassRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a class.
     *
     * @param id the class ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
