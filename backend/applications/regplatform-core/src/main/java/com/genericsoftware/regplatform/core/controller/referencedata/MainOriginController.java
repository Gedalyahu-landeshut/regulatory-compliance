package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateMainOriginRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.MainOriginResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateMainOriginRequest;
import com.genericsoftware.regplatform.core.service.referencedata.shared.MainOriginService;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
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

/**
 * REST controller for MainOrigin management.
 *
 * <p>
 * Provides endpoints for CRUD operations on main origins (reference data for raw material sourcing).
 *
 * @since 4.1.1
 */
@RestController
@RequestMapping("/v1/reference-data/main-origins")
@RequiredArgsConstructor
public class MainOriginController {

    private final MainOriginService service;

    /**
     * Creates a new main origin.
     *
     * @param request the create request
     * @return 201 Created with the created main origin response
     */
    @PostMapping
    public ResponseEntity<MainOriginResponse> create(@Valid @RequestBody CreateMainOriginRequest request) {
        MainOriginResponse response = service.create(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * Retrieves a main origin by ID.
     *
     * @param id the main origin ID
     * @return 200 OK with the main origin response
     */
    @GetMapping("/{id}")
    public ResponseEntity<MainOriginResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**
     * Retrieves all main origins with pagination.
     *
     * @param search optional search term for filtering origins by name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of main origin responses
     */
    @GetMapping
    public ResponseEntity<Page<MainOriginResponse>> getAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAllFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates a main origin.
     *
     * @param id the main origin ID
     * @param request the update request
     * @return 200 OK with the updated main origin response
     */
    @PutMapping("/{id}")
    public ResponseEntity<MainOriginResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateMainOriginRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /**
     * Deletes a main origin.
     *
     * @param id the main origin ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
