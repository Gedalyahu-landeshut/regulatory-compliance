package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSiteRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SiteResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSiteRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.SiteService;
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
 * REST controller for Site management.
 *
 * <p>
 * Provides endpoints for CRUD operations on sites (reference data).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/shared/sites")
@RequiredArgsConstructor
public class SiteController {

    private final SiteService service;

    /**
     * Creates a new site.
     *
     * @param request the create request
     * @return 201 Created with the created site response
     */
    @PostMapping
    public ResponseEntity<SiteResponse> create(@Valid @RequestBody CreateSiteRequest request) {
        SiteResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a site by ID.
     *
     * @param id the site ID
     * @return 200 OK with the site response
     */
    @GetMapping("/{id}")
    public ResponseEntity<SiteResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all sites with pagination.
     *
     * @param search optional search term for filtering sites by name or code (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of site responses
     */
    @GetMapping
    public ResponseEntity<Page<SiteResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates a site.
     *
     * @param id the site ID
     * @param request the update request
     * @return 200 OK with the updated site response
     */
    @PutMapping("/{id}")
    public ResponseEntity<SiteResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateSiteRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a site.
     *
     * @param id the site ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
