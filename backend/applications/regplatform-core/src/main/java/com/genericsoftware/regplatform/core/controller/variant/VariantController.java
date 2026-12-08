package com.genericsoftware.regplatform.core.controller.variant;

import com.genericsoftware.regplatform.core.dto.variant.CreateVariantRequest;
import com.genericsoftware.regplatform.core.dto.variant.UpdateVariantRequest;
import com.genericsoftware.regplatform.core.dto.variant.VariantResponse;
import com.genericsoftware.regplatform.core.dto.variant.VariantSearchCriteria;
import com.genericsoftware.regplatform.core.service.variant.VariantService;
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
 * REST controller for Variant management - level 2 of the Formulation hierarchy ({@code Project &gt; Variant &gt;
 * Formula &gt; Batch}).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/variants")
@RequiredArgsConstructor
public class VariantController {

    private final VariantService variantService;

    @PostMapping
    public ResponseEntity<VariantResponse> create(@Valid @RequestBody CreateVariantRequest request) {
        VariantResponse response = variantService.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VariantResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(variantService.findById(id));
    }

    /**
     * Searches variants with filters, backing the Variants list under a Project.
     *
     * @param projectId filter to variants belonging to a single project, nullable
     * @param search free-text search matched against variant name and code, nullable
     * @param pageable pagination parameters
     * @return 200 OK with the matching variants
     */
    @GetMapping("/search")
    public ResponseEntity<Page<VariantResponse>> search(@RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        VariantSearchCriteria criteria =
                new VariantSearchCriteria(Optional.ofNullable(projectId), Optional.ofNullable(search));
        return ResponseEntity.ok(variantService.search(criteria, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VariantResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateVariantRequest request) {
        return ResponseEntity.ok(variantService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        variantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
