package com.genericsoftware.regplatform.core.service.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.CreateBrandStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.UpdateBrandStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.brand.BrandStatusMapper;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandStatusRepository;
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
 * Service for managing BrandStatus reference data.
 *
 * <p>
 * Provides CRUD operations for brand statuses. Prevents deletion of statuses that are assigned to brands.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BrandStatusService {

    private final BrandStatusRepository repository;
    private final BrandRepository brandRepository;

    public BrandStatusResponse create(CreateBrandStatusRequest request) {
        log.info("Creating new brand status: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Brand status with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.brand.status.name.already.exists", request.name());
        }

        BrandStatus saved = repository.save(BrandStatusMapper.toEntity(request));
        log.info("Brand status created with ID: {}", saved.getId());
        return BrandStatusMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BrandStatusResponse findById(UUID id) {
        return BrandStatusMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<BrandStatusResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable).map(BrandStatusMapper::toResponse);
        }
        return repository.findAll(pageable).map(BrandStatusMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<BrandStatusResponse> findAllActive() {
        return BrandStatusMapper.toResponseList(repository.findAllByActiveTrue());
    }

    public BrandStatusResponse update(UUID id, UpdateBrandStatusRequest request) {
        log.info("Updating brand status with ID: {}", id);

        BrandStatus entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Brand status with name already exists: {}", name);
                throw new DuplicateResourceException("exception.brand.status.name.already.exists", name);
            }
        });

        BrandStatusMapper.updateEntity(request, entity);
        BrandStatus updated = repository.save(entity);
        log.info("Brand status updated with ID: {}", id);
        return BrandStatusMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.info("Deleting brand status with ID: {}", id);

        BrandStatus entity = getEntityById(id);

        if (brandRepository.existsByBrandStatus_Id(id)) {
            log.warn("Brand status '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.brand.status.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Brand status deleted with ID: {}", id);
    }

    private BrandStatus getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Brand status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.brand.status.not.found.by.id", id);
        });
    }
}
