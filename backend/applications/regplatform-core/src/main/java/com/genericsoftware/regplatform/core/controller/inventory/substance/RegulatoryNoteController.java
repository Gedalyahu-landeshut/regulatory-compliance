package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.CreateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.dto.inventory.RegulatoryNoteResponse;
import com.genericsoftware.regplatform.core.dto.inventory.UpdateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.service.inventory.RegulatoryNoteService;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller for managing regulatory notes on substances.
 *
 * <p>
 * Provides endpoints for CRUD operations on regulatory notes with pagination support.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/notes")
@RequiredArgsConstructor
public class RegulatoryNoteController {

    private final RegulatoryNoteService service;

    /**
     * Creates a new regulatory note.
     *
     * @param substanceId the substance ID
     * @param request the create request
     * @return 201 Created with the created note response and Location header
     */
    @PostMapping
    public ResponseEntity<RegulatoryNoteResponse> create(@PathVariable UUID substanceId,
            @Valid @RequestBody CreateRegulatoryNoteRequest request) {
        RegulatoryNoteResponse response = service.create(substanceId, request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.getId()).toUri())
                .body(response);
    }

    /**
     * Retrieves notes for a substance with pagination.
     *
     * @param substanceId the substance ID
     * @param pageable the pagination information
     * @return 200 OK with a page of note responses
     */
    @GetMapping
    public ResponseEntity<Page<RegulatoryNoteResponse>> getAll(@PathVariable UUID substanceId,
            @PageableDefault(size = 10, sort = "createdDate",
                    direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getAll(substanceId, pageable));
    }

    /**
     * Retrieves a specific note by ID.
     *
     * @param substanceId the substance ID
     * @param noteId the note ID
     * @return 200 OK with the note response
     */
    @GetMapping("/{noteId}")
    public ResponseEntity<RegulatoryNoteResponse> getById(@PathVariable UUID substanceId, @PathVariable UUID noteId) {
        return ResponseEntity.ok(service.getById(noteId));
    }

    /**
     * Updates a regulatory note.
     *
     * @param substanceId the substance ID
     * @param noteId the note ID
     * @param request the update request
     * @return 200 OK with the updated note response
     */
    @PutMapping("/{noteId}")
    public ResponseEntity<RegulatoryNoteResponse> update(@PathVariable UUID substanceId, @PathVariable UUID noteId,
            @Valid @RequestBody UpdateRegulatoryNoteRequest request) {
        return ResponseEntity.ok(service.update(noteId, request));
    }

    /**
     * Deletes a regulatory note.
     *
     * @param substanceId the substance ID
     * @param noteId the note ID
     * @return 204 No Content
     */
    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> delete(@PathVariable UUID substanceId, @PathVariable UUID noteId) {
        service.delete(noteId);
        return ResponseEntity.noContent().build();
    }
}
