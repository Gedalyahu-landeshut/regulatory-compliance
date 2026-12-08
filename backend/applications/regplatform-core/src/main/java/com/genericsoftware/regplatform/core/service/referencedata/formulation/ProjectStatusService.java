package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateProjectStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.ProjectStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateProjectStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.ProjectStatusMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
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
 * Service for managing ProjectStatus reference data.
 *
 * <p>
 * Prevents deletion of statuses that are assigned to projects, matching the {@code BrandStatus} pattern.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProjectStatusService {

    private final ProjectStatusRepository repository;
    private final ProjectRepository projectRepository;

    public ProjectStatusResponse create(CreateProjectStatusRequest request) {
        log.info("Creating new project status: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Project status with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.project.status.name.already.exists", request.name());
        }

        ProjectStatus saved = repository.save(ProjectStatusMapper.toEntity(request));
        log.info("Project status created with ID: {}", saved.getId());
        return ProjectStatusMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProjectStatusResponse findById(UUID id) {
        return ProjectStatusMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<ProjectStatusResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable)
                    .map(ProjectStatusMapper::toResponse);
        }
        return repository.findAll(pageable).map(ProjectStatusMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ProjectStatusResponse> findAllActive() {
        return ProjectStatusMapper.toResponseList(repository.findAllByActiveTrue());
    }

    public ProjectStatusResponse update(UUID id, UpdateProjectStatusRequest request) {
        log.info("Updating project status with ID: {}", id);

        ProjectStatus entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Project status with name already exists: {}", name);
                throw new DuplicateResourceException("exception.project.status.name.already.exists", name);
            }
        });

        ProjectStatusMapper.updateEntity(request, entity);
        ProjectStatus updated = repository.save(entity);
        log.info("Project status updated with ID: {}", id);
        return ProjectStatusMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.info("Deleting project status with ID: {}", id);

        ProjectStatus entity = getEntityById(id);

        if (projectRepository.countByProjectStatus_Id(id) > 0) {
            log.warn("Project status '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.project.status.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Project status deleted with ID: {}", id);
    }

    private ProjectStatus getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Project status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.project.status.not.found.by.id", id);
        });
    }
}
