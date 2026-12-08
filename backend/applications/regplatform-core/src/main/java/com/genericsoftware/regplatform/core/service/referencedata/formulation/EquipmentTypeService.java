package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.EquipmentTypeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentTypeRepository;
import com.genericsoftware.regplatform.core.util.ConstraintViolations;
import com.genericsoftware.regplatform.core.util.TextNormalization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing equipment type reference data.
 *
 * <p>
 * Names are trimmed (see {@link TextNormalization}) before the duplicate probe and before the save. The probe is
 * case-insensitive but not serialised against a concurrent write: the case-sensitive {@code uq_equipment_type_name}
 * constraint is the backstop for an identical name, and its violation is translated to the same 409. A case-different
 * duplicate written in the same instant can still slip through - the database cannot see it.
 *
 * <p>
 * An equipment type used by equipment cannot be deleted.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class EquipmentTypeService {

    static final String NAME_UNIQUE_CONSTRAINT = "uq_equipment_type_name";
    static final String EQUIPMENT_FK_CONSTRAINT = "fk_equipment_equipment_type";

    private static final String NAME_REQUIRED_KEY = "validation.equipment.type.name.required";
    private static final String DUPLICATE_KEY = "exception.equipment.type.name.already.exists";
    private static final String IN_USE_KEY = "exception.equipment.type.in.use";
    private static final String NOT_FOUND_KEY = "exception.equipment.type.not.found.by.id";

    private final EquipmentTypeRepository repository;
    private final EquipmentRepository equipmentRepository;

    /**
     * Creates an equipment type.
     *
     * @param request the create request
     * @return the created equipment type
     * @throws ValidationException if the name is empty once trimmed
     * @throws DuplicateResourceException if the name is taken, ignoring case
     */
    public EquipmentTypeResponse create(CreateEquipmentTypeRequest request) {
        String name = requireName(request.name());
        log.info("Creating equipment type: {}", name);

        if (repository.existsByNameIgnoreCase(name)) {
            log.warn("Equipment type with name already exists: {}", name);
            throw new DuplicateResourceException(DUPLICATE_KEY, name);
        }

        EquipmentType saved = saveOrTranslateConflict(EquipmentTypeMapper.toEntity(request));
        log.info("Equipment type created with ID: {}", saved.getId());
        return EquipmentTypeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EquipmentTypeResponse findById(UUID id) {
        return EquipmentTypeMapper.toResponse(getEntityById(id));
    }

    /**
     * Lists equipment types, optionally filtered by a case-insensitive name fragment.
     *
     * @param search optional name fragment; blank means no filter
     * @param pageable the page request
     * @return a page of equipment types
     */
    @Transactional(readOnly = true)
    public Page<EquipmentTypeResponse> findAll(Optional<String> search, Pageable pageable) {
        Optional<String> term = search.map(String::trim).filter(text -> !text.isEmpty());
        if (term.isPresent()) {
            return repository.findByNameContainingIgnoreCase(term.get(), pageable).map(EquipmentTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(EquipmentTypeMapper::toResponse);
    }

    /**
     * Updates an equipment type; only the fields present in the request change.
     *
     * @param id the equipment type
     * @param request the update request
     * @return the updated equipment type
     * @throws ResourceNotFoundException if it does not exist
     * @throws ValidationException if a supplied name is empty once trimmed
     * @throws DuplicateResourceException if a supplied name belongs to another type, ignoring case
     */
    public EquipmentTypeResponse update(UUID id, UpdateEquipmentTypeRequest request) {
        log.info("Updating equipment type with ID: {}", id);

        EquipmentType entity = getEntityById(id);

        request.name().ifPresent(raw -> {
            String name = requireName(raw);
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Equipment type with name already exists: {}", name);
                throw new DuplicateResourceException(DUPLICATE_KEY, name);
            }
        });

        EquipmentTypeMapper.updateEntity(request, entity);
        EquipmentType updated = saveOrTranslateConflict(entity);
        log.info("Equipment type updated with ID: {}", id);
        return EquipmentTypeMapper.toResponse(updated);
    }

    /**
     * Deletes an equipment type that no equipment uses.
     *
     * @param id the equipment type
     * @throws ResourceNotFoundException if it does not exist
     * @throws ResourceInUseException if equipment still has this type
     */
    public void delete(UUID id) {
        log.info("Deleting equipment type with ID: {}", id);

        EquipmentType entity = getEntityById(id);

        if (equipmentRepository.existsByEquipmentTypeId(id)) {
            log.warn("Equipment type '{}' is in use and cannot be deleted", entity.getName());
            throw new ResourceInUseException(IN_USE_KEY, entity.getName());
        }

        deleteOrTranslateConflict(entity);
        log.info("Equipment type deleted with ID: {}", id);
    }

    private EquipmentType getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Equipment type not found with ID: {}", id);
            return new ResourceNotFoundException(NOT_FOUND_KEY, id);
        });
    }

    private static String requireName(String rawName) {
        String name = TextNormalization.trimToNull(rawName);
        if (name == null) {
            throw new ValidationException(NAME_REQUIRED_KEY);
        }
        return name;
    }

    /**
     * Saves and flushes, translating the unique-name constraint - and only that one - into the duplicate 409. The flush
     * is what makes the violation surface here rather than at commit.
     */
    private EquipmentType saveOrTranslateConflict(EquipmentType entity) {
        try {
            return repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.isViolationOf(ex, NAME_UNIQUE_CONSTRAINT)) {
                log.warn("Equipment type '{}' rejected by {}", entity.getName(), NAME_UNIQUE_CONSTRAINT);
                throw new DuplicateResourceException(DUPLICATE_KEY, ex, entity.getName());
            }
            throw ex;
        }
    }

    /**
     * Deletes and flushes, translating the equipment foreign key - and only that one - into the in-use 409 for the case
     * where equipment appeared between the pre-check and the delete.
     */
    private void deleteOrTranslateConflict(EquipmentType entity) {
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.isViolationOf(ex, EQUIPMENT_FK_CONSTRAINT)) {
                log.warn("Equipment type '{}' rejected by {}", entity.getName(), EQUIPMENT_FK_CONSTRAINT);
                throw new ResourceInUseException(IN_USE_KEY, ex, entity.getName());
            }
            throw ex;
        }
    }
}
