package com.genericsoftware.regplatform.core.controller.company;

import com.genericsoftware.regplatform.core.dto.company.CompanySiteResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanySiteRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanySiteRequest;
import com.genericsoftware.regplatform.core.service.company.CompanySiteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for Company Site management.
 *
 * <p>
 * Provides endpoints for CRUD operations on sites nested under a company.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/companies/{companyId}/sites")
@RequiredArgsConstructor
public class CompanySiteController {

    private final CompanySiteService siteService;

    /**
     * Retrieves all sites for a company.
     *
     * @param companyId the company ID
     * @return 200 OK with list of site responses
     */
    @GetMapping
    public ResponseEntity<List<CompanySiteResponse>> findByCompanyId(@PathVariable UUID companyId) {
        return ResponseEntity.ok(siteService.findByCompanyId(companyId));
    }

    /**
     * Creates a new site for a company.
     *
     * @param companyId the company ID
     * @param request the create request
     * @return 201 Created with the created site response
     */
    @PostMapping
    public ResponseEntity<CompanySiteResponse> create(@PathVariable UUID companyId,
            @Valid @RequestBody CreateCompanySiteRequest request) {
        CompanySiteResponse response = siteService.create(companyId, request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Updates a site.
     *
     * @param companyId the company ID
     * @param id the site ID
     * @param request the update request
     * @return 200 OK with the updated site response
     */
    @PutMapping("/{id}")
    public ResponseEntity<CompanySiteResponse> update(@PathVariable UUID companyId, @PathVariable UUID id,
            @Valid @RequestBody UpdateCompanySiteRequest request) {
        return ResponseEntity.ok(siteService.update(companyId, id, request));
    }

    /**
     * Deletes a site.
     *
     * @param companyId the company ID
     * @param id the site ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID companyId, @PathVariable UUID id) {
        siteService.delete(companyId, id);
        return ResponseEntity.noContent().build();
    }
}
