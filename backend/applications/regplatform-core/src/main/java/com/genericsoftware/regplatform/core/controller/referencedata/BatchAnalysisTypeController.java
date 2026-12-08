package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.BatchAnalysisTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchAnalysisTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchAnalysisTypeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.BatchAnalysisTypeService;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

/**
 * REST controller for {@code batch_analysis_type} admin-managed reference data (MP-689).
 *
 * <p>
 * Exists so the analysis dialog's type picker reads the list from the server instead of a hardcoded two-key map: the
 * table is admin-managed, so a customer-created third type must be selectable and must render its own label.
 *
 * @since 4.5
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials/batch-analysis-types")
@RequiredArgsConstructor
public class BatchAnalysisTypeController {

    private final BatchAnalysisTypeService service;

    /**
     * Creates a new batch analysis type.
     *
     * @param request the create request
     * @return 201 Created with the analysis type and a Location header
     */
    @PostMapping
    public ResponseEntity<BatchAnalysisTypeResponse> create(
            @Valid @RequestBody CreateBatchAnalysisTypeRequest request) {
        BatchAnalysisTypeResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a batch analysis type by ID.
     *
     * @param id the analysis type ID
     * @return 200 OK with the analysis type
     */
    @GetMapping("/{id}")
    public ResponseEntity<BatchAnalysisTypeResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all batch analysis types with pagination.
     *
     * @param pageable the pagination parameters
     * @return 200 OK with a page of analysis types
     */
    @GetMapping
    public ResponseEntity<Page<BatchAnalysisTypeResponse>> getAll(
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable));
    }

    /**
     * Updates an existing batch analysis type.
     *
     * @param id the analysis type ID
     * @param request the update request
     * @return 200 OK with the updated analysis type
     */
    @PutMapping("/{id}")
    public ResponseEntity<BatchAnalysisTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateBatchAnalysisTypeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a batch analysis type that no analysis references.
     *
     * @param id the analysis type ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
