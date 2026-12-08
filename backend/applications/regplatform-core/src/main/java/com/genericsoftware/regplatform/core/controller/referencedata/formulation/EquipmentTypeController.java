package com.genericsoftware.regplatform.core.controller.referencedata.formulation;

import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.formulation.EquipmentTypeService;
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
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for equipment types reference data.
 *
 * <p>
 * Authenticated like every other {@code /v1} endpoint; it adds no access rule of its own.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/equipment-types")
@RequiredArgsConstructor
public class EquipmentTypeController {

    private final EquipmentTypeService service;

    /**
     * Creates equipment types.
     *
     * @param request the creation request
     * @return 201 Created with the created resource and a Location header
     */
    @PostMapping
    public ResponseEntity<EquipmentTypeResponse> create(@Valid @RequestBody CreateEquipmentTypeRequest request) {
        EquipmentTypeResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentTypeResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    /**
     * Lists equipment types, paginated.
     *
     * @param search optional case-insensitive search term
     * @param pageable the pagination parameters, sorted by name by default
     * @return 200 OK with a page
     */
    @GetMapping
    public ResponseEntity<Page<EquipmentTypeResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(Optional.ofNullable(search), pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateEquipmentTypeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
