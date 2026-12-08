package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceSearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceSearchRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceRequest;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceService;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/v1/substances")
@RequiredArgsConstructor
@Slf4j
public class SubstanceController {
    private final SubstanceService substanceService;

    @PostMapping
    public ResponseEntity<SubstanceResponse> create(@Valid @RequestBody CreateSubstanceRequest request) {
        log.info("POST /v1/substances - Creating Substance");
        SubstanceResponse response = substanceService.create(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubstanceResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/substances/{} - Retrieving Substance", id);
        return ResponseEntity.ok(substanceService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<SubstanceResponse>> findAll(@PageableDefault(size = 20, sort = {"euName", "usName"},
            direction = Sort.Direction.ASC) Pageable pageable) {
        log.debug("GET /v1/substances - Pagination: {}", pageable);
        return ResponseEntity.ok(substanceService.findAll(pageable));
    }

    @GetMapping("/allergens")
    public ResponseEntity<Page<SubstanceResponse>> findAllergens(@PageableDefault(size = 500,
            sort = {"euName", "usName"}, direction = Sort.Direction.ASC) Pageable pageable) {
        log.debug("GET /v1/substances/allergens - Retrieving allergen substances");
        return ResponseEntity.ok(substanceService.findByClassName("ALLERGEN", pageable));
    }

    @PostMapping("/search")
    public ResponseEntity<Page<SubstanceResponse>> search(@RequestBody SubstanceSearchRequest request,
            @PageableDefault(size = 20, sort = {"euName", "usName"},
                    direction = Sort.Direction.ASC) Pageable pageable) {
        log.debug(
                "POST /v1/substances/search - Searching with filters: text={}, textOperator={}, classIds={}, "
                        + "functionIds={}, familyIds={}, allergens26={}",
                request.text(), request.textOperator(), request.classIds(), request.functionIds(), request.familyIds(),
                request.allergens26());

        // Convert request to criteria (wrapping nullable fields in Optional)
        SubstanceSearchCriteria criteria =
                new SubstanceSearchCriteria(request.text() == null ? Optional.empty() : Optional.of(request.text()),
                        Optional.ofNullable(request.textOperator()),
                        request.classIds() == null ? Optional.empty() : Optional.of(request.classIds()),
                        request.functionIds() == null ? Optional.empty() : Optional.of(request.functionIds()),
                        request.familyIds() == null ? Optional.empty() : Optional.of(request.familyIds()),
                        request.allergens26() == null ? Optional.empty() : Optional.of(request.allergens26()));

        return ResponseEntity.ok(substanceService.search(criteria, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubstanceResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateSubstanceRequest request) {
        log.info("PUT /v1/substances/{} - Updating Substance", id);
        return ResponseEntity.ok(substanceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /v1/substances/{} - Deleting Substance", id);
        substanceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Retrieves raw materials that contain this substance.
     *
     * <p>
     * Currently returns an empty list as the substance-raw material relationship is not yet defined in the data model.
     * This endpoint is a placeholder for future implementation of composition/formula tracking.
     *
     * <p>
     * Example request:
     *
     * <pre>
     * GET /v1/substances/550e8400-e29b-41d4-a716-446655440000/raw-materials
     * </pre>
     *
     * @param substanceId the unique identifier of the substance
     * @return 200 OK with list of raw materials containing this substance
     */
    @GetMapping("/{substanceId}/raw-materials")
    public ResponseEntity<List<RawMaterialResponse>> getRawMaterialsBySubstance(@PathVariable UUID substanceId) {
        log.debug("GET /v1/substances/{}/raw-materials - Retrieving raw materials for substance", substanceId);
        // TODO: Implement relationship between Substance and RawMaterial
        // For now, return empty list as composition relationship is not yet defined
        return ResponseEntity.ok(List.of());
    }
}
