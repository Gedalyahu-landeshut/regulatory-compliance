package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.ChemicalCategoryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateChemicalCategoryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateChemicalCategoryRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.ChemicalCategoryService;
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
 * REST controller for managing chemical categories.
 *
 * @since 4.1.1
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials/chemical-categories")
@RequiredArgsConstructor
@Slf4j
public class ChemicalCategoryController {

    private final ChemicalCategoryService service;

    @PostMapping
    public ResponseEntity<ChemicalCategoryResponse> create(@Valid @RequestBody CreateChemicalCategoryRequest request) {
        log.debug("POST /v1/reference-data/raw-materials/chemical-categories");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChemicalCategoryResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/raw-materials/chemical-categories/{}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ChemicalCategoryResponse>> findAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("GET /v1/reference-data/raw-materials/chemical-categories?page={}&size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChemicalCategoryResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateChemicalCategoryRequest request) {
        log.debug("PUT /v1/reference-data/raw-materials/chemical-categories/{}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.debug("DELETE /v1/reference-data/raw-materials/chemical-categories/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
