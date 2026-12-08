package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.OriginTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateOriginTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateOriginTypeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.OriginTypeService;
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
 * REST controller for managing origin types.
 *
 * @since 4.2.0
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials/origin-types")
@RequiredArgsConstructor
@Slf4j
public class OriginTypeController {

    private final OriginTypeService service;

    @PostMapping
    public ResponseEntity<OriginTypeResponse> create(@Valid @RequestBody CreateOriginTypeRequest request) {
        log.debug("POST /v1/reference-data/raw-materials/origin-types");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OriginTypeResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/raw-materials/origin-types/{}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<OriginTypeResponse>> findAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("GET /v1/reference-data/raw-materials/origin-types?page={}&size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OriginTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateOriginTypeRequest request) {
        log.debug("PUT /v1/reference-data/raw-materials/origin-types/{}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.debug("DELETE /v1/reference-data/raw-materials/origin-types/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
