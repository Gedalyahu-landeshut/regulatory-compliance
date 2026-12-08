package com.genericsoftware.regplatform.core.controller.company;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.company.CompanyResponse;
import com.genericsoftware.regplatform.core.dto.company.CompanySearchCriteria;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyRequest;
import com.genericsoftware.regplatform.core.service.company.CompanyService;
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
import java.util.Set;
import java.util.UUID;

/**
 * REST controller for Company management.
 *
 * <p>
 * Provides endpoints for CRUD operations and search on companies.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /**
     * Creates a new company.
     *
     * @param request the create request
     * @return 201 Created with the created company response
     */
    @PostMapping
    public ResponseEntity<CompanyResponse> create(@Valid @RequestBody CreateCompanyRequest request) {
        CompanyResponse response = companyService.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a company by ID.
     *
     * @param id the company ID
     * @return 200 OK with the company response
     */
    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(companyService.findById(id));
    }

    /**
     * Searches companies by text and/or company type IDs.
     *
     * @param text search text to match against company name (case-insensitive), nullable
     * @param textOperator operator for text search (STARTS_WITH or CONTAINS), defaults to STARTS_WITH
     * @param companyTypeIds filter by company type IDs, nullable
     * @param active filter by active status, nullable
     * @param pageable pagination parameters
     * @return page of matching company responses
     */
    @GetMapping("/search")
    public ResponseEntity<Page<CompanyResponse>> search(@RequestParam(required = false) String text,
            @RequestParam(required = false) TextSearchOperator textOperator,
            @RequestParam(required = false) List<UUID> companyTypeIds, @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        CompanySearchCriteria criteria = new CompanySearchCriteria(text == null ? Optional.empty() : Optional.of(text),
                Optional.ofNullable(textOperator), companyTypeIds == null || companyTypeIds.isEmpty() ? Optional.empty()
                        : Optional.of(Set.copyOf(companyTypeIds)),
                Optional.ofNullable(active));
        return ResponseEntity.ok(companyService.search(criteria, pageable));
    }

    /**
     * Updates a company.
     *
     * @param id the company ID
     * @param request the update request
     * @return 200 OK with the updated company response
     */
    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateCompanyRequest request) {
        return ResponseEntity.ok(companyService.update(id, request));
    }

    /**
     * Deletes a company.
     *
     * @param id the company ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        companyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
