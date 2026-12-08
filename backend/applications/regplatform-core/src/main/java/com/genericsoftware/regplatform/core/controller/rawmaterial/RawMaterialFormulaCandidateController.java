package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSiteDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST endpoints serving raw materials to the formula composition grid, resolved for the formula's industrial site
 * (MP-690).
 *
 * <p>
 * Kept apart from {@code RawMaterialController} because both endpoints answer in the formula grid's shape - one
 * {@link RawmaterialSiteDataResponse} per material at ONE site - rather than in the raw-material module's.
 *
 * @see RawMaterialSiteDataService
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials")
@RequiredArgsConstructor
public class RawMaterialFormulaCandidateController {

    private final RawMaterialSiteDataService siteDataService;

    /**
     * Searches the raw materials a formula line may take at one site (AC2), ranked site-code matches first. Only
     * composition-eligible internal statuses are returned.
     *
     * <pre>
     * GET /v1/raw-materials/formula-candidates?q=aqua&amp;siteId=...
     * </pre>
     *
     * @param q the search term, matched case-insensitively; blank returns an empty list
     * @param siteId the formula's industrial site
     * @return 200 OK with the ranked candidates
     */
    @GetMapping("/formula-candidates")
    public ResponseEntity<List<RawmaterialSiteDataResponse>> searchFormulaCandidates(
            @RequestParam(required = false) String q, @RequestParam UUID siteId) {
        return ResponseEntity.ok(siteDataService.searchFormulaCandidates(q, siteId));
    }

    /**
     * Resolves a set of raw materials at one site (AC7/AC9) - one row per requested id that exists, in request order. A
     * {@code POST} because the id list is the whole material set of a formula grid.
     *
     * @param request the raw material ids and the site
     * @return 200 OK with the site data
     */
    @PostMapping("/site-data")
    public ResponseEntity<List<RawmaterialSiteDataResponse>> findSiteData(
            @Valid @RequestBody RawmaterialSiteDataRequest request) {
        return ResponseEntity.ok(siteDataService.findSiteData(request.rawMaterialIds(), request.siteId()));
    }
}
