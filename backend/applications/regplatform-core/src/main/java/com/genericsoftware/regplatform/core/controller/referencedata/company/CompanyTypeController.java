package com.genericsoftware.regplatform.core.controller.referencedata.company;

import com.genericsoftware.regplatform.core.dto.referencedata.company.CompanyTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.company.CreateCompanyTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.company.UpdateCompanyTypeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.company.CompanyTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for CompanyType reference data management.
 *
 * <p>
 * Provides endpoints for CRUD operations on company types and a lightweight active-only list for use in forms.
 *
 * <p>
 * Base path: /v1/reference-data/companies/company-types
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/companies/company-types")
@RequiredArgsConstructor
public class CompanyTypeController {

    private final CompanyTypeService service;

    /**
     * Creates a new company type.
     *
     * @param request the create request
     * @return 201 Created with the created company type response
     */
    @PostMapping
    public ResponseEntity<CompanyTypeResponse> create(@Valid @RequestBody CreateCompanyTypeRequest request) {
        CompanyTypeResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a company type by ID.
     *
     * @param id the company type ID
     * @return 200 OK with the company type response
     */
    @GetMapping("/{id}")
    public ResponseEntity<CompanyTypeResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    /**
     * Retrieves all company types with optional search filter and pagination.
     *
     * @param search optional search term for filtering by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of company type responses
     */
    @GetMapping
    public ResponseEntity<Page<CompanyTypeResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(Optional.ofNullable(search), pageable));
    }

    /**
     * Retrieves all active company types (lightweight, no pagination).
     *
     * <p>
     * Intended for use in dropdowns and multi-select forms.
     *
     * <p>
     * GET /v1/reference-data/companies/company-types/active
     *
     * @return 200 OK with list of active company types
     */
    @GetMapping("/active")
    public ResponseEntity<List<CompanyTypeResponse>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    /**
     * Updates a company type.
     *
     * @param id the company type ID
     * @param request the update request
     * @return 200 OK with the updated company type response
     */
    @PutMapping("/{id}")
    public ResponseEntity<CompanyTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateCompanyTypeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a company type.
     *
     * <p>
     * Fails with 409 Conflict if the type is assigned to any company.
     *
     * @param id the company type ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
