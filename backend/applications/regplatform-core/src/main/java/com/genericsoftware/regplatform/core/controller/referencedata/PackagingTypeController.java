package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreatePackagingTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.PackagingTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdatePackagingTypeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.PackagingTypeService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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

/**
 * REST controller for PackagingType reference data.
 *
 * <p>
 * Base path: {@code /v1/reference-data/packaging-types}
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/packaging-types")
@RequiredArgsConstructor
public class PackagingTypeController {

    private final PackagingTypeService service;

    @PostMapping
    public ResponseEntity<PackagingTypeResponse> create(@Valid @RequestBody CreatePackagingTypeRequest request) {
        PackagingTypeResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PackagingTypeResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<PackagingTypeResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "label", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(Optional.ofNullable(search), pageable));
    }

    @GetMapping("/active")
    public ResponseEntity<List<PackagingTypeResponse>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PackagingTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdatePackagingTypeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
