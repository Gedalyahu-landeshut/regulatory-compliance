package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpecRowControlledValue;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.CreateSpecRowRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.CreateSpecVersionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecRowResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecVersionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecVersionSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.UpdateSpecRowRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialSpecificationMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationRowRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationVersionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing raw material specification versions and rows.
 *
 * <p>
 * Business rules enforced:
 * <ul>
 * <li>Referenced {@link AnalysisDefinition} must be active when adding a row.</li>
 * <li>An {@link AnalysisDefinition} may appear at most once per version — a version states one result per
 * analysis.</li>
 * <li>{@code textValue} and {@code numericValue} are mutually exclusive.</li>
 * <li>When both {@code minValue} and {@code maxValue} are present, {@code minValue ≤ maxValue}.</li>
 * <li>Version numbers are auto-incremented per raw material.</li>
 * <li>When the referenced definition has {@code resultType = TEXT_CONTROLLED}, the row must carry at least one
 * {@code spec_row_controlled_value} — add-only: an update never edits or removes an already-saved value.</li>
 * <li>When the referenced definition has {@code hasUnit = true}, the row's {@code unitId} is required; when it does
 * not, {@code unitId} is rejected.</li>
 * </ul>
 * </p>
 *
 * @since 4.2
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialSpecificationService {

    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialSpecificationVersionRepository versionRepository;
    private final RawMaterialSpecificationRowRepository rowRepository;
    private final AnalysisDefinitionRepository analysisDefinitionRepository;
    private final UnitRepository unitRepository;

    // =========================================================================
    // Version operations
    // =========================================================================

    /**
     * Lists all specification versions for a raw material (summaries only).
     *
     * @param rawMaterialId the raw material ID
     * @return list of version summaries ordered by version number descending
     */
    @Transactional(readOnly = true)
    public List<SpecVersionSummaryResponse> listVersions(UUID rawMaterialId) {
        log.debug("Listing spec versions for raw material: {}", rawMaterialId);
        ensureRawMaterialExists(rawMaterialId);

        return versionRepository.findByRawMaterialIdOrderByVersionNumberDesc(rawMaterialId).stream()
                .map(RawMaterialSpecificationMapper::toSummaryResponse).toList();
    }

    /**
     * Creates a new specification version for a raw material.
     *
     * <p>
     * When {@code request.copyFromVersionId()} is present, all rows from that version are copied into the new version.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param request the create request (optional copyFromVersionId)
     * @return the created version (full response)
     */
    public SpecVersionResponse createVersion(UUID rawMaterialId, CreateSpecVersionRequest request) {
        log.info("Creating spec version for raw material: {}", rawMaterialId);

        RawMaterial rawMaterial = findRawMaterialOrThrow(rawMaterialId);
        int nextVersionNumber =
                versionRepository.findMaxVersionNumberByRawMaterialId(rawMaterialId).map(max -> max + 1).orElse(1);

        RawMaterialSpecificationVersion newVersion = RawMaterialSpecificationVersion.builder().rawMaterial(rawMaterial)
                .versionNumber(nextVersionNumber).build();

        // Copy rows from source version when requested
        if (request != null && request.copyFromVersionId() != null) {
            RawMaterialSpecificationVersion sourceVersion = versionRepository.findById(request.copyFromVersionId())
                    .orElseThrow(() -> new ResourceNotFoundException("exception.spec.version.not.found.by.id",
                            request.copyFromVersionId()));

            for (RawMaterialSpecificationRow sourceRow : sourceVersion.getRows()) {
                RawMaterialSpecificationRow copy = RawMaterialSpecificationRow.builder().version(newVersion)
                        .analysisDefinition(sourceRow.getAnalysisDefinition()).type(sourceRow.getType())
                        .textValue(sourceRow.getTextValue()).numericValue(sourceRow.getNumericValue())
                        .minValue(sourceRow.getMinValue()).maxValue(sourceRow.getMaxValue())
                        .referenceMethod(sourceRow.getReferenceMethod()).method(sourceRow.getMethod())
                        .comment(sourceRow.getComment()).unit(sourceRow.getUnit()).build();

                // Deep-copy the source row's vocabulary so a copied TEXT_CONTROLLED row still satisfies
                // "at least one value required" on its very next save (MP-650 AC5).
                List<SpecRowControlledValue> copiedValues =
                        sourceRow.getControlledValues().stream().map(sourceValue -> SpecRowControlledValue.builder()
                                .specificationRow(copy).value(sourceValue.getValue()).build()).toList();
                copy.getControlledValues().addAll(copiedValues);

                newVersion.getRows().add(copy);
            }
        }

        RawMaterialSpecificationVersion saved = versionRepository.save(newVersion);
        log.info("Spec version {} created with ID: {}", nextVersionNumber, saved.getId());
        return RawMaterialSpecificationMapper.toFullResponse(saved);
    }

    /**
     * Retrieves a specification version with all its rows.
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @return the full version response
     */
    @Transactional(readOnly = true)
    public SpecVersionResponse getVersion(UUID rawMaterialId, UUID versionId) {
        log.debug("Fetching spec version: {} for raw material: {}", versionId, rawMaterialId);
        RawMaterialSpecificationVersion version = findVersionOrThrow(rawMaterialId, versionId);
        return RawMaterialSpecificationMapper.toFullResponse(version);
    }

    /**
     * Deletes a specification version and all its rows.
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     */
    public void deleteVersion(UUID rawMaterialId, UUID versionId) {
        log.info("Deleting spec version: {} for raw material: {}", versionId, rawMaterialId);
        findVersionOrThrow(rawMaterialId, versionId);
        versionRepository.deleteById(versionId);
        log.info("Spec version deleted: {}", versionId);
    }

    // =========================================================================
    // Row operations
    // =========================================================================

    /**
     * Adds a specification row to a version.
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @param request the row creation request
     * @return the created row response
     * @throws DuplicateResourceException if the version already has a row for the requested analysis definition
     */
    public SpecRowResponse addRow(UUID rawMaterialId, UUID versionId, CreateSpecRowRequest request) {
        log.info("Adding spec row to version: {}", versionId);

        RawMaterialSpecificationVersion version = findVersionOrThrow(rawMaterialId, versionId);
        AnalysisDefinition definition = findActiveDefinitionOrThrow(request.analysisDefinitionId());

        validateDefinitionNotAlreadyInVersion(versionId, definition);
        validateRowValues(request.textValue(), request.numericValue(), request.minValue(), request.maxValue());
        Unit unit = validateAndResolveUnit(definition, request.unitId());
        validateControlledValuesRequired(definition, request.controlledValues());

        RawMaterialSpecificationRow row = RawMaterialSpecificationRow.builder().version(version)
                .analysisDefinition(definition).type(definition.getResultType().name()).textValue(request.textValue())
                .numericValue(request.numericValue()).minValue(request.minValue()).maxValue(request.maxValue())
                .referenceMethod(request.referenceMethod()).method(request.method()).comment(request.comment())
                .unit(unit).build();

        addNewControlledValues(row, request.controlledValues());

        RawMaterialSpecificationRow saved = rowRepository.save(row);
        log.info("Spec row created with ID: {}", saved.getId());
        return RawMaterialSpecificationMapper.toRowResponse(saved);
    }

    /**
     * Updates a specification row.
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @param rowId the row ID
     * @param request the update request
     * @return the updated row response
     */
    public SpecRowResponse updateRow(UUID rawMaterialId, UUID versionId, UUID rowId, UpdateSpecRowRequest request) {
        log.info("Updating spec row: {}", rowId);

        findVersionOrThrow(rawMaterialId, versionId);
        RawMaterialSpecificationRow row = findRowOrThrow(versionId, rowId);
        AnalysisDefinition definition = row.getAnalysisDefinition();

        request.textValue().ifPresent(row::setTextValue);
        request.numericValue().ifPresent(row::setNumericValue);
        request.minValue().ifPresent(row::setMinValue);
        request.maxValue().ifPresent(row::setMaxValue);
        request.referenceMethod().ifPresent(row::setReferenceMethod);
        request.method().ifPresent(row::setMethod);
        request.comment().ifPresent(row::setComment);

        if (request.unitId().isPresent()) {
            row.setUnit(validateAndResolveUnit(definition, request.unitId().get()));
        }

        addNewControlledValues(row, request.controlledValues());

        // Re-validate after applying updates
        validateRowValues(row.getTextValue(), row.getNumericValue(), row.getMinValue(), row.getMaxValue());
        validateControlledValuesRequired(definition,
                row.getControlledValues().stream().map(SpecRowControlledValue::getValue).toList());

        RawMaterialSpecificationRow updated = rowRepository.save(row);
        log.info("Spec row updated: {}", rowId);
        return RawMaterialSpecificationMapper.toRowResponse(updated);
    }

    /**
     * Deletes a specification row.
     *
     * @param rawMaterialId the raw material ID
     * @param versionId the version ID
     * @param rowId the row ID
     */
    public void deleteRow(UUID rawMaterialId, UUID versionId, UUID rowId) {
        log.info("Deleting spec row: {}", rowId);
        findVersionOrThrow(rawMaterialId, versionId);
        findRowOrThrow(versionId, rowId);
        rowRepository.deleteById(rowId);
        log.info("Spec row deleted: {}", rowId);
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    private void ensureRawMaterialExists(UUID rawMaterialId) {
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        }
    }

    private RawMaterial findRawMaterialOrThrow(UUID rawMaterialId) {
        return rawMaterialRepository.findById(rawMaterialId).orElseThrow(() -> {
            log.warn("Raw material not found: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        });
    }

    private RawMaterialSpecificationVersion findVersionOrThrow(UUID rawMaterialId, UUID versionId) {
        if (!versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)) {
            log.warn("Spec version {} not found for raw material {}", versionId, rawMaterialId);
            throw new ResourceNotFoundException("exception.spec.version.not.found.by.id", versionId);
        }
        return versionRepository.findById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.spec.version.not.found.by.id", versionId));
    }

    private RawMaterialSpecificationRow findRowOrThrow(UUID versionId, UUID rowId) {
        if (!rowRepository.existsByIdAndVersionId(rowId, versionId)) {
            log.warn("Spec row {} not found for version {}", rowId, versionId);
            throw new ResourceNotFoundException("exception.spec.row.not.found.by.id", rowId);
        }
        return rowRepository.findById(rowId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.spec.row.not.found.by.id", rowId));
    }

    private AnalysisDefinition findActiveDefinitionOrThrow(UUID definitionId) {
        AnalysisDefinition definition = analysisDefinitionRepository.findById(definitionId).orElseThrow(() -> {
            log.warn("Analysis definition not found: {}", definitionId);
            return new ResourceNotFoundException("exception.analysis.definition.not.found.by.id", definitionId);
        });

        if (!definition.getActive()) {
            log.warn("Analysis definition is inactive: {}", definitionId);
            throw new BusinessRuleException("exception.reference.data.inactive", definition.getName());
        }

        return definition;
    }

    /**
     * Rejects a second row for an analysis definition already present in the version.
     *
     * <p>
     * Mirrors the DB constraint {@code uq_rm_spec_row_version_analysis}. The constraint is the real guarantee — this
     * pre-check exists so the caller gets a 409 naming the definition instead of a
     * {@code DataIntegrityViolationException} surfacing as a generic 500. Scoped to the version, so the same definition
     * may still be used by other versions of the same raw material.
     * </p>
     *
     * @param versionId the version the row is being added to
     * @param definition the analysis definition being referenced
     * @throws DuplicateResourceException if the version already carries a row for that definition
     */
    private void validateDefinitionNotAlreadyInVersion(UUID versionId, AnalysisDefinition definition) {
        if (rowRepository.existsByVersionIdAndAnalysisDefinitionId(versionId, definition.getId())) {
            log.warn("Analysis definition {} is already present in spec version {}", definition.getId(), versionId);
            throw new DuplicateResourceException("exception.spec.row.analysis.definition.duplicate",
                    definition.getName());
        }
    }

    private void validateRowValues(String textValue, java.math.BigDecimal numericValue, java.math.BigDecimal minValue,
            java.math.BigDecimal maxValue) {
        if (textValue != null && numericValue != null) {
            throw new BusinessRuleException("exception.spec.row.value.exclusivity");
        }
        if (minValue != null && maxValue != null && minValue.compareTo(maxValue) > 0) {
            throw new BusinessRuleException("exception.spec.row.min.max.invalid");
        }
    }

    /**
     * Validates and resolves the unit for a row against its analysis definition's {@code hasUnit} flag.
     *
     * <p>
     * A unit is required when {@code hasUnit = true} and rejected when {@code hasUnit = false} — cross-table rules that
     * cannot be expressed as a DB CHECK, per the MP-650 design doc.
     * </p>
     *
     * @param definition the row's analysis definition
     * @param unitId the submitted unit ID, or {@code null} if none was submitted
     * @return the resolved {@link Unit}, or {@code null} when the definition does not require one
     * @throws BusinessRuleException if a unit is required but missing, or submitted but not allowed
     * @throws ResourceNotFoundException if {@code unitId} does not reference an existing unit
     */
    private Unit validateAndResolveUnit(AnalysisDefinition definition, UUID unitId) {
        if (Boolean.TRUE.equals(definition.getHasUnit())) {
            if (unitId == null) {
                throw new BusinessRuleException("exception.spec.row.unit.required");
            }
            return unitRepository.findById(unitId)
                    .orElseThrow(() -> new ResourceNotFoundException("exception.unit.not.found.by.id", unitId));
        }

        if (unitId != null) {
            throw new BusinessRuleException("exception.spec.row.unit.not.allowed");
        }
        return null;
    }

    /**
     * Validates that a {@code TEXT_CONTROLLED} row's vocabulary is non-empty.
     *
     * <p>
     * Not a DB constraint — a CHECK on {@code spec_row_controlled_value} cannot see whether sibling rows exist for the
     * same specification row; enforced here at save time instead.
     * </p>
     *
     * @param definition the row's analysis definition
     * @param controlledValues the vocabulary values that will end up on the row after this operation
     * @throws BusinessRuleException if {@code resultType = TEXT_CONTROLLED} and no value is present
     */
    private void validateControlledValuesRequired(AnalysisDefinition definition, List<String> controlledValues) {
        if (definition.getResultType() == AnalysisResultType.TEXT_CONTROLLED
                && (controlledValues == null || controlledValues.isEmpty())) {
            throw new BusinessRuleException("exception.spec.row.controlled.values.required");
        }
    }

    /**
     * Appends any submitted vocabulary value not already present on the row.
     *
     * <p>
     * Add-only per MP-650: an existing {@link SpecRowControlledValue} is never updated or removed here, even if the
     * caller's list omits a previously-saved value.
     * </p>
     *
     * @param row the row to append new values to
     * @param submittedValues the vocabulary values submitted by the caller (may be {@code null})
     */
    private void addNewControlledValues(RawMaterialSpecificationRow row, List<String> submittedValues) {
        if (submittedValues == null || submittedValues.isEmpty()) {
            return;
        }

        Set<String> existingValues = row.getControlledValues().stream().map(SpecRowControlledValue::getValue)
                .collect(Collectors.toCollection(HashSet::new));

        List<SpecRowControlledValue> newValues = submittedValues.stream().filter(existingValues::add)
                .map(value -> SpecRowControlledValue.builder().specificationRow(row).value(value).build()).toList();

        row.getControlledValues().addAll(newValues);
    }
}
