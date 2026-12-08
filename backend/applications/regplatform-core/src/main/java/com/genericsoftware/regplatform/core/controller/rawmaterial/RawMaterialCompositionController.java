package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CompositionVersionHistoryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateCompositionRequest;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialCompositionService;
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
import java.util.UUID;

/**
 * REST controller for managing raw material compositions.
 *
 * <p>
 * Base endpoints:
 * <ul>
 * <li>POST /v1/raw-materials/{rawMaterialId}/composition - Create new composition</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/composition/active - Get active composition</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/composition/versions - List version history</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId} - Get specific version</li>
 * <li>POST /v1/raw-materials/{rawMaterialId}/composition/versions/new - Create new version</li>
 * <li>DELETE /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId} - Delete DRAFT composition</li>
 * </ul>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/composition")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialCompositionController {

    private final RawMaterialCompositionService compositionService;

    /**
     * Create a new composition version for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request with version comment
     * @return 201 Created with Location header and composition response
     */
    @PostMapping
    public ResponseEntity<CompositionResponse> createComposition(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateCompositionRequest request) {
        log.info("Creating new composition for raw material: {}", rawMaterialId);

        String createdBy = SecurityContextHelper.getCurrentUsername();
        CompositionResponse response = compositionService.createComposition(rawMaterialId, request, createdBy);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Get the active composition for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with composition response
     */
    @GetMapping("/active")
    public ResponseEntity<CompositionResponse> getActiveComposition(@PathVariable UUID rawMaterialId) {
        log.info("Fetching active composition for raw material: {}", rawMaterialId);

        CompositionResponse response = compositionService.getActiveComposition(rawMaterialId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get a specific composition version by ID.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition ID
     * @return 200 OK with composition response
     */
    @GetMapping("/versions/{compositionId}")
    public ResponseEntity<CompositionResponse> getCompositionVersion(@PathVariable UUID rawMaterialId,
            @PathVariable UUID compositionId) {
        log.info("Fetching composition version: {}", compositionId);

        CompositionResponse response = compositionService.getCompositionById(compositionId);
        return ResponseEntity.ok(response);
    }

    /**
     * List version history for a raw material (paginated).
     *
     * @param rawMaterialId the raw material ID
     * @param pageable pagination info (default: 20 per page, sorted by version desc)
     * @return 200 OK with paginated version history
     */
    @GetMapping("/versions")
    public ResponseEntity<Page<CompositionVersionHistoryResponse>> getVersionHistory(@PathVariable UUID rawMaterialId,
            @PageableDefault(size = 20, sort = "versionNumber", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching version history for raw material: {}", rawMaterialId);

        Page<CompositionVersionHistoryResponse> responses =
                compositionService.getVersionHistory(rawMaterialId, pageable);
        return ResponseEntity.ok(responses);
    }

    /**
     * Create a new version from an existing composition (manual version trigger).
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param sourceCompositionId the composition to copy from
     * @param request the create request with version comment
     * @return 201 Created with new composition response
     */
    @PostMapping("/versions/{sourceCompositionId}/new")
    public ResponseEntity<CompositionResponse> createNewVersion(@PathVariable UUID rawMaterialId,
            @PathVariable UUID sourceCompositionId, @Valid @RequestBody CreateCompositionRequest request) {
        log.info("Creating new version from composition: {}", sourceCompositionId);

        String createdBy = SecurityContextHelper.getCurrentUsername();
        CompositionResponse response = compositionService.createNewVersion(sourceCompositionId, request, createdBy);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .replacePath("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}")
                .buildAndExpand(rawMaterialId, response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Delete a composition (only DRAFT compositions can be deleted).
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition to delete
     * @return 204 No Content
     */
    @DeleteMapping("/versions/{compositionId}")
    public ResponseEntity<Void> deleteComposition(@PathVariable UUID rawMaterialId, @PathVariable UUID compositionId) {
        log.info("Deleting composition: {}", compositionId);

        compositionService.deleteComposition(compositionId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Activate a composition (change status from DRAFT to ACTIVE).
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition to activate
     * @return 200 OK with updated composition response
     */
    @PutMapping("/versions/{compositionId}/activate")
    public ResponseEntity<CompositionResponse> activateComposition(@PathVariable UUID rawMaterialId,
            @PathVariable UUID compositionId) {
        log.info("Activating composition: {}", compositionId);

        compositionService.activateComposition(compositionId);
        CompositionResponse response = compositionService.getCompositionById(compositionId);

        return ResponseEntity.ok(response);
    }
}
