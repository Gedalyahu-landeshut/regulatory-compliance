package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Lab;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateLabRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.LabResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateLabRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.LabMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.LabRepository;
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
 * Service for managing Lab reference data.
 *
 * <p>
 * Prevents deletion of labs that are assigned to projects.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LabService {

    private final LabRepository repository;
    private final ProjectRepository projectRepository;

    public LabResponse create(CreateLabRequest request) {
        log.info("Creating new lab: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Lab with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.lab.name.already.exists", request.name());
        }

        Lab saved = repository.save(LabMapper.toEntity(request));
        log.info("Lab created with ID: {}", saved.getId());
        return LabMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public LabResponse findById(UUID id) {
        return LabMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<LabResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable).map(LabMapper::toResponse);
        }
        return repository.findAll(pageable).map(LabMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<LabResponse> findAllActive() {
        return LabMapper.toResponseList(repository.findAllByActiveTrue());
    }

    public LabResponse update(UUID id, UpdateLabRequest request) {
        log.info("Updating lab with ID: {}", id);

        Lab entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Lab with name already exists: {}", name);
                throw new DuplicateResourceException("exception.lab.name.already.exists", name);
            }
        });

        LabMapper.updateEntity(request, entity);
        Lab updated = repository.save(entity);
        log.info("Lab updated with ID: {}", id);
        return LabMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.info("Deleting lab with ID: {}", id);

        Lab entity = getEntityById(id);

        if (projectRepository.countByLab_Id(id) > 0) {
            log.warn("Lab '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.lab.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Lab deleted with ID: {}", id);
    }

    private Lab getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Lab not found with ID: {}", id);
            return new ResourceNotFoundException("exception.lab.not.found.by.id", id);
        });
    }
}
