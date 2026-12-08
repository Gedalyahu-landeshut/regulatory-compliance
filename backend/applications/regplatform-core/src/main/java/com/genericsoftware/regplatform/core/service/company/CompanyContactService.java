package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.CompanyContact;
import com.genericsoftware.regplatform.core.domain.company.CompanySite;
import com.genericsoftware.regplatform.core.dto.company.CompanyContactResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyContactRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyContactRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.company.CompanyContactMapper;
import com.genericsoftware.regplatform.core.repository.company.CompanyContactRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanySiteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing company contacts.
 *
 * <p>
 * Provides CRUD operations for contacts belonging to a company's sites.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CompanyContactService {

    private final CompanyContactRepository contactRepository;
    private final CompanySiteRepository siteRepository;
    private final CompanyRepository companyRepository;

    /**
     * Retrieves all contacts for a company (across all its sites).
     *
     * @param companyId the company ID
     * @return list of contact responses with resolved site names
     * @throws ResourceNotFoundException if the company is not found
     */
    @Transactional(readOnly = true)
    public List<CompanyContactResponse> findByCompanyId(UUID companyId) {
        log.debug("Fetching contacts for company ID: {}", companyId);
        validateCompanyExists(companyId);

        List<CompanySite> sites = siteRepository.findByCompanyId(companyId);
        if (sites.isEmpty()) {
            return List.of();
        }

        List<UUID> siteIds = sites.stream().map(CompanySite::getId).toList();
        Map<UUID, String> siteNames = sites.stream().collect(Collectors.toMap(CompanySite::getId,
                site -> site.getSiteName() != null ? site.getSiteName() : site.getCity()));

        List<CompanyContact> contacts = contactRepository.findBySiteIdIn(siteIds);
        return CompanyContactMapper.toResponseList(contacts, siteNames);
    }

    /**
     * Creates a new contact for a company.
     *
     * @param companyId the company ID
     * @param request the create request
     * @return the created contact response
     * @throws ResourceNotFoundException if the company or site is not found
     */
    public CompanyContactResponse create(UUID companyId, CreateCompanyContactRequest request) {
        log.info("Creating new contact for company ID: {}", companyId);
        validateCompanyExists(companyId);

        CompanySite site = validateSiteBelongsToCompany(request.siteId(), companyId);

        CompanyContact entity = CompanyContactMapper.toEntity(request);
        CompanyContact saved = contactRepository.save(entity);

        String siteName = site.getSiteName() != null ? site.getSiteName() : site.getCity();
        log.info("Company contact created with ID: {}", saved.getId());
        return CompanyContactMapper.toResponse(saved, siteName);
    }

    /**
     * Updates a contact.
     *
     * @param companyId the company ID
     * @param contactId the contact ID
     * @param request the update request
     * @return the updated contact response
     * @throws ResourceNotFoundException if the contact is not found or doesn't belong to the company
     */
    public CompanyContactResponse update(UUID companyId, UUID contactId, UpdateCompanyContactRequest request) {
        log.info("Updating contact ID: {} for company ID: {}", contactId, companyId);

        CompanyContact entity = contactRepository.findById(contactId).orElseThrow(() -> {
            log.warn("Contact not found with ID: {}", contactId);
            return new ResourceNotFoundException("exception.company.contact.not.found.by.id", contactId);
        });

        // Validate contact belongs to company via its site
        validateSiteBelongsToCompany(entity.getSiteId(), companyId);

        // If changing siteId, validate the new site belongs to the company
        request.siteId().ifPresent(newSiteId -> {
            if (newSiteId != null) {
                validateSiteBelongsToCompany(newSiteId, companyId);
            }
        });

        CompanyContactMapper.updateEntity(request, entity);
        CompanyContact updated = contactRepository.save(entity);

        // Resolve site name for response
        CompanySite site = siteRepository.findById(updated.getSiteId()).orElse(null);
        String siteName = site != null ? (site.getSiteName() != null ? site.getSiteName() : site.getCity()) : null;

        log.info("Company contact updated with ID: {}", contactId);
        return CompanyContactMapper.toResponse(updated, siteName);
    }

    /**
     * Deletes a contact.
     *
     * @param companyId the company ID
     * @param contactId the contact ID
     * @throws ResourceNotFoundException if the contact is not found or doesn't belong to the company
     */
    public void delete(UUID companyId, UUID contactId) {
        log.info("Deleting contact ID: {} for company ID: {}", contactId, companyId);

        CompanyContact entity = contactRepository.findById(contactId).orElseThrow(() -> {
            log.warn("Contact not found with ID: {}", contactId);
            return new ResourceNotFoundException("exception.company.contact.not.found.by.id", contactId);
        });

        // Validate contact belongs to company via its site
        validateSiteBelongsToCompany(entity.getSiteId(), companyId);

        contactRepository.delete(entity);
        log.info("Company contact deleted with ID: {}", contactId);
    }

    private void validateCompanyExists(UUID companyId) {
        if (!companyRepository.existsById(companyId)) {
            log.warn("Company not found with ID: {}", companyId);
            throw new ResourceNotFoundException("exception.company.not.found.by.id", companyId);
        }
    }

    private CompanySite validateSiteBelongsToCompany(UUID siteId, UUID companyId) {
        return siteRepository.findByIdAndCompanyId(siteId, companyId).orElseThrow(() -> {
            log.warn("Site ID: {} does not belong to company ID: {}", siteId, companyId);
            return new ResourceNotFoundException("exception.company.contact.site.not.belongs.to.company", siteId,
                    companyId);
        });
    }
}
