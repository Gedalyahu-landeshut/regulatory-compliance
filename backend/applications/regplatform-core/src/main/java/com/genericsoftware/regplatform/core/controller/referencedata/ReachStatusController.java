package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.CreateReachStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.ReachStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.UpdateReachStatusRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.ReachStatusService;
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

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for ReachStatus reference data management.
 *
 * <p>
 * Provides endpoints for CRUD operations on REACH registration statuses.
 *
 * @since 5.1
 */
@RestController
@RequestMapping("/v1/reference-data/reach-statuses")
@RequiredArgsConstructor
@Slf4j
public class ReachStatusController {

    private final ReachStatusService service;

    /**
     * Creates a new REACH status.
     *
     * @param request the create request
     * @return 201 Created with the created REACH status response
     */
    @PostMapping
    public ResponseEntity<ReachStatusResponse> create(@Valid @RequestBody CreateReachStatusRequest request) {
        log.info("Creating new REACH status with code: {}", request.code());
        ReachStatusResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a REACH status by ID.
     *
     * @param id the REACH status ID
     * @return 200 OK with the REACH status response
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReachStatusResponse> getById(@PathVariable UUID id) {
        log.debug("Fetching REACH status with ID: {}", id);
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all REACH statuses with pagination, ordered by displayOrder.
     *
     * @param search optional search term for filtering statuses by description or code (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of REACH status responses
     */
    @GetMapping
    public ResponseEntity<Page<ReachStatusResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "displayOrder",
                    direction = org.springframework.data.domain.Sort.Direction.ASC) Pageable pageable) {
        log.debug("Fetching REACH statuses with search: {} and pagination: {}", search, pageable);
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates a REACH status.
     *
     * @param id the REACH status ID
     * @param request the update request
     * @return 200 OK with the updated REACH status response
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReachStatusResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateReachStatusRequest request) {
        log.info("Updating REACH status with ID: {}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a REACH status.
     *
     * @param id the REACH status ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Deleting REACH status with ID: {}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
