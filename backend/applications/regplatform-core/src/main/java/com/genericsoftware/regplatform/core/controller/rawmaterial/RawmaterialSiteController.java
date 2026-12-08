package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.GeneratedCodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialSiteService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

/**
 * REST controller for RawmaterialSite management.
 *
 * <p>
 * Provides endpoints for CRUD operations on raw material site associations via nested routes.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawmaterialId}/sites")
@RequiredArgsConstructor
public class RawmaterialSiteController {
    private static final Logger logger = LoggerFactory.getLogger(RawmaterialSiteController.class);

    private final RawmaterialSiteService service;

    /**
     * Creates a new raw material site association.
     *
     * @param rawmaterialId the raw material ID
     * @param request the create request
     * @return 201 Created with the created raw material site response
     */
    @PostMapping
    public ResponseEntity<RawmaterialSiteResponse> create(@PathVariable UUID rawmaterialId,
            @Valid @RequestBody CreateRawmaterialSiteRequest request) {
        RawmaterialSiteResponse response = service.create(request, rawmaterialId);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves all sites for a raw material.
     *
     * @param rawmaterialId the raw material ID
     * @return 200 OK with list of raw material site responses
     */
    @GetMapping
    public ResponseEntity<List<RawmaterialSiteResponse>> getAllByRawmaterialId(@PathVariable UUID rawmaterialId) {
        return ResponseEntity.ok(service.getAllByRawmaterialId(rawmaterialId));
    }

    /**
     * Retrieves a specific site association for a raw material.
     *
     * <p>
     * Both path variables are load-bearing: the association must belong to {@code rawmaterialId}, and one that does not
     * is reported as 404.
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the association ID
     * @return 200 OK with the raw material site response
     */
    @GetMapping("/{siteId}")
    public ResponseEntity<RawmaterialSiteResponse> getById(@PathVariable UUID rawmaterialId,
            @PathVariable UUID siteId) {
        return ResponseEntity.ok(service.getById(rawmaterialId, siteId));
    }

    /**
     * Updates a raw material site.
     *
     * <p>
     * Both path variables are load-bearing: the association must belong to {@code rawmaterialId}, and one that does not
     * is reported as 404.
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the association ID
     * @param request the update request
     * @return 200 OK with the updated raw material site response
     */
    @PutMapping("/{siteId}")
    public ResponseEntity<RawmaterialSiteResponse> update(@PathVariable UUID rawmaterialId, @PathVariable UUID siteId,
            @Valid @RequestBody UpdateRawmaterialSiteRequest request) {
        return ResponseEntity.ok(service.update(rawmaterialId, siteId, request));
    }

    /**
     * Deletes a raw material site.
     *
     * <p>
     * Both path variables are load-bearing: the association must belong to {@code rawmaterialId}, and one that does not
     * is reported as 404.
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the association ID
     * @return 204 No Content
     */
    @DeleteMapping("/{siteId}")
    public ResponseEntity<Void> delete(@PathVariable UUID rawmaterialId, @PathVariable UUID siteId) {
        service.delete(rawmaterialId, siteId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Generates a temporary code for a raw material site.
     *
     * <p>
     * Generates an incrementally numbered code with the format SAMP-XXXX and automatically saves it to the Raw Material
     * Code field. For example: SAMP-8156, SAMP-8157, etc.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/raw-materials/{id}/sites/{siteId}/generate-code
     * </pre>
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the site ID
     * @return 200 OK with the generated code
     */
    @PostMapping("/{siteId}/generate-code")
    public ResponseEntity<GeneratedCodeResponse> generateCode(@PathVariable UUID rawmaterialId,
            @PathVariable UUID siteId) {
        logger.info("POST /v1/raw-materials/{}/sites/{}/generate-code - Generating code", rawmaterialId, siteId);
        GeneratedCodeResponse response = service.generateCode(rawmaterialId, siteId);
        return ResponseEntity.ok(response);
    }

}
