package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.dto.company.CompanyRawMaterialResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.company.CompanyRawMaterialMapper;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDescriptionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for the company "where used" raw materials list.
 *
 * <p>
 * Resolves every raw material where a company is listed as the manufacturer, the supplier (on at least one of its
 * sites), or both. Once a raw material qualifies, every site it has is returned as its own row &mdash; including sites
 * supplied by companies other than the one being viewed &mdash; so the caller sees the raw material's full site
 * breakdown.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CompanyRawMaterialService {

    private final RawMaterialRepository rawMaterialRepository;
    private final RawmaterialManufacturerRepository manufacturerRepository;
    private final RawmaterialSiteRepository siteRepository;
    private final RawMaterialDescriptionRepository descriptionRepository;
    private final CompanyRepository companyRepository;

    /**
     * Finds every raw material/site pairing for raw materials where the given company is listed as manufacturer or as
     * the supplier on at least one site.
     *
     * <p>
     * Once a raw material qualifies (company is manufacturer, or supplies at least one of its sites), every site the
     * raw material has is returned as its own row, each carrying that site's own supplier and site name &mdash;
     * including sites supplied by other companies. A raw material with no site at all produces a single row with a
     * {@code null} supplier and site name.
     *
     * @param companyId the company ID
     * @return the matching raw material/site rows, ordered by commercial name, or an empty list if none match
     * @throws ResourceNotFoundException if the company is not found
     */
    @Transactional(readOnly = true)
    public List<CompanyRawMaterialResponse> findByCompanyId(UUID companyId) {
        log.debug("Fetching where-used raw materials for company ID: {}", companyId);
        validateCompanyExists(companyId);

        List<RawMaterial> rawMaterials = rawMaterialRepository.findWhereUsedByCompanyId(companyId);
        if (rawMaterials.isEmpty()) {
            return List.of();
        }

        List<UUID> rawMaterialIds = rawMaterials.stream().map(RawMaterial::getId).toList();

        List<RawmaterialManufacturer> manufacturers = manufacturerRepository.findAllByRawmaterialIdIn(rawMaterialIds);
        List<RawmaterialSite> sites = siteRepository.findAllByRawmaterialIdIn(rawMaterialIds);
        List<RawMaterialDescription> descriptions = descriptionRepository.findAllById(rawMaterialIds);

        Map<UUID, String> companyNameById = resolveCompanyNames(manufacturers, sites);
        Map<UUID, String> manufacturerNameByRawMaterialId =
                manufacturers.stream().collect(Collectors.toMap(RawmaterialManufacturer::getRawmaterialId,
                        manufacturer -> companyNameById.get(manufacturer.getManufacturerCompanyId())));
        Map<UUID, List<RawmaterialSite>> sitesByRawMaterialId =
                sites.stream().collect(Collectors.groupingBy(RawmaterialSite::getRawmaterialId));
        Map<UUID, String> productTypeNameByRawMaterialId =
                descriptions.stream().filter(description -> description.getProductType() != null)
                        .collect(Collectors.toMap(RawMaterialDescription::getRawMaterialId,
                                description -> description.getProductType().getName()));

        List<CompanyRawMaterialResponse> responses = new ArrayList<>();
        for (RawMaterial rawMaterial : rawMaterials) {
            String manufacturerName = manufacturerNameByRawMaterialId.get(rawMaterial.getId());
            String productTypeName = productTypeNameByRawMaterialId.get(rawMaterial.getId());
            List<RawmaterialSite> rawMaterialSites = sitesByRawMaterialId.getOrDefault(rawMaterial.getId(), List.of());

            if (rawMaterialSites.isEmpty()) {
                responses.add(CompanyRawMaterialMapper.toResponse(rawMaterial, manufacturerName, null, null, null,
                        productTypeName));
                continue;
            }

            for (RawmaterialSite site : rawMaterialSites) {
                String supplierName = companyNameById.get(site.getSupplierCompanyId());
                String siteName = site.getSite() != null ? site.getSite().getName() : null;
                responses.add(CompanyRawMaterialMapper.toResponse(rawMaterial, manufacturerName, supplierName, siteName,
                        site.getRawmaterialCode(), productTypeName));
            }
        }
        return responses;
    }

    private Map<UUID, String> resolveCompanyNames(List<RawmaterialManufacturer> manufacturers,
            List<RawmaterialSite> sites) {
        Set<UUID> companyIds = new HashSet<>();
        manufacturers.forEach(manufacturer -> companyIds.add(manufacturer.getManufacturerCompanyId()));
        sites.forEach(site -> {
            if (site.getSupplierCompanyId() != null) {
                companyIds.add(site.getSupplierCompanyId());
            }
        });
        return companyRepository.findByIdIn(companyIds).stream()
                .collect(Collectors.toMap(Company::getId, Company::getName));
    }

    private void validateCompanyExists(UUID companyId) {
        if (!companyRepository.existsById(companyId)) {
            log.warn("Company not found with ID: {}", companyId);
            throw new ResourceNotFoundException("exception.company.not.found.by.id", companyId);
        }
    }
}
