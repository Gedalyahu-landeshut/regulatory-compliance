package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.AnalysisDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateAnalysisDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateAnalysisDefinitionRequest;
import com.genericsoftware.regplatform.core.service.referencedata.AnalysisDefinitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for analysis definition shared reference data.
 *
 * <p>
 * Analysis definitions are shared across modules and managed centrally here. Base path:
 * {@code /v1/reference-data/shared/analysis-definitions}
 * </p>
 *
 * @since 4.2
 */
@RestController
@RequestMapping("/v1/reference-data/shared/analysis-definitions")
@RequiredArgsConstructor
@Slf4j
public class AnalysisDefinitionController {

    private final AnalysisDefinitionService service;

    /**
     * Creates a new analysis definition.
     *
     * <p>
     * POST /v1/reference-data/shared/analysis-definitions
     * </p>
     *
     * @param request the creation request with validation
     * @return 201 Created with the definition response and a Location header
     */
    @PostMapping
    public ResponseEntity<AnalysisDefinitionResponse> create(
            @Valid @RequestBody CreateAnalysisDefinitionRequest request) {
        log.info("POST /v1/reference-data/shared/analysis-definitions - Creating: {}", request.name());
        AnalysisDefinitionResponse response = service.create(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves an analysis definition by ID.
     *
     * <p>
     * GET /v1/reference-data/shared/analysis-definitions/{id}
     * </p>
     *
     * @param id the definition ID
     * @return 200 OK with the definition response
     */
    @GetMapping("/{id}")
    public ResponseEntity<AnalysisDefinitionResponse> getById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/shared/analysis-definitions/{}", id);
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all analysis definitions with optional search and pagination.
     *
     * <p>
     * GET /v1/reference-data/shared/analysis-definitions
     * </p>
     *
     * @param search optional search term (filters by name, case-insensitive)
     * @param pageable pagination and sort parameters
     * @return 200 OK with a page of definition responses
     */
    @GetMapping
    public ResponseEntity<Page<AnalysisDefinitionResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        log.debug("GET /v1/reference-data/shared/analysis-definitions - search: {}", search);
        return ResponseEntity.ok(service.getAll(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an existing analysis definition.
     *
     * <p>
     * PUT /v1/reference-data/shared/analysis-definitions/{id}
     * </p>
     *
     * @param id the definition ID
     * @param request the update request
     * @return 200 OK with the updated definition response
     */
    @PutMapping("/{id}")
    public ResponseEntity<AnalysisDefinitionResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateAnalysisDefinitionRequest request) {
        log.info("PUT /v1/reference-data/shared/analysis-definitions/{}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes an analysis definition by ID.
     *
     * <p>
     * DELETE /v1/reference-data/shared/analysis-definitions/{id}
     * </p>
     *
     * @param id the definition ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /v1/reference-data/shared/analysis-definitions/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
