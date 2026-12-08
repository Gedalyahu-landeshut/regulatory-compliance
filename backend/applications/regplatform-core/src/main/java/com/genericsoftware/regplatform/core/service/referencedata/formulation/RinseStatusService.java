package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateRinseStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.RinseStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateRinseStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.RinseStatusMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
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
 * Service for managing RinseStatus reference data.
 *
 * <p>
 * Prevents deletion of statuses that are assigned to projects, matching the {@code ProjectStatus} pattern.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RinseStatusService {

    private final RinseStatusRepository repository;
    private final ProjectRepository projectRepository;

    public RinseStatusResponse create(CreateRinseStatusRequest request) {
        log.info("Creating new rinse status: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Rinse status with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.rinse.status.name.already.exists", request.name());
        }

        RinseStatus saved = repository.save(RinseStatusMapper.toEntity(request));
        log.info("Rinse status created with ID: {}", saved.getId());
        return RinseStatusMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RinseStatusResponse findById(UUID id) {
        return RinseStatusMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<RinseStatusResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable).map(RinseStatusMapper::toResponse);
        }
        return repository.findAll(pageable).map(RinseStatusMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<RinseStatusResponse> findAllActive() {
        return RinseStatusMapper.toResponseList(repository.findAllByActiveTrue());
    }

    public RinseStatusResponse update(UUID id, UpdateRinseStatusRequest request) {
        log.info("Updating rinse status with ID: {}", id);

        RinseStatus entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Rinse status with name already exists: {}", name);
                throw new DuplicateResourceException("exception.rinse.status.name.already.exists", name);
            }
        });

        RinseStatusMapper.updateEntity(request, entity);
        RinseStatus updated = repository.save(entity);
        log.info("Rinse status updated with ID: {}", id);
        return RinseStatusMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.info("Deleting rinse status with ID: {}", id);

        RinseStatus entity = getEntityById(id);

        if (projectRepository.countByRinseStatus_Id(id) > 0) {
            log.warn("Rinse status '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.rinse.status.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Rinse status deleted with ID: {}", id);
    }

    private RinseStatus getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Rinse status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rinse.status.not.found.by.id", id);
        });
    }
}
