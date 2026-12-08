package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulationProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulationProductTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulationProductTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.FormulationProductTypeMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulationProductTypeRepository;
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
 * Service for managing FormulationProductType reference data.
 *
 * <p>
 * Prevents deletion of product types that are assigned to projects.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FormulationProductTypeService {

    private final FormulationProductTypeRepository repository;
    private final ProjectRepository projectRepository;

    public FormulationProductTypeResponse create(CreateFormulationProductTypeRequest request) {
        log.info("Creating new formulation product type: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Formulation product type with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.formulation.product.type.name.already.exists",
                    request.name());
        }

        FormulationProductType saved = repository.save(FormulationProductTypeMapper.toEntity(request));
        log.info("Formulation product type created with ID: {}", saved.getId());
        return FormulationProductTypeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FormulationProductTypeResponse findById(UUID id) {
        return FormulationProductTypeMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<FormulationProductTypeResponse> findAll(Optional<String> search, Pageable pageable) {
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameContainingIgnoreCase(search.get(), pageable)
                    .map(FormulationProductTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(FormulationProductTypeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<FormulationProductTypeResponse> findAllActive() {
        return FormulationProductTypeMapper.toResponseList(repository.findAllByActiveTrue());
    }

    public FormulationProductTypeResponse update(UUID id, UpdateFormulationProductTypeRequest request) {
        log.info("Updating formulation product type with ID: {}", id);

        FormulationProductType entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Formulation product type with name already exists: {}", name);
                throw new DuplicateResourceException("exception.formulation.product.type.name.already.exists", name);
            }
        });

        FormulationProductTypeMapper.updateEntity(request, entity);
        FormulationProductType updated = repository.save(entity);
        log.info("Formulation product type updated with ID: {}", id);
        return FormulationProductTypeMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.info("Deleting formulation product type with ID: {}", id);

        FormulationProductType entity = getEntityById(id);

        if (projectRepository.countByFormulationProductType_Id(id) > 0) {
            log.warn("Formulation product type '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.formulation.product.type.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Formulation product type deleted with ID: {}", id);
    }

    private FormulationProductType getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Formulation product type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.formulation.product.type.not.found.by.id", id);
        });
    }
}
