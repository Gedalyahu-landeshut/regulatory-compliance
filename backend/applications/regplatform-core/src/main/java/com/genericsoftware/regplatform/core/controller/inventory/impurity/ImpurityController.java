package com.genericsoftware.regplatform.core.controller.inventory.impurity;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpuritySearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRequest;
import com.genericsoftware.regplatform.core.service.inventory.impurity.ImpurityService;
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
 * REST controller for managing impurities.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/impurities")
@RequiredArgsConstructor
public class ImpurityController {

    private final ImpurityService impurityService;

    /**
     * Create a new impurity.
     *
     * @param request creation request
     * @return created impurity response DTO with 201 status and Location header
     */
    @PostMapping
    public ResponseEntity<ImpurityResponse> create(@Valid @RequestBody CreateImpurityRequest request) {
        ImpurityResponse response = impurityService.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Get impurity by ID.
     *
     * @param id impurity unique identifier
     * @return impurity response DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<ImpurityResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(impurityService.findById(id));
    }

    /**
     * List all impurities with pagination.
     *
     * @param pageable pagination parameters
     * @return page of impurity response DTOs
     */
    @GetMapping
    public ResponseEntity<Page<ImpurityResponse>> findAll(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(impurityService.findAll(pageable));
    }

    /**
     * Search impurities by text across name, CAS number, and comment fields.
     *
     * @param text search text to match against name, CAS number, or comment (case-insensitive, partial match), nullable
     * @param textOperator operator for text search (STARTS_WITH or CONTAINS), defaults to STARTS_WITH if not provided
     * @param pageable pagination parameters
     * @return page of matching impurity response DTOs
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ImpurityResponse>> search(@RequestParam(required = false) String text,
            @RequestParam(required = false) TextSearchOperator textOperator,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        ImpuritySearchCriteria criteria = new ImpuritySearchCriteria(
                text == null ? Optional.empty() : Optional.of(text), Optional.ofNullable(textOperator));
        return ResponseEntity.ok(impurityService.search(criteria, pageable));
    }

    /**
     * Update an existing impurity.
     *
     * @param id impurity unique identifier
     * @param request update request
     * @return updated impurity response DTO
     */
    @PutMapping("/{id}")
    public ResponseEntity<ImpurityResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateImpurityRequest request) {
        return ResponseEntity.ok(impurityService.update(id, request));
    }

    /**
     * Delete an impurity.
     *
     * @param id impurity unique identifier
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        impurityService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
