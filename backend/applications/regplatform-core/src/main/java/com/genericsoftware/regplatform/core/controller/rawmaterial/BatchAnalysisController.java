package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CancelBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CreateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.UpdateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.BatchAnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for batch analyses (MP-689).
 *
 * <p>
 * There is deliberately no class-level {@code @RequestMapping}: the three base paths the approved mock's swap markers
 * name — {@code /v1/raw-materials/{id}/batch-analyses}, {@code /v1/batches/{id}/analyses} and
 * {@code /v1/batch-analyses/{id}} — have no common prefix, and matching the markers exactly is what keeps the
 * mock-to-real flip an edit to the api function bodies alone. Four sibling controllers in this package already use the
 * same method-level form.
 *
 * <p>
 * The release-under-concession endpoint is <em>not</em> here: it returns a {@code BatchResponse} and mutates the batch,
 * so it lives on {@link BatchController} with the rest of the batch surface.
 *
 * @see BatchAnalysisService
 * @since 4.5
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class BatchAnalysisController {

    private final BatchAnalysisService service;

    /**
     * Lists every analysis recorded on any batch of a raw material, newest first, with full result rows.
     *
     * <p>
     * One read, not a summary plus a detail read: the same rows feed the batch list's Analyses column and the detail
     * panel's card stack. Not paginated — the response is scoped to one raw material's batches.
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with the analyses
     */
    @GetMapping("/v1/raw-materials/{rawMaterialId}/batch-analyses")
    public ResponseEntity<List<BatchAnalysisResponse>> listForRawMaterial(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/batch-analyses", rawMaterialId);
        return ResponseEntity.ok(service.listForRawMaterial(rawMaterialId));
    }

    /**
     * Records a new analysis on a batch.
     *
     * @param batchId the batch ID
     * @param request the analysis to record
     * @return 201 Created with the analysis and a Location header
     */
    @PostMapping("/v1/batches/{batchId}/analyses")
    public ResponseEntity<BatchAnalysisResponse> create(@PathVariable UUID batchId,
            @Valid @RequestBody CreateBatchAnalysisRequest request) {
        log.info("POST /v1/batches/{}/analyses", batchId);
        BatchAnalysisResponse response = service.create(batchId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/v1/batch-analyses/{id}")
                .buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Re-records an analysis that is still Incomplete, replacing its result rows.
     *
     * @param analysisId the analysis ID
     * @param request the replacement content
     * @return 200 OK with the updated analysis
     */
    @PutMapping("/v1/batch-analyses/{analysisId}")
    public ResponseEntity<BatchAnalysisResponse> update(@PathVariable UUID analysisId,
            @Valid @RequestBody UpdateBatchAnalysisRequest request) {
        log.info("PUT /v1/batch-analyses/{}", analysisId);
        return ResponseEntity.ok(service.update(analysisId, request));
    }

    /**
     * Cancels an analysis with a mandatory reason. The analysis stays listed and readable.
     *
     * @param analysisId the analysis ID
     * @param request the cancellation reason
     * @return 200 OK with the cancelled analysis
     */
    @PatchMapping("/v1/batch-analyses/{analysisId}/cancellation")
    public ResponseEntity<BatchAnalysisResponse> cancel(@PathVariable UUID analysisId,
            @Valid @RequestBody CancelBatchAnalysisRequest request) {
        log.info("PATCH /v1/batch-analyses/{}/cancellation", analysisId);
        return ResponseEntity.ok(service.cancel(analysisId, request));
    }
}
