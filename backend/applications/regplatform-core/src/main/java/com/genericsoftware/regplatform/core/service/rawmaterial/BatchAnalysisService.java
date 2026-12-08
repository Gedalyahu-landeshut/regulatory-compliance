package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisRowControlledValue;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysis;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysisRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpecRowControlledValue;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisRowRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CancelBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CreateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.UpdateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.BatchAnalysisMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationVersionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAuditEntryRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAnalysisTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for recording, revising and cancelling internally-performed analyses on a raw-material batch (MP-689).
 *
 * <p>
 * This service owns the whole write path, because the durability the feature rests on is only true if one place
 * controls it:
 * <ul>
 * <li><strong>The server owns the specification snapshot.</strong> Every {@code spec*} value, the unit and the
 * controlled vocabulary are derived from the pinned {@link RawMaterialSpecificationVersion}; the request's own values —
 * if a client sends any — are ignored. A client that could send its own limits could pin an analysis to criteria the
 * specification never contained.</li>
 * <li><strong>The server seeds the rows.</strong> One result row per row of the pinned version (AC2), whether or not
 * the request reported a value for it. A submitted parameter the version does not carry becomes an <em>unspecified</em>
 * row: no criterion, verdict {@code NOT_APPLICABLE}, unable to move the analysis verdict (AC6).</li>
 * <li><strong>The server owns every verdict</strong>, derived by {@link BatchAnalysisVerdictCalculator} in the same
 * transaction that writes the rows, so the per-row verdicts, the failed count and the analysis verdict are one
 * evaluation of the rules rather than two implementations of them.</li>
 * </ul>
 *
 * <p>
 * Measured values are normalised against the <em>stamped</em> result type before insert — {@code numericValue} only for
 * {@code NUMERIC}, {@code textValue} only when the type is not {@code NUMERIC}, {@code manualVerdict} only for
 * {@code TEXT_FREE}. That is not defensive coding against a malformed request: switching an in-progress analysis to
 * another specification version carries entered values across while the stamped type legitimately differs between
 * versions, and left to the database CHECK alone this ordinary case would surface as a 500.
 *
 * @see BatchAnalysisVerdictCalculator
 * @since 4.5
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BatchAnalysisService {

    /** Audit event raised whenever an analysis is recorded or re-recorded. */
    private static final String EVENT_ANALYSIS_RECORDED = "ANALYSIS_RECORDED";

    /** Audit event raised when an analysis is cancelled. */
    private static final String EVENT_ANALYSIS_CANCELLED = "ANALYSIS_CANCELLED";

    private final RawmaterialBatchAnalysisRepository repository;
    private final RawmaterialBatchRepository batchRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialSpecificationVersionRepository specVersionRepository;
    private final BatchAnalysisTypeRepository analysisTypeRepository;
    private final AnalysisDefinitionRepository analysisDefinitionRepository;
    private final RawmaterialBatchAuditEntryRepository auditRepository;
    private final BatchAuditEventTypeRepository eventTypeRepository;

    /**
     * Lists every analysis recorded on any batch of a raw material, newest first, each with its full result rows.
     *
     * <p>
     * Deliberately one read rather than a summary read plus a detail read (design §4.1): the same rows feed both the
     * batch list's Analyses column and the detail panel's card stack, and two endpoints would be two chances for the
     * two surfaces to disagree.
     *
     * @param rawMaterialId the raw material ID
     * @return the analyses, ordered by analysis date then record creation, both descending
     * @throws ResourceNotFoundException if the raw material does not exist
     */
    @Transactional(readOnly = true)
    public List<BatchAnalysisResponse> listForRawMaterial(UUID rawMaterialId) {
        log.debug("Listing batch analyses for raw material ID: {}", rawMaterialId);
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.rawmaterial.not.found.by.id", rawMaterialId);
        }
        return BatchAnalysisMapper.toResponseList(repository.findByRawMaterialId(rawMaterialId));
    }

    /**
     * Records a new analysis on a batch.
     *
     * @param batchId the batch the analysis was performed on
     * @param request the analysis to record
     * @return the created analysis, with every derived verdict
     * @throws ResourceNotFoundException if the batch, the analysis type code, the specification version or a submitted
     * analysis definition does not exist
     * @throws BusinessRuleException if the analysis type is inactive, or the specification version belongs to a
     * different raw material
     * @throws DuplicateResourceException if two submitted rows report the same parameter
     */
    public BatchAnalysisResponse create(UUID batchId, CreateBatchAnalysisRequest request) {
        log.info("Recording analysis on batch ID: {}", batchId);

        RawmaterialBatch batch = requireBatch(batchId);
        RawmaterialBatchAnalysis analysis = RawmaterialBatchAnalysis.builder().batch(batch).cancelled(false).build();

        applyRequest(analysis, batch, request.analysisDate(), request.performedBy(), request.type(),
                request.specVersionId(), request.rows());

        RawmaterialBatchAnalysis saved = repository.save(analysis);
        writeRecordedAuditEntry(saved);

        log.info("Analysis recorded with ID: {} — verdict {}", saved.getId(), saved.getVerdict());
        return BatchAnalysisMapper.toResponse(saved);
    }

    /**
     * Re-records an analysis that is still Incomplete, replacing its result rows wholesale.
     *
     * @param analysisId the analysis ID
     * @param request the replacement content
     * @return the updated analysis, with every derived verdict
     * @throws ResourceNotFoundException if the analysis, the analysis type code, the specification version or a
     * submitted analysis definition does not exist
     * @throws ResourceInUseException if the analysis is cancelled, its pinned specification version has been deleted,
     * or it is frozen by a settled verdict (AC5)
     * @throws BusinessRuleException if the analysis type is inactive, or the specification version belongs to a
     * different raw material
     * @throws DuplicateResourceException if two submitted rows report the same parameter
     */
    public BatchAnalysisResponse update(UUID analysisId, UpdateBatchAnalysisRequest request) {
        log.info("Updating analysis ID: {}", analysisId);

        RawmaterialBatchAnalysis analysis = requireAnalysis(analysisId);
        rejectIfNotEditable(analysis);

        applyRequest(analysis, analysis.getBatch(), request.analysisDate(), request.performedBy(), request.type(),
                request.specVersionId(), request.rows());

        RawmaterialBatchAnalysis saved = repository.save(analysis);
        writeRecordedAuditEntry(saved);

        log.info("Analysis updated with ID: {} — verdict {}", saved.getId(), saved.getVerdict());
        return BatchAnalysisMapper.toResponse(saved);
    }

    /**
     * Cancels an analysis with a mandatory reason (AC7).
     *
     * <p>
     * The analysis stays listed and readable, struck through, and is excluded from every verdict and count. Cancelling
     * an Incomplete analysis is allowed: the design only states that the UI offers <em>Cancel</em> on a frozen card,
     * and refusing it server-side would be a rule nothing asked for.
     *
     * @param analysisId the analysis ID
     * @param request the cancellation reason
     * @return the cancelled analysis
     * @throws ResourceNotFoundException if the analysis does not exist
     * @throws BusinessRuleException if the analysis is already cancelled
     */
    public BatchAnalysisResponse cancel(UUID analysisId, CancelBatchAnalysisRequest request) {
        log.info("Cancelling analysis ID: {}", analysisId);

        RawmaterialBatchAnalysis analysis = requireAnalysis(analysisId);
        if (Boolean.TRUE.equals(analysis.getCancelled())) {
            log.warn("Analysis {} is already cancelled", analysisId);
            throw new BusinessRuleException("exception.batch.analysis.already.cancelled", analysisId);
        }

        String reason = request.reason().trim();
        analysis.setCancelled(true);
        analysis.setCancellationReason(reason);
        RawmaterialBatchAnalysis saved = repository.save(analysis);

        writeAuditEntry(saved.getBatch().getId(), EVENT_ANALYSIS_CANCELLED,
                "Analysis of %s cancelled — %s.".formatted(saved.getAnalysisDate(), reason));

        log.info("Analysis cancelled with ID: {}", analysisId);
        return BatchAnalysisMapper.toResponse(saved);
    }

    // ── write pipeline ───────────────────────────────────────────────────

    /**
     * Applies a create or update request to an analysis: resolve and validate the references, then re-seed every row
     * from the pinned specification version and re-derive every verdict.
     */
    private void applyRequest(RawmaterialBatchAnalysis analysis, RawmaterialBatch batch, LocalDate analysisDate,
            String performedBy, String typeCode, UUID specVersionId, List<BatchAnalysisRowRequest> submittedRows) {

        BatchAnalysisType type = requireActiveAnalysisType(typeCode);
        RawMaterialSpecificationVersion version = requireSpecVersionOfRawMaterial(specVersionId, batch);
        Map<UUID, BatchAnalysisRowRequest> submitted = indexByDefinition(submittedRows);

        analysis.setAnalysisDate(analysisDate);
        analysis.setPerformedBy(performedBy.trim());
        analysis.setAnalysisType(type);
        analysis.setSpecVersion(version);
        analysis.setSpecVersionNumber(version.getVersionNumber());

        List<RawmaterialBatchAnalysisRow> rows = seedRows(analysis, version, submitted);

        // Mutate the managed collection rather than replacing it: a @OneToMany with orphanRemoval stops tracking a
        // collection that is swapped out, and Hibernate rejects the flush.
        analysis.getRows().clear();
        analysis.getRows().addAll(rows);
        analysis.setVerdict(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(rows));
    }

    /**
     * Builds one row per row of the pinned version (AC2), then one unspecified row per submitted parameter the version
     * does not carry.
     */
    private List<RawmaterialBatchAnalysisRow> seedRows(RawmaterialBatchAnalysis analysis,
            RawMaterialSpecificationVersion version, Map<UUID, BatchAnalysisRowRequest> submitted) {

        List<RawmaterialBatchAnalysisRow> rows = new ArrayList<>();
        for (RawMaterialSpecificationRow specRow : version.getRows()) {
            UUID definitionId = specRow.getAnalysisDefinition().getId();
            rows.add(specifiedRow(analysis, specRow, submitted.remove(definitionId)));
        }
        for (BatchAnalysisRowRequest submittedRow : submitted.values()) {
            rows.add(unspecifiedRow(analysis, submittedRow));
        }
        rows.forEach(row -> row.setVerdict(BatchAnalysisVerdictCalculator.computeRowVerdict(row)));
        return rows;
    }

    /**
     * A parameter the pinned version carries: its criterion is snapshotted from the version's row and never taken from
     * the request.
     */
    private RawmaterialBatchAnalysisRow specifiedRow(RawmaterialBatchAnalysis analysis,
            RawMaterialSpecificationRow specRow, BatchAnalysisRowRequest submitted) {

        AnalysisResultType resultType = AnalysisResultType.valueOf(specRow.getType());
        RawmaterialBatchAnalysisRow row = RawmaterialBatchAnalysisRow.builder().analysis(analysis)
                .analysisDefinition(specRow.getAnalysisDefinition()).resultType(resultType).specified(true)
                .specTextValue(specRow.getTextValue()).specNumericValue(specRow.getNumericValue())
                .specMinValue(specRow.getMinValue()).specMaxValue(specRow.getMaxValue()).unit(specRow.getUnit())
                .build();

        for (SpecRowControlledValue value : specRow.getControlledValues()) {
            row.getControlledValues()
                    .add(BatchAnalysisRowControlledValue.builder().analysisRow(row).value(value.getValue()).build());
        }
        applyMeasuredValues(row, resultType, submitted);
        return row;
    }

    /**
     * A parameter added by hand, absent from the pinned version: no criterion, no unit, and always
     * {@code NOT_APPLICABLE}, so whatever value it is given can never move the analysis verdict (AC6). Its result type
     * comes from the live definition, since there is no version row to stamp from.
     */
    private RawmaterialBatchAnalysisRow unspecifiedRow(RawmaterialBatchAnalysis analysis,
            BatchAnalysisRowRequest submitted) {

        AnalysisDefinition definition = analysisDefinitionRepository.findById(submitted.analysisDefinitionId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.analysis.definition.not.found.by.id",
                        submitted.analysisDefinitionId()));

        RawmaterialBatchAnalysisRow row = RawmaterialBatchAnalysisRow.builder().analysis(analysis)
                .analysisDefinition(definition).resultType(definition.getResultType()).specified(false).build();

        applyMeasuredValues(row, definition.getResultType(), submitted);
        return row;
    }

    /**
     * Copies the measured values onto a row, normalised against the stamped result type so a value that cannot belong
     * to that type is dropped rather than sent to the database to fail a CHECK.
     */
    private void applyMeasuredValues(RawmaterialBatchAnalysisRow row, AnalysisResultType resultType,
            BatchAnalysisRowRequest submitted) {
        if (submitted == null) {
            return;
        }
        row.setNumericValue(resultType == AnalysisResultType.NUMERIC ? submitted.numericValue() : null);
        row.setTextValue(resultType == AnalysisResultType.NUMERIC ? null : submitted.textValue());
        row.setManualVerdict(resultType == AnalysisResultType.TEXT_FREE ? submitted.manualVerdict() : null);
        row.setComment(submitted.comment());
    }

    /**
     * Indexes the submitted rows by parameter, refusing a request that reports the same parameter twice — two answers
     * to one question, and the rule {@code uq_rm_batch_analysis_row_definition} enforces one table over.
     */
    private Map<UUID, BatchAnalysisRowRequest> indexByDefinition(List<BatchAnalysisRowRequest> submittedRows) {
        Map<UUID, BatchAnalysisRowRequest> byDefinition = new LinkedHashMap<>();
        for (BatchAnalysisRowRequest row : submittedRows) {
            if (byDefinition.put(row.analysisDefinitionId(), row) != null) {
                log.warn("Request reports parameter {} more than once", row.analysisDefinitionId());
                throw new DuplicateResourceException("exception.batch.analysis.duplicate.parameter",
                        row.analysisDefinitionId());
            }
        }
        return byDefinition;
    }

    // ── guards ───────────────────────────────────────────────────────────

    /**
     * Refuses an update the analysis's own state forbids, in the order the design states them.
     */
    private void rejectIfNotEditable(RawmaterialBatchAnalysis analysis) {
        if (Boolean.TRUE.equals(analysis.getCancelled())) {
            log.warn("Refusing update of cancelled analysis {}", analysis.getId());
            throw new ResourceInUseException("exception.batch.analysis.cancelled", analysis.getId());
        }
        if (analysis.getSpecVersion() == null) {
            // Re-deriving the snapshot would need a version to derive it from, and the client would default to the
            // latest — re-stamping criteria this analysis was never judged against.
            log.warn("Refusing update of analysis {} whose pinned specification version has been deleted",
                    analysis.getId());
            throw new ResourceInUseException("exception.batch.analysis.spec.version.deleted",
                    analysis.getSpecVersionNumber());
        }
        if (BatchAnalysisVerdictCalculator.isFrozen(analysis)) {
            log.warn("Refusing update of frozen analysis {} (verdict {})", analysis.getId(), analysis.getVerdict());
            throw new ResourceInUseException("exception.batch.analysis.frozen", analysis.getAnalysisDate());
        }
    }

    private RawmaterialBatch requireBatch(UUID batchId) {
        return batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.batch.not.found.by.id", batchId));
    }

    private RawmaterialBatchAnalysis requireAnalysis(UUID analysisId) {
        return repository.findById(analysisId).orElseThrow(
                () -> new ResourceNotFoundException("exception.batch.analysis.not.found.by.id", analysisId));
    }

    private BatchAnalysisType requireActiveAnalysisType(String code) {
        BatchAnalysisType type = analysisTypeRepository.findByCode(code).orElseThrow(
                () -> new ResourceNotFoundException("exception.batch.analysis.type.not.found.by.code", code));
        if (!Boolean.TRUE.equals(type.getActive())) {
            log.warn("Refusing analysis against inactive analysis type '{}'", code);
            throw new BusinessRuleException("exception.reference.data.inactive", type.getLabel());
        }
        return type;
    }

    /**
     * Resolves the pinned specification version and refuses one belonging to another raw material — checked
     * <em>before</em> any row is seeded, because seeding would stamp those foreign criteria onto the analysis
     * permanently.
     */
    private RawMaterialSpecificationVersion requireSpecVersionOfRawMaterial(UUID specVersionId,
            RawmaterialBatch batch) {
        RawMaterialSpecificationVersion version = specVersionRepository.findById(specVersionId).orElseThrow(
                () -> new ResourceNotFoundException("exception.batch.analysis.spec.version.not.found.by.id",
                        specVersionId));

        if (!version.getRawMaterial().getId().equals(batch.getRawmaterialId())) {
            log.warn("Specification version {} belongs to raw material {}, not to the batch's {}", specVersionId,
                    version.getRawMaterial().getId(), batch.getRawmaterialId());
            throw new BusinessRuleException("exception.batch.analysis.spec.version.raw.material.mismatch",
                    specVersionId);
        }
        return version;
    }

    // ── audit trail ──────────────────────────────────────────────────────

    private void writeRecordedAuditEntry(RawmaterialBatchAnalysis analysis) {
        writeAuditEntry(analysis.getBatch().getId(), EVENT_ANALYSIS_RECORDED,
                "Analysis recorded — %s, %s, specification V%d, verdict %s.".formatted(analysis.getAnalysisDate(),
                        analysis.getAnalysisType().getLabel(), analysis.getSpecVersionNumber(),
                        verdictLabel(analysis.getVerdict())));
    }

    /**
     * Appends one batch audit entry with a fully pre-rendered description, matching how every other batch event is
     * written (MP-604 §7): names resolved, never raw ids.
     */
    private void writeAuditEntry(UUID batchId, String eventTypeCode, String description) {
        BatchAuditEventType eventType = eventTypeRepository.findByCode(eventTypeCode)
                .orElseThrow(() -> new ResourceNotFoundException("exception.batch.audit.event.type.not.found.by.code",
                        eventTypeCode));
        auditRepository.save(RawmaterialBatchAuditEntry.builder().batchId(batchId).eventTypeId(eventType.getId())
                .eventDate(ZonedDateTime.now(ZoneOffset.UTC)).userId(SecurityContextHelper.getCurrentUsername())
                .description(description).build());
    }

    /**
     * The English label the UI renders for an analysis verdict, so the audit trail reads as prose rather than as an
     * enum constant. Audit descriptions are pre-rendered at write time, matching every other batch event.
     */
    private String verdictLabel(BatchAnalysisVerdict verdict) {
        return switch (verdict) {
            case CONFORMING -> "Conforming";
            case NON_CONFORMING -> "Non-conforming";
            case INCOMPLETE -> "Incomplete";
        };
    }
}
