package com.genericsoftware.regplatform.core.controller.warning;

import com.genericsoftware.regplatform.core.dto.warning.AlertLabelResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateAlertLabelRequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateAlertLabelRequest;
import com.genericsoftware.regplatform.core.service.warning.AlertLabelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing alert labels.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/alert-labels")
@RequiredArgsConstructor
@Slf4j
public class AlertLabelController {

    private final AlertLabelService service;

    @PostMapping
    public ResponseEntity<AlertLabelResponse> create(@Valid @RequestBody CreateAlertLabelRequest request) {
        log.debug("POST /v1/reference-data/alert-labels");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertLabelResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/alert-labels/{}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<AlertLabelResponse>> findAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("GET /v1/reference-data/alert-labels?page={}&size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlertLabelResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateAlertLabelRequest request) {
        log.debug("PUT /v1/reference-data/alert-labels/{}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.debug("DELETE /v1/reference-data/alert-labels/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
