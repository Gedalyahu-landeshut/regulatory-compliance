package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.FormulaStatusMapper;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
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
 * Service for managing FormulaStatus reference data (MP-612 §4.1).
 *
 * <p>
 * §4.1 protects the seven statuses seeded by migration V028 in two distinct ways, and this service enforces both:
 *
 * <ul>
 * <li>a {@code standard} status can never be <strong>deleted</strong>;</li>
 * <li>a {@code standard} status can never have its <strong>{@code locksComposition}</strong> altered, because the
 * composition lock of the specified workflow is not an administrator's to redefine.</li>
 * </ul>
 *
 * <p>
 * Everything else about a standard status - its label, colour and display order - remains editable, which is what lets
 * an administrator relabel or recolour the workflow without being able to change what it does. A custom status is fully
 * editable, including its lock behaviour.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FormulaStatusService {

    private final FormulaStatusRepository repository;
    private final FormulaRepository formulaRepository;

    /**
     * Creates a custom formula status.
     *
     * @param request the create request
     * @return the created status
     * @throws DuplicateResourceException if the code is already taken
     */
    public FormulaStatusResponse create(CreateFormulaStatusRequest request) {
        log.info("Creating new formula status with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("Formula status with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.formula.status.code.already.exists", request.code());
        }

        FormulaStatus saved = repository.save(FormulaStatusMapper.toEntity(request));
        log.info("Formula status created with ID: {}", saved.getId());
        return FormulaStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves a formula status by id.
     *
     * @param id the status id
     * @return the status
     * @throws ResourceNotFoundException if no status has that id
     */
    @Transactional(readOnly = true)
    public FormulaStatusResponse findById(UUID id) {
        log.debug("Fetching formula status with ID: {}", id);
        return FormulaStatusMapper.toResponse(getEntityById(id));
    }

    /**
     * Retrieves formula statuses, optionally filtered by a search term, paginated.
     *
     * @param search an optional term matched against code and label
     * @param pageable pagination and sort
     * @return the matching statuses
     */
    @Transactional(readOnly = true)
    public Page<FormulaStatusResponse> findAll(Optional<String> search, Pageable pageable) {
        log.debug("Fetching formula statuses with search {} and pagination {}", search, pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.searchByCodeOrLabel(search.get(), pageable).map(FormulaStatusMapper::toResponse);
        }
        return repository.findAll(pageable).map(FormulaStatusMapper::toResponse);
    }

    /**
     * Retrieves the active statuses in workflow presentation order (§4.1), backing the status filter and the transition
     * picker.
     *
     * @return the active statuses, ordered by display order
     */
    @Transactional(readOnly = true)
    public List<FormulaStatusResponse> findAllActive() {
        log.debug("Fetching active formula statuses");
        return FormulaStatusMapper.toResponseList(repository.findAllByActiveTrueOrderByDisplayOrderAsc());
    }

    /**
     * Applies a partial update to a formula status.
     *
     * @param id the status id
     * @param request the partial update
     * @return the updated status
     * @throws ResourceNotFoundException if no status has that id
     * @throws DuplicateResourceException if the new code is already taken
     * @throws BusinessRuleException if the update would alter a standard status's composition-lock behaviour (§4.1)
     */
    public FormulaStatusResponse update(UUID id, UpdateFormulaStatusRequest request) {
        log.info("Updating formula status with ID: {}", id);

        FormulaStatus entity = getEntityById(id);
        rejectLockChangeOnStandardStatus(entity, request);

        request.code().ifPresent(code -> {
            if (repository.existsByCodeAndIdNot(code, id)) {
                log.warn("Formula status with code already exists: {}", code);
                throw new DuplicateResourceException("exception.formula.status.code.already.exists", code);
            }
        });

        FormulaStatusMapper.updateEntity(request, entity);
        FormulaStatus updated = repository.save(entity);

        log.info("Formula status updated with ID: {}", id);
        return FormulaStatusMapper.toResponse(updated);
    }

    /**
     * Deletes a custom formula status that no formula currently holds.
     *
     * @param id the status id
     * @throws ResourceNotFoundException if no status has that id
     * @throws BusinessRuleException if the status is one of the seven standard ones (§4.1)
     * @throws ResourceInUseException if one or more formulas currently hold this status
     */
    public void delete(UUID id) {
        log.info("Deleting formula status with ID: {}", id);

        FormulaStatus entity = getEntityById(id);

        if (Boolean.TRUE.equals(entity.getStandard())) {
            log.warn("Formula status '{}' is standard and cannot be deleted", entity.getCode());
            throw new BusinessRuleException("exception.formula.status.standard.immutable", entity.getLabel());
        }

        if (formulaRepository.countByStatus_Id(id) > 0) {
            log.warn("Formula status '{}' is in use and cannot be deleted", entity.getCode());
            throw new ResourceInUseException("exception.formula.status.in.use", entity.getLabel());
        }

        repository.deleteById(id);
        log.info("Formula status deleted with ID: {}", id);
    }

    /**
     * Refuses an update that would change a standard status's {@code locksComposition} flag (§4.1). Submitting the flag
     * with its current value is not a change and is accepted, so a client that echoes the whole row back is not
     * gratuitously rejected.
     *
     * @param entity the status being updated
     * @param request the partial update
     * @throws BusinessRuleException if the lock behaviour of a standard status would change
     */
    private void rejectLockChangeOnStandardStatus(FormulaStatus entity, UpdateFormulaStatusRequest request) {
        if (!Boolean.TRUE.equals(entity.getStandard())) {
            return;
        }
        request.locksComposition().ifPresent(requested -> {
            if (!requested.equals(entity.getLocksComposition())) {
                log.warn("Refusing to change composition-lock behaviour of standard status '{}'", entity.getCode());
                throw new BusinessRuleException("exception.formula.status.standard.lock.immutable", entity.getLabel());
            }
        });
    }

    private FormulaStatus getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Formula status not found with ID: {}", id);
            return new ResourceNotFoundException("exception.formula.status.not.found.by.id", id);
        });
    }
}
