package com.genericsoftware.regplatform.core.service.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.CreateBrandTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.UpdateBrandTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.brand.BrandTypeMapper;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing BrandType reference data.
 *
 * <p>
 * Provides CRUD operations for brand types. Prevents deletion of types that are assigned to brands.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BrandTypeService {

    private final BrandTypeRepository repository;
    private final BrandRepository brandRepository;

    public BrandTypeResponse create(CreateBrandTypeRequest request) {
        log.info("Creating new brand type: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Brand type with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.brand.type.name.already.exists", request.name());
        }

        BrandType saved = repository.save(BrandTypeMapper.toEntity(request));
        log.info("Brand type created with ID: {}", saved.getId());
        return BrandTypeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BrandTypeResponse findById(UUID id) {
        return BrandTypeMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<BrandTypeResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable).map(BrandTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(BrandTypeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<BrandTypeResponse> findAllActive() {
        return BrandTypeMapper.toResponseList(repository.findAllByActiveTrue());
    }

    public BrandTypeResponse update(UUID id, UpdateBrandTypeRequest request) {
        log.info("Updating brand type with ID: {}", id);

        BrandType entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Brand type with name already exists: {}", name);
                throw new DuplicateResourceException("exception.brand.type.name.already.exists", name);
            }
        });

        BrandTypeMapper.updateEntity(request, entity);
        BrandType updated = repository.save(entity);
        log.info("Brand type updated with ID: {}", id);
        return BrandTypeMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.info("Deleting brand type with ID: {}", id);

        BrandType entity = getEntityById(id);

        if (brandRepository.existsByBrandType_Id(id)) {
            log.warn("Brand type '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.brand.type.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Brand type deleted with ID: {}", id);
    }

    private BrandType getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Brand type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.brand.type.not.found.by.id", id);
        });
    }
}
