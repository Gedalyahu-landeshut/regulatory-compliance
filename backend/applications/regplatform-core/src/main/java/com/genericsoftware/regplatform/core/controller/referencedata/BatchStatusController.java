package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.BatchStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchStatusRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.BatchStatusService;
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
 * REST Controller for BatchStatus admin-managed reference data endpoints (MP-647).
 *
 * <p>
 * The four standard rows are read-only through this controller: {@link BatchStatusService} rejects update/delete on
 * them with a {@code BusinessRuleException}, which {@code GlobalExceptionHandler} maps to 400.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials/batch-statuses")
@RequiredArgsConstructor
public class BatchStatusController {

    private final BatchStatusService service;

    /**
     * Creates a new custom batch status.
     *
     * @param request the create request
     * @return 201 Created with the created batch status and a Location header
     */
    @PostMapping
    public ResponseEntity<BatchStatusResponse> create(@Valid @RequestBody CreateBatchStatusRequest request) {
        BatchStatusResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a batch status by ID.
     *
     * @param id the batch status ID
     * @return 200 OK with the batch status
     */
    @GetMapping("/{id}")
    public ResponseEntity<BatchStatusResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all batch statuses with pagination.
     *
     * @param pageable the pagination parameters
     * @return 200 OK with a page of batch statuses
     */
    @GetMapping
    public ResponseEntity<Page<BatchStatusResponse>> getAll(
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable));
    }

    /**
     * Updates an existing custom batch status.
     *
     * @param id the batch status ID
     * @param request the update request
     * @return 200 OK with the updated batch status
     */
    @PutMapping("/{id}")
    public ResponseEntity<BatchStatusResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateBatchStatusRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a custom batch status.
     *
     * @param id the batch status ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
