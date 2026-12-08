package com.genericsoftware.regplatform.core.controller.referencedata.formulation;

import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaStatusRequest;
import com.genericsoftware.regplatform.core.service.referencedata.formulation.FormulaStatusService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for FormulaStatus admin-managed reference data (MP-612 §4.1).
 *
 * <p>
 * The seven standard rows are partially protected rather than read-only: {@link FormulaStatusService} refuses to delete
 * them or to alter their composition-lock behaviour, while their label, colour and display order remain editable.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/formulation/formula-statuses")
@RequiredArgsConstructor
public class FormulaStatusController {

    private final FormulaStatusService service;

    /**
     * Creates a custom formula status.
     *
     * @param request the create request
     * @return 201 Created with the created status and a Location header
     */
    @PostMapping
    public ResponseEntity<FormulaStatusResponse> create(@Valid @RequestBody CreateFormulaStatusRequest request) {
        FormulaStatusResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a formula status by id.
     *
     * @param id the status id
     * @return 200 OK with the status
     */
    @GetMapping("/{id}")
    public ResponseEntity<FormulaStatusResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    /**
     * Retrieves formula statuses, optionally filtered, paginated.
     *
     * @param search an optional term matched against code and label
     * @param pageable pagination and sort, defaulting to workflow presentation order
     * @return 200 OK with a page of statuses
     */
    @GetMapping
    public ResponseEntity<Page<FormulaStatusResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(Optional.ofNullable(search), pageable));
    }

    /**
     * Retrieves the active statuses in workflow order, backing the status filter and the transition picker.
     *
     * @return 200 OK with the active statuses
     */
    @GetMapping("/active")
    public ResponseEntity<List<FormulaStatusResponse>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    /**
     * Updates a formula status.
     *
     * @param id the status id
     * @param request the partial update
     * @return 200 OK with the updated status
     */
    @PutMapping("/{id}")
    public ResponseEntity<FormulaStatusResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateFormulaStatusRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a custom formula status.
     *
     * @param id the status id
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
