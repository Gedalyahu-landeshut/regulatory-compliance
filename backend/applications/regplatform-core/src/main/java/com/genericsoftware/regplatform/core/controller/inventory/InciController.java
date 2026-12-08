package com.genericsoftware.regplatform.core.controller.inventory;

import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.inventory.inci.CreateInciRequest;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciResponse;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciSearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciUsageResponse;
import com.genericsoftware.regplatform.core.dto.inventory.inci.UpdateInciRequest;
import com.genericsoftware.regplatform.core.service.inventory.InciService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/v1/incis")
@RequiredArgsConstructor
@Slf4j
public class InciController {
    private final InciService inciService;

    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMINISTRATOR')")
    public ResponseEntity<InciResponse> create(@Valid @RequestBody CreateInciRequest request) {
        log.info("POST /v1/incis - Creating INCI: {}", request.name());
        InciResponse response = inciService.create(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMINISTRATOR', 'REGULATORY_AFFAIRS_SPECIALIST')")
    public ResponseEntity<InciResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/incis/{} - Retrieving INCI", id);
        return ResponseEntity.ok(inciService.findById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMINISTRATOR', 'REGULATORY_AFFAIRS_SPECIALIST')")
    public ResponseEntity<Page<InciResponse>> findAll(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        log.debug("GET /v1/incis - Pagination: {}", pageable);
        return ResponseEntity.ok(inciService.findAll(pageable));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMINISTRATOR', 'REGULATORY_AFFAIRS_SPECIALIST')")
    public ResponseEntity<Page<InciResponse>> search(@RequestParam(required = false) String text,
            @RequestParam(required = false) TextSearchOperator textOperator,
            @RequestParam(required = false) String usInventorySource,
            @RequestParam(required = false) String euInventorySource,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        log.debug("GET /v1/incis/search - text: {}, textOperator: {}, usInventorySource: {}, euInventorySource: {}",
                text, textOperator, usInventorySource, euInventorySource);
        InciSearchCriteria criteria = new InciSearchCriteria(text == null ? Optional.empty() : Optional.of(text),
                Optional.ofNullable(textOperator),
                usInventorySource == null ? Optional.empty() : Optional.of(usInventorySource),
                euInventorySource == null ? Optional.empty() : Optional.of(euInventorySource));
        return ResponseEntity.ok(inciService.search(criteria, pageable));
    }

    @GetMapping("/search/by-name")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMINISTRATOR', 'REGULATORY_AFFAIRS_SPECIALIST')")
    public ResponseEntity<Page<InciResponse>> searchByName(@RequestParam String name,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        log.debug("GET /v1/incis/search/by-name - name: {}", name);
        return ResponseEntity.ok(inciService.searchByName(name, pageable));
    }

    @GetMapping("/{id}/usage")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMINISTRATOR', 'REGULATORY_AFFAIRS_SPECIALIST')")
    public ResponseEntity<InciUsageResponse> checkUsage(@PathVariable UUID id) {
        log.debug("GET /v1/incis/{}/usage - Checking INCI usage", id);
        return ResponseEntity.ok(inciService.checkUsage(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMINISTRATOR')")
    public ResponseEntity<InciResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateInciRequest request) {
        log.info("PUT /v1/incis/{} - Updating INCI", id);
        return ResponseEntity.ok(inciService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMINISTRATOR')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /v1/incis/{} - Deleting INCI", id);
        inciService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
