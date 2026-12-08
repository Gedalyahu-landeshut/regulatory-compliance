package com.genericsoftware.regplatform.core.service.brand;

import com.genericsoftware.regplatform.core.domain.brand.Brand;
import com.genericsoftware.regplatform.core.domain.brand.BrandContact;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import com.genericsoftware.regplatform.core.dto.brand.BrandResponse;
import com.genericsoftware.regplatform.core.dto.brand.BrandSearchCriteria;
import com.genericsoftware.regplatform.core.dto.brand.BrandSummaryResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.brand.BrandMapper;
import com.genericsoftware.regplatform.core.repository.brand.BrandContactRepository;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandTypeRepository;
import com.genericsoftware.regplatform.core.repository.specification.BrandSpecification;
import com.genericsoftware.regplatform.core.service.document.DocumentCoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing brands.
 *
 * <p>
 * Provides CRUD, search, archive/restore, and logo upload for brands. Archive/restore are implemented by flipping the
 * {@code brandStatus} reference to the seeded "Active" or "Archived" row resolved by name.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BrandService {

    static final String STATUS_ACTIVE = "Active";
    static final String STATUS_ARCHIVED = "Archived";

    private static final Set<String> ALLOWED_LOGO_CONTENT_TYPES = Set.of("image/png", "image/jpeg", "image/svg+xml");
    private static final long MAX_LOGO_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB

    private final BrandRepository repository;
    private final BrandContactRepository contactRepository;
    private final BrandTypeRepository brandTypeRepository;
    private final BrandStatusRepository brandStatusRepository;
    private final CompanyRepository companyRepository;
    private final DocumentCoreService documentCoreService;

    public BrandResponse create(CreateBrandRequest request) {
        log.info("Creating new brand: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("exception.duplicate.brand.name", request.name());
        }
        if (request.brandCode() != null && !request.brandCode().isBlank()
                && repository.existsByBrandCodeIgnoreCase(request.brandCode())) {
            throw new DuplicateResourceException("exception.duplicate.brand.code", request.brandCode());
        }

        BrandType type = resolveBrandType(request.brandTypeId());
        BrandStatus activeStatus = resolveStatusByName(STATUS_ACTIVE);
        Set<Company> companies = resolveCompanies(request.companyIds());

        Brand saved = repository.save(BrandMapper.toEntity(request, type, activeStatus, companies));
        log.info("Brand created with ID: {}", saved.getId());

        return BrandMapper.toResponse(saved,
                contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(saved.getId()));
    }

    @Transactional(readOnly = true)
    public BrandResponse findById(UUID id) {
        Brand entity = getBrandById(id);
        List<BrandContact> contacts = contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(id);
        return BrandMapper.toResponse(entity, contacts);
    }

    @Transactional(readOnly = true)
    public Page<BrandSummaryResponse> search(BrandSearchCriteria criteria, Pageable pageable) {
        return repository.findAll(BrandSpecification.bySearchCriteria(criteria), pageable)
                .map(BrandMapper::toSummaryResponse);
    }

    public BrandResponse update(UUID id, UpdateBrandRequest request) {
        log.info("Updating brand with ID: {}", id);

        Brand entity = getBrandById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                throw new DuplicateResourceException("exception.duplicate.brand.name", name);
            }
        });

        request.brandCode().ifPresent(code -> {
            if (code != null && !code.isBlank() && repository.existsByBrandCodeIgnoreCaseAndIdNot(code, id)) {
                throw new DuplicateResourceException("exception.duplicate.brand.code", code);
            }
        });

        BrandType resolvedType = request.brandTypeId().map(this::resolveBrandType).orElse(null);
        Set<Company> resolvedCompanies = request.companyIds().map(this::resolveCompanies).orElse(null);

        BrandMapper.updateEntity(request, entity, resolvedType, resolvedCompanies);
        Brand updated = repository.save(entity);

        return BrandMapper.toResponse(updated,
                contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(updated.getId()));
    }

    public void delete(UUID id) {
        log.info("Deleting brand with ID: {}", id);
        Brand entity = getBrandById(id);

        UUID logoId = entity.getLogoDocumentId();

        // Remove contacts explicitly (raw UUID column, not managed by JPA cascade on the entity side).
        contactRepository.deleteByBrandId(id);
        repository.delete(entity);

        if (logoId != null) {
            deleteLogoDocumentQuietly(logoId);
        }
    }

    public BrandResponse archive(UUID id) {
        log.info("Archiving brand: {}", id);
        Brand entity = getBrandById(id);
        BrandStatus archived = resolveStatusByName(STATUS_ARCHIVED);
        entity.setBrandStatus(archived);
        Brand saved = repository.save(entity);
        return BrandMapper.toResponse(saved,
                contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(saved.getId()));
    }

    public BrandResponse restore(UUID id) {
        log.info("Restoring brand: {}", id);
        Brand entity = getBrandById(id);
        BrandStatus active = resolveStatusByName(STATUS_ACTIVE);
        entity.setBrandStatus(active);
        Brand saved = repository.save(entity);
        return BrandMapper.toResponse(saved,
                contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(saved.getId()));
    }

    public BrandResponse uploadLogo(UUID id, MultipartFile file) throws IOException {
        log.info("Uploading logo for brand: {}", id);

        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("exception.brand.logo.empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_LOGO_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessRuleException("exception.brand.logo.invalid.content.type", contentType);
        }
        if (file.getSize() > MAX_LOGO_SIZE_BYTES) {
            throw new BusinessRuleException("exception.brand.logo.too.large", MAX_LOGO_SIZE_BYTES / (1024 * 1024));
        }

        Brand entity = getBrandById(id);
        UUID previousLogoId = entity.getLogoDocumentId();

        DocumentCore document = documentCoreService.createDocument("brand-" + id + "-logo", null, file);
        entity.setLogoDocumentId(document.getId());
        Brand saved = repository.save(entity);

        if (previousLogoId != null) {
            deleteLogoDocumentQuietly(previousLogoId);
        }

        return BrandMapper.toResponse(saved,
                contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(saved.getId()));
    }

    @Transactional(readOnly = true)
    public Resource downloadLogo(UUID id) throws IOException {
        Brand entity = getBrandById(id);
        if (entity.getLogoDocumentId() == null) {
            throw new ResourceNotFoundException("exception.brand.logo.not.found", id);
        }
        return documentCoreService.loadFileContentAsResource(entity.getLogoDocumentId());
    }

    @Transactional(readOnly = true)
    public String getLogoMimeType(UUID id) {
        Brand entity = getBrandById(id);
        if (entity.getLogoDocumentId() == null) {
            throw new ResourceNotFoundException("exception.brand.logo.not.found", id);
        }
        return documentCoreService.findById(entity.getLogoDocumentId()).getMimeType();
    }

    public void deleteLogo(UUID id) throws IOException {
        Brand entity = getBrandById(id);
        UUID logoId = entity.getLogoDocumentId();
        if (logoId == null) {
            return;
        }
        entity.setLogoDocumentId(null);
        repository.save(entity);
        documentCoreService.deleteDocument(logoId);
    }

    private Brand getBrandById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.brand.not.found.by.id", id));
    }

    private BrandType resolveBrandType(UUID brandTypeId) {
        BrandType type = brandTypeRepository.findById(brandTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.brand.type.not.found.by.id", brandTypeId));
        if (Boolean.FALSE.equals(type.getActive())) {
            throw new BusinessRuleException("exception.brand.type.inactive", type.getName());
        }
        return type;
    }

    private BrandStatus resolveStatusByName(String name) {
        return brandStatusRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException("exception.brand.status.not.found.by.name", name));
    }

    private Set<Company> resolveCompanies(Set<UUID> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Company> found = companyRepository.findByIdIn(companyIds);
        if (found.size() != companyIds.size()) {
            Set<UUID> foundIds = found.stream().map(Company::getId).collect(Collectors.toSet());
            UUID missing = companyIds.stream().filter(cid -> !foundIds.contains(cid)).findFirst().orElseThrow();
            throw new ResourceNotFoundException("exception.company.not.found.by.id", missing);
        }
        return new HashSet<>(found);
    }

    private void deleteLogoDocumentQuietly(UUID documentId) {
        try {
            documentCoreService.deleteDocument(documentId);
        } catch (IOException e) {
            log.warn("Failed to delete brand logo document {}: {}", documentId, e.getMessage());
        }
    }
}
