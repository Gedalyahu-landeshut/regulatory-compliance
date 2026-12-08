package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.BatchAnalysisTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchAnalysisTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchAnalysisTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.BatchAnalysisTypeMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAnalysisTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing {@code batch_analysis_type} reference data (MP-689).
 *
 * <p>
 * The kinds of analysis a lab performs are admin-managed, not a fixed enum: {@code INCOMING_CONTROL} and {@code RETEST}
 * are seeded by migration V030, and a customer wanting a <em>Stability study</em> must not need a deploy. Deleting a
 * type referenced by a recorded analysis is refused — the {@code fk_rm_batch_analysis_type} foreign key is
 * {@code ON DELETE RESTRICT}, and this pre-check turns the raw integrity violation that would otherwise surface as a
 * 500 into a 409 naming the type.
 *
 * <p>
 * The {@code code} is what the write path and the retest proposal resolve a type by, so a duplicate must be caught
 * rather than tolerated. {@code existsByCode} plus {@code save} is a check-then-act nothing serialises, so the
 * {@code uq_batch_analysis_type_code} violation is caught and translated too — the database backstop firing under a
 * race must still reach the caller as the same precise 409, not as an opaque error.
 *
 * @since 4.5
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BatchAnalysisTypeService {

    private final BatchAnalysisTypeRepository repository;
    private final RawmaterialBatchAnalysisRepository analysisRepository;

    /**
     * Creates a new batch analysis type.
     *
     * @param request the create request
     * @return the created analysis type
     * @throws DuplicateResourceException if a type with the same code already exists
     */
    public BatchAnalysisTypeResponse create(CreateBatchAnalysisTypeRequest request) {
        log.info("Creating batch analysis type with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("Batch analysis type with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.batch.analysis.type.code.already.exists", request.code());
        }

        BatchAnalysisType saved = save(BatchAnalysisTypeMapper.toEntity(request), request.code());
        log.info("Batch analysis type created with ID: {}", saved.getId());
        return BatchAnalysisTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves a batch analysis type by ID.
     *
     * @param id the analysis type ID
     * @return the analysis type
     * @throws ResourceNotFoundException if no such type exists
     */
    @Transactional(readOnly = true)
    public BatchAnalysisTypeResponse getById(UUID id) {
        log.debug("Fetching batch analysis type with ID: {}", id);
        return BatchAnalysisTypeMapper.toResponse(getEntityById(id));
    }

    /**
     * Retrieves all batch analysis types with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of analysis types
     */
    @Transactional(readOnly = true)
    public Page<BatchAnalysisTypeResponse> getAll(Pageable pageable) {
        log.debug("Fetching batch analysis types with pagination: {}", pageable);
        return repository.findAll(pageable).map(BatchAnalysisTypeMapper::toResponse);
    }

    /**
     * Partially updates a batch analysis type.
     *
     * @param id the analysis type ID
     * @param request the update request
     * @return the updated analysis type
     * @throws ResourceNotFoundException if no such type exists
     * @throws DuplicateResourceException if the new code is already held by another type
     */
    public BatchAnalysisTypeResponse update(UUID id, UpdateBatchAnalysisTypeRequest request) {
        log.info("Updating batch analysis type with ID: {}", id);

        BatchAnalysisType entity = getEntityById(id);
        request.code().ifPresent(newCode -> {
            if (repository.existsByCodeAndIdNot(newCode, id)) {
                log.warn("Batch analysis type with code already exists: {}", newCode);
                throw new DuplicateResourceException("exception.batch.analysis.type.code.already.exists", newCode);
            }
        });

        BatchAnalysisTypeMapper.updateEntity(request, entity);
        BatchAnalysisType updated = save(entity, entity.getCode());

        log.info("Batch analysis type updated with ID: {}", id);
        return BatchAnalysisTypeMapper.toResponse(updated);
    }

    /**
     * Deletes a batch analysis type that no analysis references.
     *
     * @param id the analysis type ID
     * @throws ResourceNotFoundException if no such type exists
     * @throws ResourceInUseException if at least one recorded analysis uses the type
     */
    public void delete(UUID id) {
        log.info("Deleting batch analysis type with ID: {}", id);

        BatchAnalysisType entity = getEntityById(id);
        if (analysisRepository.existsByAnalysisTypeId(id)) {
            log.warn("Batch analysis type '{}' is in use and cannot be deleted", entity.getCode());
            throw new ResourceInUseException("exception.batch.analysis.type.in.use", entity.getLabel());
        }

        repository.deleteById(id);
        log.info("Batch analysis type deleted with ID: {}", id);
    }

    /**
     * Saves the entity, translating the unique-code constraint into the same 409 the {@code existsByCode} pre-check
     * produces.
     *
     * <p>
     * This is the documented narrow translation, not a broad catch: {@link DataIntegrityViolationException} is caught
     * only around this one statement, only because the business context — which code collided — is known here, and it
     * is re-thrown as a business exception carrying an i18n key.
     *
     * @param entity the entity to persist
     * @param code the code being written, for the error message
     * @return the saved entity
     * @throws DuplicateResourceException if the unique-code constraint rejects the write
     */
    private BatchAnalysisType save(BatchAnalysisType entity, String code) {
        try {
            return repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Batch analysis type code '{}' collided at the database constraint", code);
            throw new DuplicateResourceException("exception.batch.analysis.type.code.already.exists", ex, code);
        }
    }

    private BatchAnalysisType getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Batch analysis type not found with ID: {}", id);
            return new ResourceNotFoundException("exception.batch.analysis.type.not.found.by.id", id);
        });
    }
}
