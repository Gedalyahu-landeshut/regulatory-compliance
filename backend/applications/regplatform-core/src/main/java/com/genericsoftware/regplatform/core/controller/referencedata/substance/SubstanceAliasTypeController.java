package com.genericsoftware.regplatform.core.controller.referencedata.substance;

import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceAliasTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceAliasTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceAliasTypeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.substance.SubstanceAliasTypeService;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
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

/**
 * REST controller for SubstanceAliasType management.
 *
 * <p>
 * Provides endpoints for CRUD operations on alias types.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/substance/alias-type")
@RequiredArgsConstructor
public class SubstanceAliasTypeController {

    private final SubstanceAliasTypeService service;

    /**
     * Creates a new alias type.
     *
     * @param request the create request
     * @return 201 Created with the created alias type response
     */
    @PostMapping
    public ResponseEntity<SubstanceAliasTypeResponse> create(
            @Valid @RequestBody CreateSubstanceAliasTypeRequest request) {
        SubstanceAliasTypeResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves an alias type by ID.
     *
     * @param id the alias type ID
     * @return 200 OK with the alias type response
     */
    @GetMapping("/{id}")
    public ResponseEntity<SubstanceAliasTypeResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all alias types with pagination.
     *
     * @param search optional search term for filtering types by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of alias type responses
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceAliasTypeResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an alias type.
     *
     * @param id the alias type ID
     * @param request the update request
     * @return 200 OK with the updated alias type response
     */
    @PutMapping("/{id}")
    public ResponseEntity<SubstanceAliasTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceAliasTypeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes an alias type.
     *
     * @param id the alias type ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
