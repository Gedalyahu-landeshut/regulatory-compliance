package com.genericsoftware.regplatform.core.controller.inventory.impurity;

import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.service.inventory.impurity.ImpurityRestrictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
 * REST controller for managing impurity restrictions.
 *
 * <p>
 * Nested under /v1/impurities/{impurityId}/restrictions
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/impurities/{impurityId}/restrictions")
@RequiredArgsConstructor
@Slf4j
public class ImpurityRestrictionController {

    private final ImpurityRestrictionService impurityRestrictionService;

    /**
     * Create a new impurity restriction.
     *
     * <p>
     * Supports both simplified and advanced modes based on request fields.
     *
     * @param impurityId impurity unique identifier
     * @param request creation request
     * @return created impurity restriction response DTO with 201 status and Location header
     */
    @PostMapping
    public ResponseEntity<ImpurityRestrictionResponse> create(@PathVariable UUID impurityId,
            @Valid @RequestBody CreateImpurityRestrictionRequest request) {
        ImpurityRestrictionResponse response = impurityRestrictionService.create(impurityId, request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * List all restrictions for an impurity with optional filters, pagination, and sorting.
     *
     * @param impurityId impurity unique identifier
     * @param restrictionListId optional restriction list filter
     * @param search optional search term for comment field (case-insensitive)
     * @param pageable pagination and sorting parameters (default: sort by restrictionList.name ASC, size 20)
     * @return page of impurity restriction response DTOs
     */
    @GetMapping
    public ResponseEntity<Page<ImpurityRestrictionResponse>> findAllByImpurityId(@PathVariable UUID impurityId,
            @RequestParam(required = false) UUID restrictionListId, @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "restrictionList.name",
                    direction = Sort.Direction.ASC) Pageable pageable) {
        log.debug("GET /v1/impurities/{}/restrictions - restrictionListId: {}, search: {}, pageable: {}", impurityId,
                restrictionListId, search, pageable);
        return ResponseEntity.ok(impurityRestrictionService.findAllByImpurityId(impurityId,
                Optional.ofNullable(restrictionListId), Optional.ofNullable(search), pageable));
    }

    /**
     * Get a specific restriction by ID.
     *
     * @param impurityId impurity unique identifier
     * @param id restriction unique identifier
     * @return impurity restriction response DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<ImpurityRestrictionResponse> findById(@PathVariable UUID impurityId, @PathVariable UUID id) {
        return ResponseEntity.ok(impurityRestrictionService.findById(impurityId, id));
    }

    /**
     * Update an existing restriction.
     *
     * @param impurityId impurity unique identifier
     * @param id restriction unique identifier
     * @param request update request
     * @return updated impurity restriction response DTO
     */
    @PutMapping("/{id}")
    public ResponseEntity<ImpurityRestrictionResponse> update(@PathVariable UUID impurityId, @PathVariable UUID id,
            @Valid @RequestBody UpdateImpurityRestrictionRequest request) {
        return ResponseEntity.ok(impurityRestrictionService.update(impurityId, id, request));
    }

    /**
     * Delete a restriction.
     *
     * @param impurityId impurity unique identifier
     * @param id restriction unique identifier
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID impurityId, @PathVariable UUID id) {
        impurityRestrictionService.delete(impurityId, id);
        return ResponseEntity.noContent().build();
    }
}
