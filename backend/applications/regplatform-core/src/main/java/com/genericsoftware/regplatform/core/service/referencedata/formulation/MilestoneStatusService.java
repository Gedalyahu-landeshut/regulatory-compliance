package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateMilestoneStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.MilestoneStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateMilestoneStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.MilestoneStatusMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.MilestoneStatusRepository;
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
 * Service for managing MilestoneStatus reference data.
 *
 * <p>
 * Prevents deletion of statuses that are assigned to any project milestone, matching the {@code ProjectStatus} pattern.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MilestoneStatusService {

    private final MilestoneStatusRepository repository;
    private final ProjectRepository projectRepository;

    public MilestoneStatusResponse create(CreateMilestoneStatusRequest request) {
        log.info("Creating new milestone status: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Milestone status with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.milestone.status.name.already.exists", request.name());
        }

        MilestoneStatus saved = repository.save(MilestoneStatusMapper.toEntity(request));
        log.info("Milestone status created with ID: {}", saved.getId());
        return MilestoneStatusMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public MilestoneStatusResponse findById(UUID id) {
        return MilestoneStatusMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<MilestoneStatusResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable)
                    .map(MilestoneStatusMapper::toResponse);
        }
        return repository.findAll(pageable).map(MilestoneStatusMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<MilestoneStatusResponse> findAllActive() {
        return MilestoneStatusMapper.toResponseList(repository.findAllByActiveTrue());
    }

    public MilestoneStatusResponse update(UUID id, UpdateMilestoneStatusRequest request) {
        log.info("Updating milestone status with ID: {}", id);

        MilestoneStatus entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Milestone status with name already exists: {}", name);
                throw new DuplicateResourceException("exception.milestone.status.name.already.exists", name);
            }
        });

        MilestoneStatusMapper.updateEntity(request, entity);
        MilestoneStatus updated = repository.save(entity);
        log.info("Milestone status updated with ID: {}", id);
        return MilestoneStatusMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.info("Deleting milestone status with ID: {}", id);

        MilestoneStatus entity = getEntityById(id);

        if (projectRepository.countMilestonesByMilestoneStatus_Id(id) > 0) {
            log.warn("Milestone status '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.milestone.status.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Milestone status deleted with ID: {}", id);
    }

    private MilestoneStatus getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Milestone status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.milestone.status.not.found.by.id", id);
        });
    }
}
