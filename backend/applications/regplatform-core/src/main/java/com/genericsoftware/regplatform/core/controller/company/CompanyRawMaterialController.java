package com.genericsoftware.regplatform.core.controller.company;

import com.genericsoftware.regplatform.core.dto.company.CompanyRawMaterialResponse;
import com.genericsoftware.regplatform.core.service.company.CompanyRawMaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for a company's "where used" raw materials list.
 *
 * <p>
 * Provides a read-only endpoint listing every raw material where the company is listed as manufacturer or supplier.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/companies/{companyId}/raw-materials")
@RequiredArgsConstructor
public class CompanyRawMaterialController {

    private final CompanyRawMaterialService rawMaterialService;

    /**
     * Retrieves every raw material where the company is listed as manufacturer or supplier.
     *
     * @param companyId the company ID
     * @return 200 OK with list of raw material responses
     */
    @GetMapping
    public ResponseEntity<List<CompanyRawMaterialResponse>> findByCompanyId(@PathVariable UUID companyId) {
        return ResponseEntity.ok(rawMaterialService.findByCompanyId(companyId));
    }
}
