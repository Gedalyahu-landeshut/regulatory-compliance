package com.genericsoftware.regplatform.core.controller.referencedata.brand;

import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.CreateBrandStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.UpdateBrandStatusRequest;
import com.genericsoftware.regplatform.core.service.referencedata.brand.BrandStatusService;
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
 * REST controller for BrandStatus reference data management.
 *
 * <p>
 * Base path: /v1/reference-data/brands/brand-statuses
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/brands/brand-statuses")
@RequiredArgsConstructor
public class BrandStatusController {

    private final BrandStatusService service;

    @PostMapping
    public ResponseEntity<BrandStatusResponse> create(@Valid @RequestBody CreateBrandStatusRequest request) {
        BrandStatusResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrandStatusResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<BrandStatusResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(Optional.ofNullable(search), pageable));
    }

    @GetMapping("/active")
    public ResponseEntity<List<BrandStatusResponse>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrandStatusResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateBrandStatusRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
