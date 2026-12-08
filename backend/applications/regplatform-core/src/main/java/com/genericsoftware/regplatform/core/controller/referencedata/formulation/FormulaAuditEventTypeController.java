package com.genericsoftware.regplatform.core.controller.referencedata.formulation;

import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaAuditEventTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaAuditEventTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaAuditEventTypeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.formulation.FormulaAuditEventTypeService;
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
 * REST controller for FormulaAuditEventType admin-managed reference data (MP-612 §6.2).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/formulation/formula-audit-event-types")
@RequiredArgsConstructor
public class FormulaAuditEventTypeController {

    private final FormulaAuditEventTypeService service;

    /**
     * Creates a custom audit event type.
     *
     * @param request the create request
     * @return 201 Created with the created event type and a Location header
     */
    @PostMapping
    public ResponseEntity<FormulaAuditEventTypeResponse> create(
            @Valid @RequestBody CreateFormulaAuditEventTypeRequest request) {
        FormulaAuditEventTypeResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves an audit event type by id.
     *
     * @param id the event type id
     * @return 200 OK with the event type
     */
    @GetMapping("/{id}")
    public ResponseEntity<FormulaAuditEventTypeResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    /**
     * Retrieves audit event types, optionally filtered, paginated.
     *
     * @param search an optional term matched against code and label
     * @param pageable pagination and sort
     * @return 200 OK with a page of event types
     */
    @GetMapping
    public ResponseEntity<Page<FormulaAuditEventTypeResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(Optional.ofNullable(search), pageable));
    }

    /**
     * Retrieves the active audit event types.
     *
     * @return 200 OK with the active event types
     */
    @GetMapping("/active")
    public ResponseEntity<List<FormulaAuditEventTypeResponse>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    /**
     * Updates an audit event type.
     *
     * @param id the event type id
     * @param request the partial update
     * @return 200 OK with the updated event type
     */
    @PutMapping("/{id}")
    public ResponseEntity<FormulaAuditEventTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateFormulaAuditEventTypeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes an audit event type not referenced by any history entry.
     *
     * @param id the event type id
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
