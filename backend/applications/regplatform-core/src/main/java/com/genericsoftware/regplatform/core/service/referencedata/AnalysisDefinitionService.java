package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.AnalysisDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateAnalysisDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateAnalysisDefinitionRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.AnalysisDefinitionMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationRowRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRowRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing {@link AnalysisDefinition} shared reference data.
 *
 * <p>
 * Provides CRUD operations with duplicate-name detection. The master-level controlled-values rule was removed in 4.3
 * (MP-594/MP-650) along with the column: a {@code TEXT_CONTROLLED} definition's vocabulary is now defined per
 * specification row and validated by {@code RawMaterialSpecificationService}.
 * </p>
 *
 * <p>
 * As of 4.3 (MP-594), a definition's {@code name} is locked as soon as it is referenced by at least one
 * {@code RawMaterialSpecificationRow} — not after a test result exists, correcting the previous (never-implemented)
 * intent. {@code resultType} has no update path at all, so it was already immutable.
 * </p>
 *
 * @since 4.2
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AnalysisDefinitionService {

    private final AnalysisDefinitionRepository repository;
    private final RawMaterialSpecificationRowRepository specificationRowRepository;
    private final RawmaterialBatchAnalysisRowRepository batchAnalysisRowRepository;

    /**
     * Creates a new analysis definition.
     *
     * @param request the create request
     * @return the created definition response
     * @throws DuplicateResourceException if a definition with the same name already exists
     * @throws BusinessRuleException if {@code hasUnit} is {@code true} while {@code resultType} is not
     * {@link AnalysisResultType#NUMERIC}
     */
    public AnalysisDefinitionResponse create(CreateAnalysisDefinitionRequest request) {
        log.info("Creating analysis definition: {}", request.name());

        if (repository.existsByName(request.name())) {
            log.warn("Analysis definition with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.analysis.definition.name.already.exists", request.name());
        }

        boolean resultingHasUnit = request.hasUnit() != null && request.hasUnit().orElse(false);
        validateHasUnitRequiresNumeric(resultingHasUnit, request.resultType());

        AnalysisDefinition entity = AnalysisDefinitionMapper.toEntity(request);
        AnalysisDefinition saved = repository.save(entity);

        log.info("Analysis definition created with ID: {}", saved.getId());
        return AnalysisDefinitionMapper.toResponse(saved);
    }

    /**
     * Retrieves an analysis definition by ID.
     *
     * @param id the definition ID
     * @return the definition response
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public AnalysisDefinitionResponse getById(UUID id) {
        log.debug("Fetching analysis definition with ID: {}", id);
        return AnalysisDefinitionMapper.toResponse(findOrThrow(id));
    }

    /**
     * Retrieves all analysis definitions with optional search filter and pagination.
     *
     * @param search optional name search term (case-insensitive)
     * @param pageable pagination information
     * @return a page of definition responses
     */
    @Transactional(readOnly = true)
    public Page<AnalysisDefinitionResponse> getAll(Optional<String> search, Pageable pageable) {
        log.debug("Fetching analysis definitions - search: {}", search.orElse(null));

        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(AnalysisDefinitionMapper::toResponse);
        }
        return repository.findAll(pageable).map(AnalysisDefinitionMapper::toResponse);
    }

    /**
     * Partially updates an analysis definition.
     *
     * <p>
     * Once a definition is referenced by at least one {@code RawMaterialSpecificationRow}, its {@code name} is locked
     * and cannot be changed — {@code resultType} is not present on {@link UpdateAnalysisDefinitionRequest} at all, so
     * it is already immutable for every definition regardless of usage. {@code description}/{@code hasUnit}/
     * {@code active} remain freely editable even once referenced.
     * </p>
     *
     * @param id the definition ID
     * @param request the update request
     * @return the updated definition response
     * @throws ResourceNotFoundException if not found
     * @throws DuplicateResourceException if the new name is already taken by another definition
     * @throws BusinessRuleException if {@code name} is changed while the definition is referenced by a specification
     * row, or if the resulting {@code hasUnit} would be {@code true} while {@code resultType} is not
     * {@link AnalysisResultType#NUMERIC}
     */
    public AnalysisDefinitionResponse update(UUID id, UpdateAnalysisDefinitionRequest request) {
        log.info("Updating analysis definition with ID: {}", id);

        AnalysisDefinition entity = findOrThrow(id);

        if (request.name().isPresent()) {
            String newName = request.name().get();

            if (!newName.equals(entity.getName()) && specificationRowRepository.existsByAnalysisDefinitionId(id)) {
                log.warn("Cannot change name of analysis definition {} - referenced by a specification row", id);
                throw new BusinessRuleException("exception.analysis.definition.name.locked", entity.getName());
            }

            if (repository.existsByNameAndIdNot(newName, id)) {
                log.warn("Analysis definition with name already exists (excluding current): {}", newName);
                throw new DuplicateResourceException("exception.analysis.definition.name.already.exists", newName);
            }
        }

        boolean resultingHasUnit = request.hasUnit().orElse(entity.getHasUnit());
        validateHasUnitRequiresNumeric(resultingHasUnit, entity.getResultType());

        AnalysisDefinitionMapper.updateEntity(request, entity);
        AnalysisDefinition updated = repository.save(entity);

        log.info("Analysis definition updated with ID: {}", id);
        return AnalysisDefinitionMapper.toResponse(updated);
    }

    /**
     * Deletes an analysis definition by ID.
     *
     * <p>
     * A definition referenced by a recorded batch analysis row cannot be deleted (MP-689): that foreign key is
     * {@code ON DELETE RESTRICT}, and the result row reads the parameter's display name through it rather than copying
     * it, which is only safe because the definition cannot vanish. Without this pre-check the violation would reach the
     * caller as an opaque integrity error — a 500 — instead of a 409 naming the definition. Deactivate it instead
     * ({@code analysis_definition.active}).
     *
     * @param id the definition ID
     * @throws ResourceNotFoundException if not found
     * @throws ResourceInUseException if a recorded batch analysis row references the definition
     */
    public void delete(UUID id) {
        log.info("Deleting analysis definition with ID: {}", id);

        AnalysisDefinition entity = findOrThrow(id);

        if (batchAnalysisRowRepository.existsByAnalysisDefinitionId(id)) {
            log.warn("Analysis definition '{}' is used by a recorded analysis and cannot be deleted", entity.getName());
            throw new ResourceInUseException("exception.analysis.definition.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Analysis definition deleted with ID: {}", id);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private AnalysisDefinition findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Analysis definition not found with ID: {}", id);
            return new ResourceNotFoundException("exception.analysis.definition.not.found.by.id", id);
        });
    }

    /**
     * Validates that {@code hasUnit} is only {@code true} for a {@link AnalysisResultType#NUMERIC} definition.
     *
     * <p>
     * A unit is only meaningful for a numeric result; {@code TEXT_FREE} and {@code TEXT_CONTROLLED} definitions cannot
     * carry one. Applies to the resulting state after a create or partial update, not just the fields present on the
     * incoming request.
     * </p>
     *
     * @param resultingHasUnit the {@code hasUnit} value that would result from this operation
     * @param resultingResultType the {@code resultType} value that would result from this operation
     * @throws BusinessRuleException if {@code resultingHasUnit} is {@code true} while {@code resultingResultType} is
     * not {@code NUMERIC}
     */
    private void validateHasUnitRequiresNumeric(boolean resultingHasUnit, AnalysisResultType resultingResultType) {
        if (resultingHasUnit && resultingResultType != AnalysisResultType.NUMERIC) {
            log.warn("Rejected hasUnit=true for analysis definition with resultType={}", resultingResultType);
            throw new BusinessRuleException("exception.analysis.definition.has.unit.requires.numeric",
                    resultingResultType);
        }
    }
}
