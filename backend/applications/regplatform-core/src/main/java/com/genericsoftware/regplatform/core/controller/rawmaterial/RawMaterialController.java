package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialRegulatoryNotesRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.GeneratedCodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialCodeHistoryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialRegulatoryNotesResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialRegulatoryNotesRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialCodeHistoryService;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialRegulatoryNotesService;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialPropertyService;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialService;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialSiteService;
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
 * REST controller for raw material management.
 *
 * <p>
 * Provides API endpoints for CRUD operations on raw materials with pagination and search support. All endpoints are
 * prefixed with /v1/raw-materials.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialController {
    private final RawMaterialService service;
    private final RawmaterialSiteService rawmaterialSiteService;
    private final RawMaterialPropertyService propertyService;
    private final RawMaterialCodeHistoryService codeHistoryService;
    private final RawMaterialRegulatoryNotesService regulatoryNotesService;

    /**
     * Creates a new raw material.
     *
     * <p>
     * Returns 201 Created with Location header pointing to the new resource.
     *
     * <p>
     * Example request:
     * 
     * <pre>
     * POST /v1/raw-materials
     * {
     *   "commercialName": "Glycerin USP"
     * }
     * </pre>
     *
     * @param request the creation request (must be valid)
     * @return 201 Created with the created resource and Location header
     */
    @PostMapping
    public ResponseEntity<RawMaterialResponse> create(@Valid @RequestBody CreateRawMaterialRequest request) {
        log.info("POST /v1/raw-materials - Creating raw material: {}", request.commercialName());
        RawMaterialResponse response = service.create(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a raw material by its ID.
     *
     * <p>
     * Example request:
     * 
     * <pre>
     * GET /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000
     * </pre>
     *
     * @param id the unique identifier of the raw material
     * @return 200 OK with the raw material details
     */
    @GetMapping("/{id}")
    public ResponseEntity<RawMaterialResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/raw-materials/{} - Retrieving raw material", id);
        return ResponseEntity.ok(service.findById(id));
    }

    /**
     * Retrieves all raw materials with pagination.
     *
     * <p>
     * Default pagination: 20 items per page, sorted by createdDate descending.
     *
     * <p>
     * Example requests:
     * 
     * <pre>
     * GET /v1/raw-materials
     * GET /v1/raw-materials?page=0&size=10
     * GET /v1/raw-materials?page=0&size=20&sort=commercialName,asc
     * </pre>
     *
     * @param pageable the pagination parameters
     * @return 200 OK with paginated list of raw materials
     */
    @GetMapping
    public ResponseEntity<Page<RawMaterialResponse>> findAll(
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.debug("GET /v1/raw-materials - Pagination: {}", pageable);
        return ResponseEntity.ok(service.findAll(pageable));
    }

    /**
     * Searches for raw materials with filtering and pagination.
     *
     * <p>
     * Supports partial matching (case-insensitive) on:
     * <ul>
     * <li>commercialName - Raw material commercial name</li>
     * <li>siteCode - Site code</li>
     * <li>supplierCode - Supplier code</li>
     * <li>internalStatusCode - Internal status code</li>
     * <li>rawMaterialCode - Site-specific raw material code</li>
     * </ul>
     *
     * <p>
     * When a raw material has multiple sites, it will appear as multiple rows (one per site). Raw materials without
     * sites will appear once with null site-related fields.
     *
     * <p>
     * Example requests:
     *
     * <pre>
     * GET /v1/raw-materials/search?commercialName=Glycerin
     * GET /v1/raw-materials/search?siteCode=SITE-A&supplierCode=SUP-001
     * GET /v1/raw-materials/search?commercialName=Glycerin&siteCode=SITE-A&page=0&size=10
     * </pre>
     *
     * @param commercialName optional filter for commercial name (partial match)
     * @param siteCode optional filter for site code (partial match)
     * @param supplierCode optional filter for supplier code (partial match)
     * @param internalStatusCode optional filter for internal status code (partial match)
     * @param rawMaterialCode optional filter for raw material code (partial match)
     * @param pageable the pagination parameters
     * @return 200 OK with filtered and paginated results including site-specific information
     */
    @GetMapping("/search")
    public ResponseEntity<Page<RawMaterialSearchResponse>> search(@RequestParam(required = false) String commercialName,
            @RequestParam(required = false) String siteCode, @RequestParam(required = false) String supplierCode,
            @RequestParam(required = false) String internalStatusCode,
            @RequestParam(required = false) String rawMaterialCode,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.debug(
                "GET /v1/raw-materials/search - Searching with filters: commercialName={}, siteCode={}, "
                        + "supplierCode={}, internalStatusCode={}, rawMaterialCode={}",
                commercialName, siteCode, supplierCode, internalStatusCode, rawMaterialCode);

        RawMaterialSearchCriteria criteria = new RawMaterialSearchCriteria(Optional.ofNullable(commercialName),
                Optional.ofNullable(siteCode), Optional.ofNullable(supplierCode),
                Optional.ofNullable(internalStatusCode), Optional.ofNullable(rawMaterialCode), Optional.empty(), // preset
                Optional.empty(), // globalSearch
                Optional.empty(), // chemicalCategoryId
                Optional.empty(), // productTypeId
                Optional.empty(), // launchDateFrom
                Optional.empty() // launchDateTo
        );

        return ResponseEntity.ok(service.search(criteria, pageable));
    }

    /**
     * Updates an existing raw material.
     *
     * <p>
     * Supports partial updates: only fields present in the request are updated.
     *
     * <p>
     * Example request:
     * 
     * <pre>
     * PUT /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000
     * {
     *   "commercialName": "Glycerin USP Grade"
     * }
     * </pre>
     *
     * @param id the ID of the raw material to update
     * @param request the update request with optional fields
     * @return 200 OK with the updated resource
     */
    @PutMapping("/{id}")
    public ResponseEntity<RawMaterialResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateRawMaterialRequest request) {
        log.info("PUT /v1/raw-materials/{} - Updating raw material", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a raw material by its ID.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * DELETE /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000
     * </pre>
     *
     * @param id the ID of the raw material to delete
     * @return 204 No Content on success
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /v1/raw-materials/{} - Deleting raw material", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================
    // Property Management Endpoints
    // =====================================

    /**
     * Adds a property definition to a raw material.
     *
     * <p>
     * Creates a property assignment linking the raw material to a property definition. Returns 201 Created with
     * Location header.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * POST /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/properties
     * Content-Type: application/json
     *
     * {
     *   "rawMaterialId": "550e8400-e29b-41d4-a716-446655440000",
     *   "propertyDefinitionId": "550e8400-e29b-41d4-a716-446655440001"
     * }
     * </pre>
     *
     * @param id the ID of the raw material
     * @param request the property assignment request
     * @return 201 Created with the created property assignment and Location header
     */
    @PostMapping("/{id}/properties")
    public ResponseEntity<RawMaterialPropertyResponse> addProperty(@PathVariable UUID id,
            @Valid @RequestBody CreateRawMaterialPropertyRequest request) {
        log.info("POST /v1/raw-materials/{}/properties - Adding property to raw material", id);
        RawMaterialPropertyResponse response = propertyService.create(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{propertyDefinitionId}")
                .buildAndExpand(response.propertyDefinitionId()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves all properties assigned to a raw material.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * GET /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/properties
     * </pre>
     *
     * @param id the ID of the raw material
     * @return 200 OK with list of properties assigned to the raw material
     */
    @GetMapping("/{id}/properties")
    public ResponseEntity<java.util.List<RawMaterialPropertyResponse>> getProperties(@PathVariable UUID id) {
        log.debug("GET /v1/raw-materials/{}/properties - Retrieving properties", id);
        return ResponseEntity.ok(propertyService.findByRawMaterialId(id));
    }

    /**
     * Retrieves a specific property assignment for a raw material.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * GET /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/properties/550e8400-e29b-41d4-a716-446655440001
     * </pre>
     *
     * @param id the ID of the raw material
     * @param propertyDefinitionId the ID of the property definition
     * @return 200 OK with the property assignment details
     */
    @GetMapping("/{id}/properties/{propertyDefinitionId}")
    public ResponseEntity<RawMaterialPropertyResponse> getProperty(@PathVariable UUID id,
            @PathVariable UUID propertyDefinitionId) {
        log.debug("GET /v1/raw-materials/{}/properties/{} - Retrieving property", id, propertyDefinitionId);
        return ResponseEntity.ok(propertyService.findById(id, propertyDefinitionId));
    }

    /**
     * Removes a property definition from a raw material.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * DELETE /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/properties/550e8400-e29b-41d4-a716-446655440001
     * </pre>
     *
     * @param id the ID of the raw material
     * @param propertyDefinitionId the ID of the property definition to remove
     * @return 204 No Content on success
     */
    @DeleteMapping("/{id}/properties/{propertyDefinitionId}")
    public ResponseEntity<Void> removeProperty(@PathVariable UUID id, @PathVariable UUID propertyDefinitionId) {
        log.info("DELETE /v1/raw-materials/{}/properties/{} - Removing property from raw material", id,
                propertyDefinitionId);
        propertyService.delete(id, propertyDefinitionId);
        return ResponseEntity.noContent().build();
    }

    // =====================================
    // Code History Endpoints
    // =====================================

    /**
     * Retrieves the code change history for a raw material across all sites.
     *
     * <p>
     * Returns a paginated list of code changes, with most recent changes first. Each record shows the previous code
     * value that was replaced, the site where it changed, who made the change, and when.
     *
     * <p>
     * Default pagination: 20 items per page, sorted by createdDate descending.
     *
     * <p>
     * Example requests:
     *
     * <pre>
     * GET /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/code-history
     * GET /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/code-history?page=0&size=10
     * </pre>
     *
     * @param id the ID of the raw material
     * @param pageable the pagination parameters
     * @return 200 OK with paginated list of code history records
     */
    @GetMapping("/{id}/code-history")
    public ResponseEntity<Page<RawMaterialCodeHistoryResponse>> getCodeHistory(@PathVariable UUID id,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.debug("GET /v1/raw-materials/{}/code-history - Retrieving code history", id);
        return ResponseEntity.ok(codeHistoryService.getCodeHistory(id, pageable));
    }

    // =====================================
    // Regulatory Notes Endpoints
    // =====================================

    /**
     * Creates a new regulatory note for a raw material.
     *
     * <p>
     * Returns 201 Created with Location header pointing to the new resource.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * POST /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/regulatory-notes
     * {
     *   "rawmaterialId": "550e8400-e29b-41d4-a716-446655440000",
     *   "notes": "Special handling required - refer to regulatory documentation"
     * }
     * </pre>
     *
     * @param id the ID of the raw material (path variable)
     * @param request the create request with rawmaterialId and notes
     * @return 201 Created with the created notes and Location header
     */
    @PostMapping("/{id}/regulatory-notes")
    public ResponseEntity<RawMaterialRegulatoryNotesResponse> createRegulatoryNotes(@PathVariable UUID id,
            @Valid @RequestBody CreateRawMaterialRegulatoryNotesRequest request) {
        log.info("POST /v1/raw-materials/{}/regulatory-notes - Creating regulatory notes", id);
        RawMaterialRegulatoryNotesResponse response = regulatoryNotesService.create(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{notesId}").buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves regulatory notes by their ID.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * GET /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/regulatory-notes/550e8400-e29b-41d4-a716-446655440002
     * </pre>
     *
     * @param id the ID of the raw material
     * @param notesId the ID of the regulatory notes
     * @return 200 OK with the regulatory notes details
     */
    @GetMapping("/{id}/regulatory-notes/{notesId}")
    public ResponseEntity<RawMaterialRegulatoryNotesResponse> getRegulatoryNotes(@PathVariable UUID id,
            @PathVariable UUID notesId) {
        log.debug("GET /v1/raw-materials/{}/regulatory-notes/{} - Retrieving regulatory notes", id, notesId);
        return ResponseEntity.ok(regulatoryNotesService.getById(notesId));
    }

    /**
     * Retrieves regulatory notes for a raw material.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * GET /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/regulatory-notes
     * </pre>
     *
     * @param id the ID of the raw material
     * @return 200 OK with the regulatory notes for the raw material
     */
    @GetMapping("/{id}/regulatory-notes")
    public ResponseEntity<RawMaterialRegulatoryNotesResponse> getRawMaterialRegulatoryNotes(@PathVariable UUID id) {
        log.debug("GET /v1/raw-materials/{}/regulatory-notes - Retrieving regulatory notes", id);
        return ResponseEntity.ok(regulatoryNotesService.getByRawmaterial(id));
    }

    /**
     * Updates regulatory notes by their ID.
     *
     * <p>
     * Supports partial updates: only fields present in the request are updated.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * PUT /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/regulatory-notes/550e8400-e29b-41d4-a716-446655440002
     * {
     *   "notes": "Updated regulatory notes content"
     * }
     * </pre>
     *
     * @param id the ID of the raw material
     * @param notesId the ID of the regulatory notes to update
     * @param request the update request with optional fields
     * @return 200 OK with the updated regulatory notes
     */
    @PutMapping("/{id}/regulatory-notes/{notesId}")
    public ResponseEntity<RawMaterialRegulatoryNotesResponse> updateRegulatoryNotes(@PathVariable UUID id,
            @PathVariable UUID notesId, @Valid @RequestBody UpdateRawMaterialRegulatoryNotesRequest request) {
        log.info("PUT /v1/raw-materials/{}/regulatory-notes/{} - Updating regulatory notes", id, notesId);
        return ResponseEntity.ok(regulatoryNotesService.update(notesId, request));
    }

    /**
     * Deletes regulatory notes by their ID.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * DELETE /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/regulatory-notes/550e8400-e29b-41d4-a716-446655440002
     * </pre>
     *
     * @param id the ID of the raw material
     * @param notesId the ID of the regulatory notes to delete
     * @return 204 No Content on success
     */
    @DeleteMapping("/{id}/regulatory-notes/{notesId}")
    public ResponseEntity<Void> deleteRegulatoryNotes(@PathVariable UUID id, @PathVariable UUID notesId) {
        log.info("DELETE /v1/raw-materials/{}/regulatory-notes/{} - Deleting regulatory notes", id, notesId);
        regulatoryNotesService.deleteById(notesId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes regulatory notes for a raw material.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * DELETE /v1/raw-materials/550e8400-e29b-41d4-a716-446655440000/regulatory-notes
     * </pre>
     *
     * @param id the ID of the raw material
     * @return 204 No Content on success
     */
    @DeleteMapping("/{id}/regulatory-notes")
    public ResponseEntity<Void> deleteRegulatoryNotesByRawmaterial(@PathVariable UUID id) {
        log.info("DELETE /v1/raw-materials/{}/regulatory-notes - Deleting regulatory notes", id);
        regulatoryNotesService.deleteByRawmaterial(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Generates a code preview without persisting it.
     *
     * <p>
     * Generates an incrementally numbered code with the format SAMP-XXXX without creating associations or persisting
     * data. Useful for suggesting codes during raw material creation. For example: SAMP-8156, SAMP-8157, etc.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST / v1 / raw - materials / generate - code - preview
     * </pre>
     *
     * @return 200 OK with the suggested code
     */
    @PostMapping("/generate-code-preview")
    public ResponseEntity<GeneratedCodeResponse> generateCodePreview() {
        log.info("POST /v1/raw-materials/generate-code-preview - Generating code preview");
        GeneratedCodeResponse response = rawmaterialSiteService.generateCodePreview();
        return ResponseEntity.ok(response);
    }
}
