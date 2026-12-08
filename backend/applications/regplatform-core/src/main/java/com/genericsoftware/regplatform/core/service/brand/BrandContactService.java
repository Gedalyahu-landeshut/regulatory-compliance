package com.genericsoftware.regplatform.core.service.brand;

import com.genericsoftware.regplatform.core.domain.brand.BrandContact;
import com.genericsoftware.regplatform.core.dto.brand.BrandContactResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandContactRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandContactRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.brand.BrandContactMapper;
import com.genericsoftware.regplatform.core.repository.brand.BrandContactRepository;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing brand contacts as a subresource of brand.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BrandContactService {

    private final BrandContactRepository contactRepository;
    private final BrandRepository brandRepository;

    @Transactional(readOnly = true)
    public List<BrandContactResponse> findByBrandId(UUID brandId) {
        validateBrandExists(brandId);
        return contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(brandId).stream()
                .map(BrandContactMapper::toResponse).toList();
    }

    public BrandContactResponse create(UUID brandId, CreateBrandContactRequest request) {
        log.info("Creating contact for brand: {}", brandId);
        validateBrandExists(brandId);
        BrandContact saved = contactRepository.save(BrandContactMapper.toEntity(brandId, request));
        return BrandContactMapper.toResponse(saved);
    }

    public BrandContactResponse update(UUID brandId, UUID contactId, UpdateBrandContactRequest request) {
        log.info("Updating contact {} for brand: {}", contactId, brandId);
        BrandContact entity = getContactScopedToBrand(brandId, contactId);
        BrandContactMapper.updateEntity(request, entity);
        BrandContact saved = contactRepository.save(entity);
        return BrandContactMapper.toResponse(saved);
    }

    public void delete(UUID brandId, UUID contactId) {
        log.info("Deleting contact {} for brand: {}", contactId, brandId);
        BrandContact entity = getContactScopedToBrand(brandId, contactId);
        contactRepository.delete(entity);
    }

    private void validateBrandExists(UUID brandId) {
        if (!brandRepository.existsById(brandId)) {
            throw new ResourceNotFoundException("exception.brand.not.found.by.id", brandId);
        }
    }

    private BrandContact getContactScopedToBrand(UUID brandId, UUID contactId) {
        validateBrandExists(brandId);
        BrandContact entity = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.brand.contact.not.found.by.id", contactId));
        if (!brandId.equals(entity.getBrandId())) {
            throw new ResourceNotFoundException("exception.brand.contact.not.found.by.id", contactId);
        }
        return entity;
    }
}
