package com.genericsoftware.regplatform.core.controller.brand;

import com.genericsoftware.regplatform.core.dto.brand.BrandResponse;
import com.genericsoftware.regplatform.core.dto.brand.BrandSearchCriteria;
import com.genericsoftware.regplatform.core.dto.brand.BrandSummaryResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandRequest;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.service.brand.BrandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for Brand management.
 *
 * <p>
 * Base path: /v1/brands
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/brands")
@RequiredArgsConstructor
@Slf4j
public class BrandController {

    private final BrandService service;

    @PostMapping
    public ResponseEntity<BrandResponse> create(@Valid @RequestBody CreateBrandRequest request) {
        BrandResponse response = service.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrandResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<BrandSummaryResponse>> search(@RequestParam(required = false) String text,
            @RequestParam(required = false) TextSearchOperator textOperator,
            @RequestParam(required = false) UUID brandTypeId, @RequestParam(required = false) Boolean includeArchived,
            @PageableDefault(size = 20, sort = "modifiedDate", direction = Sort.Direction.DESC) Pageable pageable) {
        BrandSearchCriteria criteria =
                new BrandSearchCriteria(Optional.ofNullable(text), Optional.ofNullable(textOperator),
                        Optional.ofNullable(brandTypeId), Optional.ofNullable(includeArchived));
        return ResponseEntity.ok(service.search(criteria, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrandResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateBrandRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<BrandResponse> archive(@PathVariable UUID id) {
        return ResponseEntity.ok(service.archive(id));
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<BrandResponse> restore(@PathVariable UUID id) {
        return ResponseEntity.ok(service.restore(id));
    }

    @PostMapping("/{id}/logo")
    public ResponseEntity<BrandResponse> uploadLogo(@PathVariable UUID id, @RequestParam("file") MultipartFile file)
            throws IOException {
        return ResponseEntity.ok(service.uploadLogo(id, file));
    }

    @GetMapping("/{id}/logo")
    public ResponseEntity<Resource> downloadLogo(@PathVariable UUID id) throws IOException {
        Resource resource = service.downloadLogo(id);
        String mimeType = service.getLogoMimeType(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .contentType(MediaType.parseMediaType(mimeType)).body(resource);
    }

    @DeleteMapping("/{id}/logo")
    public ResponseEntity<Void> deleteLogo(@PathVariable UUID id) throws IOException {
        service.deleteLogo(id);
        return ResponseEntity.noContent().build();
    }
}
