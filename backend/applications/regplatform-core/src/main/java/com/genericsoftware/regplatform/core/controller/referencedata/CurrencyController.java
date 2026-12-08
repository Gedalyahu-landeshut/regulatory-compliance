package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateCurrencyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CurrencyResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateCurrencyRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.CurrencyService;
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

/**
 * REST controller for Currency reference data management.
 *
 * <p>
 * Provides endpoints for CRUD operations on currencies and a lightweight active-only list for use in forms.
 *
 * <p>
 * Base path: /v1/reference-data/currencies
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/currencies")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService service;

    /**
     * Creates a new currency.
     *
     * @param request the create request
     * @return 201 Created with the created currency response
     */
    @PostMapping
    public ResponseEntity<CurrencyResponse> create(@Valid @RequestBody CreateCurrencyRequest request) {
        CurrencyResponse response = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{code}").buildAndExpand(response.code())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a currency by its ISO 4217 code.
     *
     * @param code the currency code
     * @return 200 OK with the currency response
     */
    @GetMapping("/{code}")
    public ResponseEntity<CurrencyResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(service.findByCode(code));
    }

    /**
     * Retrieves all currencies with optional search filter and pagination.
     *
     * @param search optional search term for filtering by code or name (case-insensitive)
     * @param pageable the pagination information
     * @return 200 OK with a page of currency responses
     */
    @GetMapping
    public ResponseEntity<Page<CurrencyResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "code", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(Optional.ofNullable(search), pageable));
    }

    /**
     * Retrieves all active currencies (lightweight, no pagination).
     *
     * <p>
     * Intended for use in dropdowns and select forms.
     *
     * @return 200 OK with list of active currencies
     */
    @GetMapping("/active")
    public ResponseEntity<List<CurrencyResponse>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    /**
     * Updates a currency.
     *
     * <p>
     * The currency code (primary key) is immutable and cannot be changed.
     *
     * @param code the currency code
     * @param request the update request
     * @return 200 OK with the updated currency response
     */
    @PutMapping("/{code}")
    public ResponseEntity<CurrencyResponse> update(@PathVariable String code,
            @Valid @RequestBody UpdateCurrencyRequest request) {
        return ResponseEntity.ok(service.update(code, request));
    }

    /**
     * Deletes a currency by its ISO 4217 code.
     *
     * @param code the currency code
     * @return 204 No Content
     */
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        service.delete(code);
        return ResponseEntity.noContent().build();
    }
}
