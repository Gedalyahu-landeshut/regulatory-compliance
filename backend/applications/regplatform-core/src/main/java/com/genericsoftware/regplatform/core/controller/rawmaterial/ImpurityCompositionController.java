package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.ImpurityCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.ImpurityCompositionService;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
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
 * REST controller for managing impurity compositions within raw material composition versions.
 *
 * <p>
 * Base endpoints:
 * <ul>
 * <li>POST /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities - Add impurity</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities - List impurities</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id} - Get single
 * impurity</li>
 * <li>PUT /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id} - Update impurity</li>
 * <li>DELETE /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities/{id} - Delete
 * impurity</li>
 * </ul>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/impurities")
@RequiredArgsConstructor
@Slf4j
public class ImpurityCompositionController {

    private final ImpurityCompositionService impurityCompositionService;

    /**
     * Add an impurity to a composition version.
     *
     * <p>
     * Creates a new impurity entry with concentration data in the specified composition version. The same impurity
     * cannot be added twice to the same composition.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition version ID
     * @param request the create request with impurity ID and concentration data
     * @return 201 Created with Location header and impurity composition response
     */
    @PostMapping
    public ResponseEntity<ImpurityCompositionResponse> addImpurityToComposition(@PathVariable UUID rawMaterialId,
            @PathVariable UUID compositionId, @Valid @RequestBody CreateImpurityCompositionRequest request) {
        log.info("Adding impurity to composition {} for raw material {}", compositionId, rawMaterialId);

        String createdBy = SecurityContextHelper.getCurrentUsername();
        ImpurityCompositionResponse response =
                impurityCompositionService.addImpurityToComposition(compositionId, request, createdBy);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Get all impurities for a composition version (paginated).
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition version ID
     * @param pageable pagination parameters (default: page 0, size 20, sorted by createdDate DESC)
     * @return 200 OK with paginated impurity compositions
     */
    @GetMapping
    public ResponseEntity<Page<ImpurityCompositionResponse>> getImpuritiesByComposition(
            @PathVariable UUID rawMaterialId, @PathVariable UUID compositionId,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching impurities for composition {} of raw material {}", compositionId, rawMaterialId);

        Page<ImpurityCompositionResponse> responses =
                impurityCompositionService.getImpuritiesByComposition(compositionId, pageable);

        return ResponseEntity.ok(responses);
    }

    /**
     * Get a single impurity composition entry.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition version ID (for context)
     * @param id the impurity composition entry ID
     * @return 200 OK with impurity composition response
     */
    @GetMapping("/{id}")
    public ResponseEntity<ImpurityCompositionResponse> getImpurityComposition(@PathVariable UUID rawMaterialId,
            @PathVariable UUID compositionId, @PathVariable UUID id) {
        log.info("Fetching impurity composition {} from composition {} of raw material {}", id, compositionId,
                rawMaterialId);

        ImpurityCompositionResponse response = impurityCompositionService.getImpurityCompositionById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Update an impurity composition entry.
     *
     * <p>
     * Allows partial updates to concentration data and comment. All fields are optional. The impurity reference itself
     * cannot be changed.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition version ID (for context)
     * @param id the impurity composition entry ID
     * @param request the update request with optional fields
     * @return 200 OK with updated impurity composition response
     */
    @PutMapping("/{id}")
    public ResponseEntity<ImpurityCompositionResponse> updateImpurityComposition(@PathVariable UUID rawMaterialId,
            @PathVariable UUID compositionId, @PathVariable UUID id,
            @RequestBody UpdateImpurityCompositionRequest request) {
        log.info("Updating impurity composition {} in composition {} of raw material {}", id, compositionId,
                rawMaterialId);

        String modifiedBy = SecurityContextHelper.getCurrentUsername();
        ImpurityCompositionResponse response =
                impurityCompositionService.updateImpurityComposition(id, request, modifiedBy);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete an impurity composition entry.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition version ID (for context)
     * @param id the impurity composition entry ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteImpurityComposition(@PathVariable UUID rawMaterialId,
            @PathVariable UUID compositionId, @PathVariable UUID id) {
        log.info("Deleting impurity composition {} from composition {} of raw material {}", id, compositionId,
                rawMaterialId);

        impurityCompositionService.deleteImpurityComposition(id);
        return ResponseEntity.noContent().build();
    }
}
