package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.CompanySite;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.dto.company.CompanySiteResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanySiteRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanySiteRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.company.CompanySiteMapper;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanySiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing company sites.
 *
 * <p>
 * Provides CRUD operations for sites belonging to a company.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CompanySiteService {

    private final CompanySiteRepository siteRepository;
    private final CompanyRepository companyRepository;
    private final CountryRepository countryRepository;

    /**
     * Retrieves all sites for a company.
     *
     * @param companyId the company ID
     * @return list of site responses with resolved country names
     * @throws ResourceNotFoundException if the company is not found
     */
    @Transactional(readOnly = true)
    public List<CompanySiteResponse> findByCompanyId(UUID companyId) {
        log.debug("Fetching sites for company ID: {}", companyId);
        validateCompanyExists(companyId);

        List<CompanySite> sites = siteRepository.findByCompanyId(companyId);
        Map<String, String> countryNames = resolveCountryNames(sites);
        return CompanySiteMapper.toResponseList(sites, countryNames);
    }

    /**
     * Creates a new site for a company.
     *
     * @param companyId the company ID
     * @param request the create request
     * @return the created site response
     * @throws ResourceNotFoundException if the company or country is not found
     */
    public CompanySiteResponse create(UUID companyId, CreateCompanySiteRequest request) {
        log.info("Creating new site for company ID: {}", companyId);
        validateCompanyExists(companyId);

        Country country = validateCountryExists(request.countryCode());

        CompanySite entity = CompanySiteMapper.toEntity(request, companyId);
        CompanySite saved = siteRepository.save(entity);

        log.info("Company site created with ID: {}", saved.getId());
        return CompanySiteMapper.toResponse(saved, country.getName());
    }

    /**
     * Updates a site.
     *
     * @param companyId the company ID
     * @param siteId the site ID
     * @param request the update request
     * @return the updated site response
     * @throws ResourceNotFoundException if the site, company, or country is not found
     */
    public CompanySiteResponse update(UUID companyId, UUID siteId, UpdateCompanySiteRequest request) {
        log.info("Updating site ID: {} for company ID: {}", siteId, companyId);

        CompanySite entity = siteRepository.findByIdAndCompanyId(siteId, companyId).orElseThrow(() -> {
            log.warn("Site not found with ID: {} for company ID: {}", siteId, companyId);
            return new ResourceNotFoundException("exception.company.site.not.found.by.id", siteId);
        });

        // Validate country code if changing
        request.countryCode().ifPresent(this::validateCountryExists);

        CompanySiteMapper.updateEntity(request, entity);
        CompanySite updated = siteRepository.save(entity);

        String countryName = resolveCountryName(updated.getCountryCode());

        log.info("Company site updated with ID: {}", siteId);
        return CompanySiteMapper.toResponse(updated, countryName);
    }

    /**
     * Deletes a site.
     *
     * @param companyId the company ID
     * @param siteId the site ID
     * @throws ResourceNotFoundException if the site is not found or doesn't belong to the company
     */
    public void delete(UUID companyId, UUID siteId) {
        log.info("Deleting site ID: {} for company ID: {}", siteId, companyId);

        CompanySite entity = siteRepository.findByIdAndCompanyId(siteId, companyId).orElseThrow(() -> {
            log.warn("Site not found with ID: {} for company ID: {}", siteId, companyId);
            return new ResourceNotFoundException("exception.company.site.not.found.by.id", siteId);
        });

        siteRepository.delete(entity);
        log.info("Company site deleted with ID: {}", siteId);
    }

    private void validateCompanyExists(UUID companyId) {
        if (!companyRepository.existsById(companyId)) {
            log.warn("Company not found with ID: {}", companyId);
            throw new ResourceNotFoundException("exception.company.not.found.by.id", companyId);
        }
    }

    private Country validateCountryExists(String countryCode) {
        return countryRepository.findByCode(countryCode).orElseThrow(() -> {
            log.warn("Country not found with code: {}", countryCode);
            return new ResourceNotFoundException("exception.country.not.found.by.code", countryCode);
        });
    }

    private String resolveCountryName(String countryCode) {
        if (countryCode == null) {
            return null;
        }
        return countryRepository.findByCode(countryCode).map(Country::getName).orElse(null);
    }

    private Map<String, String> resolveCountryNames(List<CompanySite> sites) {
        Set<String> countryCodes = sites.stream().map(CompanySite::getCountryCode).collect(Collectors.toSet());
        if (countryCodes.isEmpty()) {
            return Map.of();
        }
        return countryRepository.findAllById(countryCodes).stream()
                .collect(Collectors.toMap(Country::getCode, Country::getName));
    }
}
