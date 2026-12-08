package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.BatchSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateBatchRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for the raw material Batches &amp; Stock tab (MP-604), nested under its parent raw material.
 *
 * <p>
 * Batch mutation endpoints beyond creation live on the top-level {@link BatchController}, matching the frontend mock's
 * TODO markers ({@code /v1/batches/{id}/...}), since a batch id alone is enough to identify it once created. The
 * §5.3/§8.3 SiteCode supplier-coherence confirmation lives on {@link RawmaterialSiteCodeController} at
 * {@code /v1/raw-materials/{rawMaterialId}/site-codes/{siteId}}, matching the mock's TODO exactly.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/batches")
@RequiredArgsConstructor
public class RawmaterialBatchController {

    private final RawmaterialBatchService service;

    /**
     * Lists every batch for a raw material, with optional search/site/status filters.
     *
     * <p>
     * Expired batches are always included in the result — hiding them by default is a frontend display concern, not a
     * server-side filter.
     *
     * @param rawMaterialId the raw material ID
     * @param search optional search term matched against supplier/internal lot numbers
     * @param siteId optional site filter
     * @param statusId optional batch status filter
     * @return 200 OK with the matching batches
     */
    @GetMapping
    public ResponseEntity<List<BatchResponse>> list(@PathVariable UUID rawMaterialId,
            @RequestParam Optional<String> search, @RequestParam(name = "siteId") Optional<UUID> siteId,
            @RequestParam(name = "statusId") Optional<UUID> statusId) {
        return ResponseEntity.ok(service.list(rawMaterialId, new BatchSearchCriteria(search, siteId, statusId)));
    }

    /**
     * Retrieves a single batch scoped to its raw material.
     *
     * @param rawMaterialId the raw material ID
     * @param batchId the batch ID
     * @return 200 OK with the batch
     */
    @GetMapping("/{batchId}")
    public ResponseEntity<BatchResponse> getById(@PathVariable UUID rawMaterialId, @PathVariable UUID batchId) {
        return ResponseEntity.ok(service.getById(rawMaterialId, batchId));
    }

    /**
     * Creates a new batch for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request
     * @return 201 Created with the created batch and a Location header
     */
    @PostMapping
    public ResponseEntity<BatchResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateBatchRequest request) {
        BatchResponse response = service.create(rawMaterialId, request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

}
