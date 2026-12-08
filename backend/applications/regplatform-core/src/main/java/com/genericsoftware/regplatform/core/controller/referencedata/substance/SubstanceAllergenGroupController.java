package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAllergenGroupResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceAllergenGroupRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceAllergenGroupRequest;
import com.genericsoftware.regplatform.core.service.referencedata.substance.SubstanceAllergenGroupService;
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
 * REST controller for SubstanceAllergenGroup management.
 *
 * <p>
 * Provides endpoints for CRUD operations on allergen groups.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/substance/allergen-group")
@RequiredArgsConstructor
public class SubstanceAllergenGroupController {

    private final SubstanceAllergenGroupService service;

    /**
     * Creates a new allergen group.
     *
     * @param request the create request
     * @return 201 Created with the created allergen group response
     */
    @PostMapping
    public ResponseEntity<SubstanceAllergenGroupResponse> create(
            @Valid @RequestBody CreateSubstanceAllergenGroupRequest request) {
        SubstanceAllergenGroupResponse response = service.create(request);
        String location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id())
                .toUriString();
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves an allergen group by ID.
     *
     * @param id the allergen group ID
     * @return 200 OK with the allergen group response
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubstanceAllergenGroupResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all allergen groups with pagination.
     *
     * @param search optional search term for filtering groups by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of allergen group responses
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceAllergenGroupResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an allergen group.
     *
     * @param id the allergen group ID
     * @param request the update request
     * @return 200 OK with the updated allergen group response
     */
    @PutMapping("/{id}")
    public ResponseEntity<SubstanceAllergenGroupResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceAllergenGroupRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes an allergen group.
     *
     * @param id the allergen group ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
