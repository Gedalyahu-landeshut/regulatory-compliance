package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaAuditEventTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaAuditEventTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaAuditEventTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.FormulaAuditEventTypeMapper;
import com.genericsoftware.regplatform.core.repository.formula.FormulaAuditEventRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaAuditEventTypeRepository;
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
 * Service for managing FormulaAuditEventType reference data (MP-612 §6.2).
 *
 * <p>
 * A type that any history entry references cannot be deleted: the trail is append-only and its entries must keep
 * resolving to a label forever, so removing a referenced type would orphan history the specification requires to remain
 * readable. Deactivating it instead retires it from new use while leaving the existing trail intact.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FormulaAuditEventTypeService {

    private final FormulaAuditEventTypeRepository repository;
    private final FormulaAuditEventRepository auditEventRepository;

    /**
     * Creates a custom audit event type.
     *
     * @param request the create request
     * @return the created event type
     * @throws DuplicateResourceException if the code is already taken
     */
    public FormulaAuditEventTypeResponse create(CreateFormulaAuditEventTypeRequest request) {
        log.info("Creating new formula audit event type with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("Formula audit event type with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.formula.audit.event.type.code.already.exists",
                    request.code());
        }

        FormulaAuditEventType saved = repository.save(FormulaAuditEventTypeMapper.toEntity(request));
        log.info("Formula audit event type created with ID: {}", saved.getId());
        return FormulaAuditEventTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves an audit event type by id.
     *
     * @param id the event type id
     * @return the event type
     * @throws ResourceNotFoundException if no event type has that id
     */
    @Transactional(readOnly = true)
    public FormulaAuditEventTypeResponse findById(UUID id) {
        log.debug("Fetching formula audit event type with ID: {}", id);
        return FormulaAuditEventTypeMapper.toResponse(getEntityById(id));
    }

    /**
     * Retrieves audit event types, optionally filtered by a search term, paginated.
     *
     * @param search an optional term matched against code and label
     * @param pageable pagination and sort
     * @return the matching event types
     */
    @Transactional(readOnly = true)
    public Page<FormulaAuditEventTypeResponse> findAll(Optional<String> search, Pageable pageable) {
        log.debug("Fetching formula audit event types with search {} and pagination {}", search, pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.searchByCodeOrLabel(search.get(), pageable).map(FormulaAuditEventTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(FormulaAuditEventTypeMapper::toResponse);
    }

    /**
     * Retrieves the active audit event types.
     *
     * @return the active event types
     */
    @Transactional(readOnly = true)
    public List<FormulaAuditEventTypeResponse> findAllActive() {
        log.debug("Fetching active formula audit event types");
        return FormulaAuditEventTypeMapper.toResponseList(repository.findAllByActiveTrue());
    }

    /**
     * Applies a partial update to an audit event type.
     *
     * @param id the event type id
     * @param request the partial update
     * @return the updated event type
     * @throws ResourceNotFoundException if no event type has that id
     * @throws DuplicateResourceException if the new code is already taken
     */
    public FormulaAuditEventTypeResponse update(UUID id, UpdateFormulaAuditEventTypeRequest request) {
        log.info("Updating formula audit event type with ID: {}", id);

        FormulaAuditEventType entity = getEntityById(id);

        request.code().ifPresent(code -> {
            if (repository.existsByCodeAndIdNot(code, id)) {
                log.warn("Formula audit event type with code already exists: {}", code);
                throw new DuplicateResourceException("exception.formula.audit.event.type.code.already.exists", code);
            }
        });

        FormulaAuditEventTypeMapper.updateEntity(request, entity);
        FormulaAuditEventType updated = repository.save(entity);

        log.info("Formula audit event type updated with ID: {}", id);
        return FormulaAuditEventTypeMapper.toResponse(updated);
    }

    /**
     * Deletes an audit event type that no history entry references.
     *
     * @param id the event type id
     * @throws ResourceNotFoundException if no event type has that id
     * @throws ResourceInUseException if any history entry references this type
     */
    public void delete(UUID id) {
        log.info("Deleting formula audit event type with ID: {}", id);

        FormulaAuditEventType entity = getEntityById(id);

        if (auditEventRepository.countByEventType_Id(id) > 0) {
            log.warn("Formula audit event type '{}' is referenced by history entries and cannot be deleted",
                    entity.getCode());
            throw new ResourceInUseException("exception.formula.audit.event.type.in.use", entity.getLabel());
        }

        repository.deleteById(id);
        log.info("Formula audit event type deleted with ID: {}", id);
    }

    private FormulaAuditEventType getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Formula audit event type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.formula.audit.event.type.not.found.by.id", id);
        });
    }
}
