package com.genericsoftware.regplatform.core.controller.brand;

import com.genericsoftware.regplatform.core.dto.brand.BrandContactResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandContactRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandContactRequest;
import com.genericsoftware.regplatform.core.service.brand.BrandContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for brand contacts as a subresource of brand.
 *
 * <p>
 * Base path: /v1/brands/{brandId}/contacts
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/brands/{brandId}/contacts")
@RequiredArgsConstructor
public class BrandContactController {

    private final BrandContactService service;

    @GetMapping
    public ResponseEntity<List<BrandContactResponse>> findByBrand(@PathVariable UUID brandId) {
        return ResponseEntity.ok(service.findByBrandId(brandId));
    }

    @PostMapping
    public ResponseEntity<BrandContactResponse> create(@PathVariable UUID brandId,
            @Valid @RequestBody CreateBrandContactRequest request) {
        BrandContactResponse response = service.create(brandId, request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{contactId}")
    public ResponseEntity<BrandContactResponse> update(@PathVariable UUID brandId, @PathVariable UUID contactId,
            @Valid @RequestBody UpdateBrandContactRequest request) {
        return ResponseEntity.ok(service.update(brandId, contactId, request));
    }

    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> delete(@PathVariable UUID brandId, @PathVariable UUID contactId) {
        service.delete(brandId, contactId);
        return ResponseEntity.noContent().build();
    }
}
