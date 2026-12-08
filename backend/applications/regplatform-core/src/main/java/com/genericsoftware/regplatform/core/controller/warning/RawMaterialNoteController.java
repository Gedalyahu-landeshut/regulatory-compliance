package com.genericsoftware.regplatform.core.controller.warning;

import com.genericsoftware.regplatform.core.dto.warning.NoteResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateNoteRequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateNoteRequest;
import com.genericsoftware.regplatform.core.service.warning.RawMaterialNoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing raw material notes.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/note")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialNoteController {

    private final RawMaterialNoteService service;

    @PostMapping
    public ResponseEntity<NoteResponse> createOrUpdate(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateNoteRequest request) {
        log.debug("POST /v1/raw-materials/{}/note", rawMaterialId);
        NoteResponse response = service.createOrUpdate(rawMaterialId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<NoteResponse> get(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/note", rawMaterialId);
        return ResponseEntity.ok(service.getByRawMaterial(rawMaterialId));
    }

    @PutMapping
    public ResponseEntity<NoteResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateNoteRequest request) {
        log.debug("PUT /v1/raw-materials/{}/note", rawMaterialId);
        return ResponseEntity.ok(service.update(rawMaterialId, request));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId) {
        log.debug("DELETE /v1/raw-materials/{}/note", rawMaterialId);
        service.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
