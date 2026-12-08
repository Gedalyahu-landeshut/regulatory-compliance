package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceFunctionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceFunctionReferenceResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceFunctionRequest;
import com.genericsoftware.regplatform.core.service.referencedata.substance.SubstanceFunctionService;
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
 * REST controller for SubstanceFunction management.
 *
 * <p>
 * Provides endpoints for CRUD operations on substance functions.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/substance/function")
@RequiredArgsConstructor
public class SubstanceFunctionController {

    private final SubstanceFunctionService service;

    /**
     * Creates a new substance function.
     *
     * @param request the create request
     * @return 201 Created with the created substance function response
     */
    @PostMapping
    public ResponseEntity<SubstanceFunctionReferenceResponse> create(
            @Valid @RequestBody CreateSubstanceFunctionRequest request) {
        SubstanceFunctionReferenceResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a substance function by ID.
     *
     * @param id the substance function ID
     * @return 200 OK with the substance function response
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubstanceFunctionReferenceResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all substance functions with pagination.
     *
     * @param search optional search term for filtering functions by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of substance function responses
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceFunctionReferenceResponse>> getAll(
            @RequestParam(required = false) String search, @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates a substance function.
     *
     * @param id the substance function ID
     * @param request the update request
     * @return 200 OK with the updated substance function response
     */
    @PutMapping("/{id}")
    public ResponseEntity<SubstanceFunctionReferenceResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceFunctionRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a substance function.
     *
     * @param id the substance function ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
