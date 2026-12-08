package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.impurity.CreateRestrictionListRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.RestrictionListResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.UpdateRestrictionListRequest;
import com.genericsoftware.regplatform.core.service.referencedata.ImpurityReferenceDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for impurity reference data (restriction lists).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/impurity/restriction-lists")
@RequiredArgsConstructor
public class ImpurityReferenceDataController {

    private final ImpurityReferenceDataService impurityReferenceDataService;

    /**
     * List all restriction lists with pagination.
     *
     * @param search optional search term for filtering lists by name (case-insensitive)
     * @param pageable pagination parameters
     * @return page of restriction list response DTOs
     */
    @GetMapping
    public ResponseEntity<Page<RestrictionListResponse>> findAllRestrictionLists(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(
                impurityReferenceDataService.findAllRestrictionListsFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Get restriction list by name.
     *
     * @param name restriction list name
     * @return restriction list response DTO
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<RestrictionListResponse> findRestrictionListByName(@PathVariable String name) {
        return ResponseEntity.ok(impurityReferenceDataService.findRestrictionListByName(name));
    }

    /**
     * Get restriction list by ID.
     *
     * @param id restriction list UUID
     * @return restriction list response DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<RestrictionListResponse> findRestrictionListById(@PathVariable UUID id) {
        return ResponseEntity.ok(impurityReferenceDataService.findRestrictionListById(id));
    }

    /**
     * Create a new restriction list.
     *
     * @param request creation request
     * @return created restriction list response DTO with 201 status and Location header
     */
    @PostMapping
    public ResponseEntity<RestrictionListResponse> createRestrictionList(
            @Valid @RequestBody CreateRestrictionListRequest request) {
        RestrictionListResponse response = impurityReferenceDataService.createRestrictionList(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Update an existing restriction list.
     *
     * @param id restriction list UUID
     * @param request update request
     * @return updated restriction list response DTO
     */
    @PutMapping("/{id}")
    public ResponseEntity<RestrictionListResponse> updateRestrictionList(@PathVariable UUID id,
            @Valid @RequestBody UpdateRestrictionListRequest request) {
        return ResponseEntity.ok(impurityReferenceDataService.updateRestrictionList(id, request));
    }

    /**
     * Delete a restriction list.
     *
     * @param id restriction list UUID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestrictionList(@PathVariable UUID id) {
        impurityReferenceDataService.deleteRestrictionList(id);
        return ResponseEntity.noContent().build();
    }
}
