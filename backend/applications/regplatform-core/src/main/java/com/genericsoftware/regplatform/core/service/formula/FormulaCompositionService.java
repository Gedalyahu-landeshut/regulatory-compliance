package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCompositionResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaProceduresResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaScreeningResponse;
import com.genericsoftware.regplatform.core.dto.formula.MoveFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.PremixTreeNodeResponse;
import com.genericsoftware.regplatform.core.dto.formula.PremixTreeResponse;
import com.genericsoftware.regplatform.core.dto.formula.RenameFormulaPhaseRequest;
import com.genericsoftware.regplatform.core.dto.formula.ReorderFormulaLinesRequest;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningRawMaterialRowResponse;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningWarningResponse;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateProcedureTextRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateReferenceWeightRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.formula.FormulaCompositionMapper;
import com.genericsoftware.regplatform.core.mapper.formula.FormulaMapper;
import com.genericsoftware.regplatform.core.mapper.formula.FormulaScreeningMapper;
import com.genericsoftware.regplatform.core.mapper.formula.PremixTreeMapper;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPremixUseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.formula.PremixLineShareRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.InternalStatusFormulaUseRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialInternalStatusRepository;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialFormulaEligibility;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSiteDataService;
import com.genericsoftware.regplatform.core.service.warning.RawMaterialWarningService;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Writes and reads a formula's composition - its phases and their lines (MP-690).
 *
 * <p>
 * <strong>Every write is refused while the formula's status locks the composition</strong> (§4.4), read from the status
 * row's {@code locksComposition} flag and never inferred from a code. Every write answers with the whole composition,
 * because one write can renumber other lines.
 *
 * <p>
 * <strong>Statement count is independent of the composition's size.</strong> A write loads the formula with its status
 * (one query), the phases (one query) and the lines with everything the response renders (one query), mutates the
 * {@link FormulaCompositionLayout} in memory, and lets dirty checking flush the changed rows. A raw material or batch
 * being newly assigned costs one lookup each; nothing is looked up per line and nothing is lazily loaded by the mapper.
 * Duplication copies a whole composition in two {@code INSERT ... SELECT} statements.
 *
 * <p>
 * Phase invariants upheld on every write: labels are trimmed and unique per formula, lines of a phase are contiguous,
 * positions are renumbered {@code 0..n-1}, and a phase left without a line is deleted.
 *
 * <p>
 * <strong>A line references one raw material OR one pre-mix formula (MP-691).</strong> This class owns every rule the
 * database cannot keep because each spans more than one row or more than one table, and each is refused BEFORE anything
 * is written: never both references, the referenced formula must carry the pre-mix flag whatever its status, a formula
 * may not contain itself directly or through other pre-mixes, pre-mixes nest at most {@link #MAX_PREMIX_DEPTH} levels,
 * a pre-mix line's lot is typed and never a picked batch, and the exclusion level is required exactly when a ticked
 * line belongs to a formula that is itself a pre-mix. It is also the ONE writer of {@code formula_premix_use}, which it
 * reconciles against the lines after every write that can change them.
 *
 * <p>
 * <strong>Operating procedures (MP-723)</strong> - the formula's general procedure, each phase's procedure and each
 * line's short instruction - are read and written here too, because they hang off the very rows this class owns and
 * depend on its lock guard, its label trimming and its phase lifecycle. One convention governs all three, stated once:
 * <strong>a blank or whitespace-only text is stored as {@code NULL} and read back as an empty string</strong>, while a
 * text that is not blank is stored unchanged. None of the three has a length limit (AC13).
 *
 * <p>
 * <strong>The Screening read (MP-727)</strong> lives here too, because it walks the same lines, shares and pre-mix
 * generations as the tree; its rules are {@link FormulaScreeningAggregator}'s, and the alert labels and warnings it
 * attaches are read through {@link RawMaterialWarningService}.
 *
 * <p>
 * Deliberately NOT here: any rule on the composition's total. MP-709 removed the QSP = 100% submission check, and V033
 * dropped the {@code qsp_complete} column that backed it. Nor any PRICE: a pre-mix line's price per kg is a read-time
 * walk the client weights itself, from the tree this class serves.
 *
 * @see FormulaCompositionLayout
 * @see PremixCompositionMath
 * @see RawMaterialFormulaEligibility
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FormulaCompositionService {

    /** Upper bound of a line's percentage, inclusive. */
    public static final BigDecimal MAX_PERCENTAGE = new BigDecimal("100");

    /** Upper bound of a formula's reference weight in grams, inclusive (AC4). */
    public static final BigDecimal MAX_REFERENCE_WEIGHT_G = new BigDecimal("1000000");

    /**
     * How many levels of pre-mix a composition may nest, inclusive (MP-691 AC6, AC8).
     *
     * <p>
     * Counted from the referenced pre-mix itself: a pre-mix that references no pre-mix is one level deep. The figure a
     * write is checked against is the WHOLE chain - the levels below the requested pre-mix PLUS the levels above the
     * formula being edited - so attaching a leaf to a formula that already sits five deep inside others is refused,
     * which is what stops nesting growing one legal save at a time. It is a WRITE rule - the tree read caps its walk at
     * the same figure but refuses nothing.
     *
     * <p>
     * The edited formula is counted by neither half, which is exact rather than lucky only because of the offset
     * {@link #resolvePremix(Formula, UUID, UUID)} and {@link #heightAbove(UUID, Set, Map)} both describe: an ordinary
     * final formula at the top of the chain is counted although it is not a pre-mix level, and a pre-mix nobody
     * consumes is counted because it will be one.
     */
    public static final int MAX_PREMIX_DEPTH = 5;

    /**
     * How many generations of lines the Screening read loads (MP-727): the screened formula's own lines plus
     * {@link #MAX_PREMIX_DEPTH} levels of pre-mix below it.
     *
     * <p>
     * One more than the pre-mix tree loads, because the tree starts AT a pre-mix - which is itself the first pre-mix
     * level - while the screening starts at a formula that, when it is an ordinary final formula, is not a pre-mix
     * level at all. The write rule lets such a formula hold a chain {@link #MAX_PREMIX_DEPTH} pre-mixes deep, so
     * loading only {@link #MAX_PREMIX_DEPTH} generations would silently drop the deepest pre-mix's ingredients.
     */
    static final int SCREENING_GENERATIONS = MAX_PREMIX_DEPTH + 1;

    /** Label of the unnamed phase - lines entered without a phase. */
    private static final String UNNAMED_PHASE = "";

    /** Audit field key of the formula's general operating procedure (MP-723 AC11). */
    private static final String ATTRIBUTE_OPERATING_PROCEDURE = "operatingProcedure";

    /** Audit field key of one phase's operating procedure; the phase is named in the entry's detail. */
    private static final String ATTRIBUTE_PHASE_PROCEDURE = "phaseProcedure";

    /** Audit field key of one line's instruction; the line is named in the entry's detail. */
    private static final String ATTRIBUTE_LINE_INSTRUCTION = "lineInstruction";

    /** Audit field key of a phase rename; the phase's new name is repeated in the entry's detail. */
    private static final String ATTRIBUTE_PHASE_LABEL = "phaseLabel";

    private final FormulaRepository formulaRepository;
    private final FormulaPhaseRepository phaseRepository;
    private final FormulaPhaseLineRepository lineRepository;
    private final FormulaPremixUseRepository premixUseRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawmaterialInternalStatusRepository internalStatusRepository;
    private final RawmaterialBatchRepository batchRepository;
    private final FormulaAuditService auditService;
    private final RawMaterialSiteDataService siteDataService;
    private final RawMaterialWarningService warningService;

    /**
     * Reads a formula's composition. Two queries: the formula, then every line with its phase, raw material and batch.
     *
     * @param formulaId the formula id
     * @return the composition, lines in display order
     * @throws ResourceNotFoundException if the formula does not exist
     */
    @Transactional(readOnly = true)
    public FormulaCompositionResponse getComposition(UUID formulaId) {
        log.debug("Fetching composition of formula {}", formulaId);
        Formula formula = formulaRepository.findById(formulaId).orElseThrow(() -> formulaNotFound(formulaId));
        return FormulaCompositionMapper.toResponse(formulaId, formula.getReferenceWeightG(),
                lineRepository.findCompositionByFormulaId(formulaId));
    }

    /**
     * Adds an EMPTY line (AC3): right after {@code afterLineId} when that line sits in the named phase, otherwise at
     * the end of the named phase, which is created at the end of the formula when missing.
     *
     * <p>
     * <strong>The new line names no ingredient</strong> - no raw material, no pre-mix, no "Not included" pair. Filling
     * it is {@link #updateLine(UUID, UUID, UpdateFormulaLineRequest)}'s job, which is where every eligibility, lot,
     * pre-mix and exclusion rule lives; see {@link AddFormulaLineRequest} for why MP-691's pre-mix branch was removed
     * from here rather than wired up.
     *
     * <p>
     * It therefore does NOT reconcile {@code formula_premix_use}: an empty line references no pre-mix, so the
     * reconciliation could only ever compare the record with itself. That makes {@code addLine} the third write after
     * {@code moveLine} and {@code reorderLines} that deliberately leaves the record alone; {@code updateLine},
     * {@code deleteLine} and {@code copyComposition} still reconcile.
     *
     * @param formulaId the formula id
     * @param request the anchor line and the phase label
     * @return the new line's id and the whole composition
     * @throws ResourceNotFoundException if the formula or the anchor line does not exist
     * @throws BusinessRuleException if the composition is locked or the phase label is too long
     */
    public AddFormulaLineResponse addLine(UUID formulaId, AddFormulaLineRequest request) {
        log.info("Adding an empty line to formula {} in phase '{}' after {}", formulaId, request.phase(),
                request.afterLineId());
        Formula formula = loadUnlockedFormula(formulaId);
        String label = normalizePhase(request.phase());

        FormulaCompositionLayout layout = loadLayout(formulaId);
        FormulaPhaseLine anchor = request.afterLineId() == null ? null : requireLine(layout, request.afterLineId());

        FormulaPhase phase = findOrCreatePhase(layout, formulaId, label);
        FormulaPhaseLine line = FormulaPhaseLine.builder().formulaId(formulaId).phase(phase).isQsp(false).sortOrder(0)
                .notIncluded(false).build();
        if (anchor != null && anchor.getPhase() == phase) {
            layout.placeAfter(line, phase, anchor);
        } else {
            layout.append(line, phase);
        }
        layout.renumber();
        FormulaPhaseLine saved = lineRepository.save(line);

        log.info("Line {} added to formula {}", saved.getId(), formulaId);
        return new AddFormulaLineResponse(saved.getId(), toResponse(formula, layout));
    }

    /**
     * Replaces one line with the request (full replacement, see {@link UpdateFormulaLineRequest}). Every rule is
     * checked before anything is written, so a refusal leaves the composition untouched.
     *
     * <p>
     * The two references are applied MUTUALLY EXCLUSIVELY (MP-691 AC7): naming a pre-mix clears the raw material and
     * the picked batch, naming a raw material clears the pre-mix. The service refuses "both at once" before anything is
     * written; {@code chk_formula_phase_line_single_reference} stays the backstop.
     *
     * @param formulaId the formula id
     * @param lineId the line id
     * @param request the line's new values
     * @return the whole composition
     * @throws ResourceNotFoundException if the formula, the line, the raw material, the pre-mix or the batch does not
     * exist
     * @throws BusinessRuleException if the composition is locked or any line rule is violated
     */
    public FormulaCompositionResponse updateLine(UUID formulaId, UUID lineId, UpdateFormulaLineRequest request) {
        log.info("Updating line {} of formula {}", lineId, formulaId);
        Formula formula = loadUnlockedFormula(formulaId);
        String label = normalizePhase(request.phase());
        String lot = normalizeLot(request.lot());
        boolean notIncluded = Boolean.TRUE.equals(request.notIncluded());
        validatePercentage(request.percentage());
        validateReferences(request.rawMaterialId(), request.premixFormulaId(), notIncluded);
        validatePremixBatch(request.premixFormulaId(), request.batchId());
        validateLotShape(lot, request.batchId(), request.rawMaterialId());
        NotIncludedLevel level = resolveNotIncludedLevel(formula, notIncluded, request.notIncludedLevel());

        FormulaCompositionLayout layout = loadLayout(formulaId);
        FormulaPhaseLine line = requireLine(layout, lineId);
        RawMaterial previousMaterial = line.getRawMaterial();
        Formula previousPremix = line.getPremixFormula();
        boolean materialChanged = !Objects.equals(idOf(previousMaterial), request.rawMaterialId());
        boolean premixChanged = !Objects.equals(idOf(previousPremix), request.premixFormulaId());

        refuseStaleLot(line, materialChanged, premixChanged, lot, request.batchId());
        RawMaterial material = resolveMaterial(previousMaterial, request.rawMaterialId());
        Formula premix = resolvePremix(previousPremix, formulaId, request.premixFormulaId());
        RawmaterialBatch batch = resolveBatch(formula, line, material, request.batchId(), materialChanged);
        if (Boolean.TRUE.equals(request.isQsp()) && layout.hasOtherQspLine(line)) {
            log.warn("Refusing a second QSP line on formula {}", formulaId);
            throw new BusinessRuleException("exception.formula.line.single.qsp");
        }

        moveToPhaseIfRelabelled(layout, line, formulaId, label);
        applyValues(line, material, premix, request, lot, batch, notIncluded, level);
        recordMaterialChange(formula, previousMaterial, material, materialChanged);
        recordPremixChange(formula, previousPremix, premix, premixChanged);
        reconcilePremixUses(formulaId);

        log.info("Line {} of formula {} updated", lineId, formulaId);
        return finishWrite(formula, layout);
    }

    /**
     * Moves one line in a single operation - the drag gesture (AC11): into the named phase (created when missing),
     * right after {@code afterLineId} or first when it is {@code null}. A phase emptied by the move is deleted.
     *
     * @param formulaId the formula id
     * @param lineId the line to move
     * @param request the target phase and anchor
     * @return the whole composition
     * @throws ResourceNotFoundException if the formula, the line or the anchor line does not exist
     * @throws BusinessRuleException if the composition is locked, the label is too long, or the anchor sits in another
     * phase
     */
    public FormulaCompositionResponse moveLine(UUID formulaId, UUID lineId, MoveFormulaLineRequest request) {
        log.info("Moving line {} of formula {} to phase '{}' after {}", lineId, formulaId, request.phase(),
                request.afterLineId());
        Formula formula = loadUnlockedFormula(formulaId);
        String label = normalizePhase(request.phase());
        FormulaCompositionLayout layout = loadLayout(formulaId);
        FormulaPhaseLine line = requireLine(layout, lineId);

        if (request.afterLineId() == null) {
            layout.placeAfter(line, findOrCreatePhase(layout, formulaId, label), null);
            return finishWrite(formula, layout);
        }
        FormulaPhaseLine anchor = requireLine(layout, request.afterLineId());
        if (!anchor.getPhase().getLabel().equals(label)) {
            log.warn("Anchor line {} is not in phase '{}' of formula {}", anchor.getId(), label, formulaId);
            throw new BusinessRuleException("exception.formula.line.anchor.not.in.phase", anchor.getId(), label);
        }
        if (anchor != line) {
            layout.placeAfter(line, anchor.getPhase(), anchor);
        }
        return finishWrite(formula, layout);
    }

    /**
     * Rewrites the order of the formula's lines (AC11): phases in order of first appearance, lines in list order,
     * unlisted lines after the listed ones in their relative order.
     *
     * @param formulaId the formula id
     * @param request the wanted order
     * @return the whole composition
     * @throws ResourceNotFoundException if the formula does not exist
     * @throws BusinessRuleException if the composition is locked
     */
    public FormulaCompositionResponse reorderLines(UUID formulaId, ReorderFormulaLinesRequest request) {
        log.info("Reordering {} lines of formula {}", request.orderedLineIds().size(), formulaId);
        Formula formula = loadUnlockedFormula(formulaId);
        FormulaCompositionLayout layout = loadLayout(formulaId);
        layout.reorder(request.orderedLineIds());
        return finishWrite(formula, layout);
    }

    /**
     * Deletes one line (AC14), deleting its phase when it was the phase's last line, and records
     * {@code INGREDIENT_REMOVED} when the line held an ingredient - a raw material by its commercial name, a pre-mix by
     * its formula code (MP-691).
     *
     * @param formulaId the formula id
     * @param lineId the line id
     * @throws ResourceNotFoundException if the formula or the line does not exist
     * @throws BusinessRuleException if the composition is locked
     */
    public void deleteLine(UUID formulaId, UUID lineId) {
        log.info("Deleting line {} of formula {}", lineId, formulaId);
        Formula formula = loadUnlockedFormula(formulaId);
        FormulaCompositionLayout layout = loadLayout(formulaId);
        FormulaPhaseLine line = requireLine(layout, lineId);

        layout.remove(line);
        lineRepository.delete(line);
        if (line.getRawMaterial() != null) {
            auditService.recordLineMaterialRemoved(formula, line.getRawMaterial().getCommercialName());
        }
        if (line.getPremixFormula() != null) {
            auditService.recordLineMaterialRemoved(formula, line.getPremixFormula().getCode());
        }
        reconcilePremixUses(formulaId);
        finishWrite(formula, layout);
        log.info("Line {} of formula {} deleted", lineId, formulaId);
    }

    /**
     * Sets the reference weight every "quantity to weigh" is computed against (AC4).
     *
     * @param formulaId the formula id
     * @param request the new weight in grams
     * @return the whole composition
     * @throws ResourceNotFoundException if the formula does not exist
     * @throws BusinessRuleException if the composition is locked, or the weight is missing, not above 0 or above
     * {@link #MAX_REFERENCE_WEIGHT_G}
     */
    public FormulaCompositionResponse updateReferenceWeight(UUID formulaId, UpdateReferenceWeightRequest request) {
        log.info("Setting reference weight of formula {} to {} g", formulaId, request.referenceWeightG());
        Formula formula = loadUnlockedFormula(formulaId);
        BigDecimal weight = request.referenceWeightG();
        if (weight == null || weight.signum() <= 0 || weight.compareTo(MAX_REFERENCE_WEIGHT_G) > 0) {
            log.warn("Refusing reference weight {} on formula {}", weight, formulaId);
            throw new BusinessRuleException("exception.formula.reference.weight.out.of.range");
        }
        formula.setReferenceWeightG(weight);
        return FormulaCompositionMapper.toResponse(formulaId, weight,
                lineRepository.findCompositionByFormulaId(formulaId));
    }

    /**
     * Reads every operating procedure of a formula in one answer (MP-723 AC1-AC3): the general text, the text of each
     * phase and the instruction of each line.
     *
     * <p>
     * Three queries, the same three the composition read already uses. <strong>A locked composition does not refuse
     * this read</strong> (AC9): the procedures are shown while locked, they just cannot be edited.
     *
     * @param formulaId the formula id
     * @return the general procedure plus the per-phase and per-line texts, each keyed by the row's id
     * @throws ResourceNotFoundException if the formula does not exist
     */
    @Transactional(readOnly = true)
    public FormulaProceduresResponse getProcedures(UUID formulaId) {
        log.debug("Fetching operating procedures of formula {}", formulaId);
        Formula formula = formulaRepository.findById(formulaId).orElseThrow(() -> formulaNotFound(formulaId));
        return toProceduresResponse(formula, phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId));
    }

    /**
     * Writes the formula's general operating procedure (AC1) - the method for the whole formula.
     *
     * @param formulaId the formula id
     * @param request the new text; blank or {@code null} clears it
     * @return every procedure of the formula, so no second read is needed after the write
     * @throws ResourceNotFoundException if the formula does not exist
     * @throws BusinessRuleException if the composition is locked
     */
    public FormulaProceduresResponse updateGeneralProcedure(UUID formulaId, UpdateProcedureTextRequest request) {
        log.info("Writing the general operating procedure of formula {}", formulaId);
        Formula formula = loadUnlockedFormula(formulaId);
        String text = normalizeProcedureText(request.text());
        String previous = formula.getOperatingProcedure();
        if (!Objects.equals(previous, text)) {
            formula.setOperatingProcedure(text);
            // The subject is the formula itself, which the entry already names, so no detail is set.
            auditService.recordAttributeModified(formula, ATTRIBUTE_OPERATING_PROCEDURE, previous, text);
        }
        return toProceduresResponse(formula, phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId));
    }

    /**
     * Writes one phase's operating procedure (AC2) - the method for that phase alone.
     *
     * @param formulaId the formula id
     * @param phaseId the phase id, which must be a phase of that formula
     * @param request the new text; blank or {@code null} clears it
     * @return every procedure of the formula
     * @throws ResourceNotFoundException if the formula does not exist, or the phase is not one of its phases
     * @throws BusinessRuleException if the composition is locked
     */
    public FormulaProceduresResponse updatePhaseProcedure(UUID formulaId, UUID phaseId,
            UpdateProcedureTextRequest request) {
        log.info("Writing the operating procedure of phase {} of formula {}", phaseId, formulaId);
        Formula formula = loadUnlockedFormula(formulaId);
        String text = normalizeProcedureText(request.text());
        List<FormulaPhase> phases = phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId);
        FormulaPhase phase = requirePhase(phases, phaseId);

        String previous = phase.getOperatingProcedure();
        if (!Objects.equals(previous, text)) {
            phase.setOperatingProcedure(text);
            auditService.recordAttributeModified(formula, ATTRIBUTE_PHASE_PROCEDURE, previous, text, phase.getLabel());
        }
        return toProceduresResponse(formula, phases);
    }

    /**
     * Writes one line's short instruction (AC3), e.g. {@code "add below 35 °C"}.
     *
     * <p>
     * It succeeds on a line that holds <strong>no raw material</strong>: that column is nullable by design, and the
     * approved surface offers the instruction on every line. Such a line is named in the History by its id, since there
     * is no material name to resolve.
     *
     * @param formulaId the formula id
     * @param lineId the line id, which must be a line of that formula
     * @param request the new text; blank or {@code null} clears it
     * @return every procedure of the formula
     * @throws ResourceNotFoundException if the formula does not exist, or the line is not one of its lines
     * @throws BusinessRuleException if the composition is locked
     */
    public FormulaProceduresResponse updateLineInstruction(UUID formulaId, UUID lineId,
            UpdateProcedureTextRequest request) {
        log.info("Writing the instruction of line {} of formula {}", lineId, formulaId);
        Formula formula = loadUnlockedFormula(formulaId);
        String text = normalizeProcedureText(request.text());
        List<FormulaPhaseLine> lines = lineRepository.findCompositionByFormulaId(formulaId);
        FormulaPhaseLine line = requireLine(lines, lineId);

        String previous = line.getInstruction();
        if (!Objects.equals(previous, text)) {
            line.setInstruction(text);
            auditService.recordAttributeModified(formula, ATTRIBUTE_LINE_INSTRUCTION, previous, text,
                    lineSubject(line));
        }
        return FormulaCompositionMapper.toProceduresResponse(formula,
                phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId), lines);
    }

    /**
     * Renames one phase in a single write (AC6).
     *
     * <p>
     * Only the label of the existing phase row changes, so the phase keeps its id, its position, its lines and its
     * operating procedure, and every line of the phase shows the new name at once. Renaming the unnamed group - the
     * phase whose label is {@code ""} - is an ordinary rename of that row, which gives its lines that phase name.
     *
     * <p>
     * Refused (AC7), after trimming and with nothing written: a blank name, and a name another phase of the same
     * formula already carries. The comparison is the one the phase cell applies today - trimmed, and
     * <strong>case-sensitive</strong>, so two labels differing only in case remain two phases. The pre-check is
     * check-then-act and holds no lock, so {@code uq_formula_phase_formula_label} is the real backstop: the write is
     * flushed through {@link #saveOrTranslateLabelConflict(FormulaPhase)}, which turns the constraint violation into
     * the same {@link DuplicateResourceException} and the same message key the pre-check throws. Two concurrent renames
     * onto one label therefore both answer 409, never an opaque 500.
     *
     * @param formulaId the formula id
     * @param phaseId the phase id, which must be a phase of that formula
     * @param request the phase's new name
     * @return the whole composition, which is what the rename changes for the client
     * @throws ResourceNotFoundException if the formula does not exist, or the phase is not one of its phases
     * @throws BusinessRuleException if the composition is locked, the name is blank, or it exceeds
     * {@link FormulaPhase#MAX_LABEL_LENGTH}
     * @throws DuplicateResourceException if another phase of the same formula already carries that name
     */
    public FormulaCompositionResponse renamePhase(UUID formulaId, UUID phaseId, RenameFormulaPhaseRequest request) {
        log.info("Renaming phase {} of formula {} to '{}'", phaseId, formulaId, request.label());
        Formula formula = loadUnlockedFormula(formulaId);
        String label = normalizePhase(request.label());
        if (label.isEmpty()) {
            log.warn("Refusing to rename phase {} of formula {} to an empty name", phaseId, formulaId);
            throw new BusinessRuleException("validation.formula.phase.label.required");
        }
        List<FormulaPhase> phases = phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId);
        FormulaPhase phase = requirePhase(phases, phaseId);
        refuseLabelTakenByAnotherPhase(phases, phase, label);

        String previous = phase.getLabel();
        if (!label.equals(previous)) {
            phase.setLabel(label);
            saveOrTranslateLabelConflict(phase);
            auditService.recordAttributeModified(formula, ATTRIBUTE_PHASE_LABEL, previous, label, label);
            log.info("Phase {} of formula {} renamed from '{}' to '{}'", phaseId, formulaId, previous, label);
        }
        return FormulaCompositionMapper.toResponse(formulaId, formula.getReferenceWeightG(),
                lineRepository.findCompositionByFormulaId(formulaId));
    }

    /**
     * Flushes a relabelled phase, translating {@code uq_formula_phase_formula_label} into the precise
     * {@link DuplicateResourceException} rather than letting the raw {@link DataIntegrityViolationException} surface as
     * an opaque 500 - the same idiom as {@link FormulaService} uses for the formula code.
     *
     * <p>
     * This is the backstop for the check-then-act race between {@link #refuseLabelTakenByAnotherPhase} and this write,
     * which is not executed under a lock: two concurrent renames of two phases of one formula onto the same label both
     * pass the pre-check, and the second is stopped here. It carries the pre-check's own message key, so the race and
     * the pre-check are indistinguishable to the caller (AC7).
     *
     * <p>
     * The flush is EXPLICIT because it is what makes the violation land inside this method; left to the transaction's
     * own flush it would be raised by the composition read below, outside any translation.
     */
    private void saveOrTranslateLabelConflict(FormulaPhase phase) {
        try {
            phaseRepository.saveAndFlush(phase);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Rename of phase {} to '{}' rejected by the per-formula label constraint", phase.getId(),
                    phase.getLabel());
            throw new DuplicateResourceException("exception.formula.phase.label.already.exists", ex, phase.getLabel());
        }
    }

    /**
     * Copies a formula's composition onto a just-created duplicate (AC10): every phase and line with its raw material,
     * its pre-mix reference, phase, percentage, QSP flag, the "Not included" pair and order - NEVER the lot nor the
     * batch, which belong to the source's trials. Two statements whatever the size of the composition, plus the
     * reconciliation of the copy's own usage record. Called by {@link FormulaService#create} inside its transaction.
     *
     * <p>
     * The duplicate KEEPS its pre-mix lines and gets its OWN {@code formula_premix_use} rows (MP-691 design section 7):
     * the copied references are real references, so the pre-mixes they name gain one daughter each.
     *
     * @param sourceFormulaId the formula being duplicated
     * @param targetFormulaId the new formula, already persisted in this transaction
     */
    public void copyComposition(UUID sourceFormulaId, UUID targetFormulaId) {
        String auditUser = SecurityContextHelper.getCurrentUsername();
        int phases = phaseRepository.copyPhases(sourceFormulaId, targetFormulaId, auditUser, DateTimeUtils.nowUtc());
        int lines = lineRepository.copyLines(sourceFormulaId, targetFormulaId, auditUser, DateTimeUtils.nowUtc());
        reconcilePremixUses(targetFormulaId);
        log.info("Copied {} phases and {} lines from formula {} to {}", phases, lines, sourceFormulaId,
                targetFormulaId);
    }

    /**
     * Reads a pre-mix's ingredient tree, priced for ONE industrial site (MP-691 AC2, AC3, AC8, AC-E1, AC-E2).
     *
     * <p>
     * {@code premixFormulaId} is the PRE-MIX whose ingredients are read; {@code siteId} is the site of the formula
     * being EDITED, not the pre-mix's own, because that is where the product is made. Only the site drives the prices,
     * which is why the editing formula's id is not needed.
     *
     * <p>
     * <strong>This read serves figures, never verdicts (design decision D3).</strong> Nothing is weighted, summed or
     * refused here: the em dash with its reason, the cost footer's excluded count and the "total is not 100 %" warning
     * are produced by the client-side cost calculation that owns MP-690's exclusion reasons. Its arithmetic has one
     * server copy, {@link FormulaCostMath}, which prices the variant's estimated cost per kg (MP-729 AC4) from this
     * same tree; the two must change together.
     *
     * <p>
     * <strong>Nothing is refused at read time.</strong> The walk stops at {@link #MAX_PREMIX_DEPTH} levels and a
     * pre-mix met again on its own path is not expanded, so pre-existing data that breaks a WRITE rule still renders
     * instead of failing the grid. A formula that does not carry the pre-mix flag is read like any other: S4 is a write
     * rule, and refusing here would break a grid whose line was written while the flag was still set.
     *
     * <p>
     * <strong>Statement count is bounded by the DEPTH of the tree, not by its size.</strong> One lookup of the pre-mix,
     * one line query per GENERATION - at most {@link #MAX_PREMIX_DEPTH}, each formula loaded once - and then ONE
     * batched resolution of every leaf through {@link RawMaterialSiteDataService#findSiteData(List, UUID)}, whatever
     * the number of leaves. There is no second price path and no stored price.
     *
     * <p>
     * <strong>The records BUILT are bounded too</strong> - by the number of distinct {@code (formula, depth)} pairs,
     * not by the product of the per-level fan-out: {@link PremixTreeMapper} memoises each subtree for the duration of
     * one call, so a sub-pre-mix named by several lines is built once and shared. The response itself is unchanged.
     *
     * @param premixFormulaId the pre-mix formula whose ingredients are read
     * @param siteId the EDITING formula's industrial site, which the leaf prices are resolved for
     * @return the priced tree
     * @throws ResourceNotFoundException if no formula has that id
     */
    @Transactional(readOnly = true)
    public PremixTreeResponse getPremixTree(UUID premixFormulaId, UUID siteId) {
        log.debug("Reading the ingredient tree of pre-mix {} priced at site {}", premixFormulaId, siteId);
        Formula premix =
                formulaRepository.findById(premixFormulaId).orElseThrow(() -> formulaNotFound(premixFormulaId));

        Map<UUID, List<FormulaPhaseLine>> linesByFormula = loadTreeLines(Set.of(premixFormulaId), MAX_PREMIX_DEPTH);
        Map<UUID, List<FormulaPhaseLine>> ingredientLines = ingredientLinesByFormula(linesByFormula);
        Map<UUID, RawmaterialSiteDataResponse> siteDataByMaterial = resolveLeafSiteData(linesByFormula, siteId);
        List<PremixTreeNodeResponse> nodes = PremixTreeMapper.toNodes(premixFormulaId, ingredientLines,
                siteDataByMaterial, sharesByLine(ingredientLines), MAX_PREMIX_DEPTH);

        return new PremixTreeResponse(premix.getId(), premix.getCode(),
                premix.getName() == null ? FormulaMapper.NO_FORMULA_NAME : premix.getName(), siteId,
                PremixCompositionMath.totalPercent(filledShares(linesByFormula.get(premixFormulaId))),
                deepestDepth(nodes), nodes);
    }

    /**
     * Reads a formula's Screening tab in one answer (MP-727): its aggregated raw materials, the active alert labels and
     * each row's warnings for those labels.
     *
     * <p>
     * The rows follow {@link FormulaScreeningAggregator}'s rules - pre-mixes expanded, "Not included" contributions
     * removed according to whether this formula is itself a pre-mix, survivors renormalised to 100, one row per raw
     * material. Lines and shares are loaded and derived as {@link #getPremixTree(UUID, UUID)} does, over
     * {@link #SCREENING_GENERATIONS} generations, and the walk expands at most {@link #MAX_PREMIX_DEPTH} pre-mix
     * levels.
     *
     * <p>
     * <strong>Read-only and blind to the composition lock</strong>: nothing is refused at read time. Statements: the
     * formula, one line query per DISTINCT formula reached, one for the alert labels and one for every row's warnings,
     * the last skipped when there is no row.
     *
     * @param formulaId the formula to screen
     * @return the screening, rows sorted by total percentage descending then by commercial name
     * @throws ResourceNotFoundException if the formula does not exist
     */
    @Transactional(readOnly = true)
    public FormulaScreeningResponse getScreeningRawMaterials(UUID formulaId) {
        log.debug("Screening the raw materials of formula {}", formulaId);
        Formula formula = formulaRepository.findById(formulaId).orElseThrow(() -> formulaNotFound(formulaId));
        boolean isPremix = Boolean.TRUE.equals(formula.getIsPremix());

        Map<UUID, List<FormulaPhaseLine>> ingredientLines =
                ingredientLinesByFormula(loadTreeLines(Set.of(formulaId), SCREENING_GENERATIONS));
        List<FormulaScreeningAggregator.ScreenedRawMaterial> rows = FormulaScreeningAggregator.aggregate(formulaId,
                ingredientLines, sharesByLine(ingredientLines), isPremix, MAX_PREMIX_DEPTH);

        List<AlertLabel> alertLabels = warningService.findActiveAlertLabels();
        List<UUID> rawMaterialIds =
                rows.stream().map(FormulaScreeningAggregator.ScreenedRawMaterial::rawMaterialId).toList();
        Map<UUID, List<ScreeningWarningResponse>> warningsByRawMaterial = FormulaScreeningMapper
                .toWarningsByRawMaterial(warningService.findActiveWarnings(rawMaterialIds), alertLabels);

        return new FormulaScreeningResponse(formulaId, isPremix,
                FormulaScreeningMapper.toAlertLabelResponseList(alertLabels),
                rows.stream().map(row -> toScreeningRow(row, warningsByRawMaterial)).toList());
    }

    /**
     * The pre-mixes' own totals, AS ENTERED, for the ingredient search (MP-691 AC5), in ONE query whatever the number
     * of candidates.
     *
     * <p>
     * Package-private and called by {@link FormulaService#searchPremixCandidates(String, UUID)}: the composition's
     * lines are read in exactly one place, so the total served beside a candidate and the shares served inside its tree
     * are the same arithmetic ({@link PremixCompositionMath}).
     *
     * <p>
     * It carries no {@code @Transactional} of its own, deliberately: the caller is already
     * {@code @Transactional(readOnly = true)} and this method joins that transaction, so an annotation here would
     * either be redundant or - were the proxy unable to advise a non-public method - a guarantee that silently did
     * nothing. The same holds for {@link #clearNotIncludedLevels(UUID)} and
     * {@link #requireEveryNotIncludedLineHasLevel(UUID)}.
     *
     * @param formulaIds the pre-mix formulas whose totals are wanted
     * @return one entry per formula that has at least one FILLED line; a formula with none is absent, and its total is
     * {@code 0}
     */
    Map<UUID, BigDecimal> findPremixTotals(Collection<UUID> formulaIds) {
        if (formulaIds.isEmpty()) {
            return Map.of();
        }
        return lineRepository.findFilledLineShares(formulaIds).stream()
                .collect(Collectors.groupingBy(PremixLineShareRow::formulaId)).entrySet().stream().collect(Collectors
                        .toMap(Map.Entry::getKey, entry -> PremixCompositionMath.totalPercent(entry.getValue())));
    }

    /**
     * The ingredient-tree nodes of SEVERAL pre-mixes, each priced at the site it is needed for, in a number of
     * statements that does not grow with the number of pre-mixes (MP-729 AC4).
     *
     * <p>
     * Backs {@link FormulaCostService}, which prices the pre-mix lines of a whole page of variants' latest formulas.
     * Every node is the one {@link #getPremixTree(UUID, UUID)} serves for the same {@code (pre-mix, site)} pair - same
     * lines, same shares, same leaf site data, same {@link #MAX_PREMIX_DEPTH} cap and same cycle guard - because both
     * go through the same walk ({@link #loadTreeLines(Set, int)}) and the same {@link PremixTreeMapper}. Only the shape
     * of the loading differs:
     *
     * <pre>
     * lines       one query per GENERATION across every requested tree, at most MAX_PREMIX_DEPTH
     * site data   one findSiteData resolution per DISTINCT site, covering the leaves of every tree loaded
     * </pre>
     *
     * <p>
     * A site's resolution may include leaves of trees only needed at another site: a lookup per material, so the extra
     * ids change no figure, and splitting them would cost per-site tree walks for no statement saved. The pre-mix row
     * itself is not read - its code and name are not part of the nodes.
     *
     * <p>
     * Package-private with no {@code @Transactional} of its own, for the reason given on
     * {@link #findPremixTotals(Collection)}: it joins the caller's read-only transaction.
     *
     * @param premixIdsBySite the pre-mixes to read, grouped by the EDITING formula's site they are priced at
     * @return the first-level nodes by site id, then by pre-mix id; an empty list for a pre-mix with no ingredient
     */
    Map<UUID, Map<UUID, List<PremixTreeNodeResponse>>> findPremixTreeNodes(Map<UUID, Set<UUID>> premixIdsBySite) {
        if (premixIdsBySite.isEmpty()) {
            return Map.of();
        }
        Set<UUID> roots = premixIdsBySite.values().stream().flatMap(Set::stream)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<UUID, List<FormulaPhaseLine>> linesByFormula = loadTreeLines(roots, MAX_PREMIX_DEPTH);
        Map<UUID, List<FormulaPhaseLine>> ingredientLines = ingredientLinesByFormula(linesByFormula);
        Map<UUID, BigDecimal> shares = sharesByLine(ingredientLines);

        Map<UUID, Map<UUID, List<PremixTreeNodeResponse>>> nodesBySite = new HashMap<>();
        premixIdsBySite.forEach((siteId, premixIds) -> {
            Map<UUID, RawmaterialSiteDataResponse> siteData = resolveLeafSiteData(linesByFormula, siteId);
            nodesBySite.put(siteId,
                    premixIds.stream().collect(Collectors.toMap(Function.identity(), premixId -> PremixTreeMapper
                            .toNodes(premixId, ingredientLines, siteData, shares, MAX_PREMIX_DEPTH))));
        });
        log.debug("Read the ingredient trees of {} pre-mix(es) at {} site(s)", roots.size(), premixIdsBySite.size());
        return nodesBySite;
    }

    /**
     * Clears the exclusion level on every line of a formula that stops being a pre-mix (MP-691 rule S7), keeping the
     * "Not included" flag itself.
     *
     * <p>
     * Package-private and called by {@link FormulaService} inside the transaction that flips {@code is_premix} from
     * {@code TRUE} to {@code FALSE}. It deliberately does NOT go through the composition lock: the flip is a change to
     * a formula ATTRIBUTE, which MP-612 allows whatever the composition's status, and the level it clears would
     * otherwise survive on a formula where the question has no meaning.
     *
     * @param formulaId the formula whose lines are cleared
     */
    void clearNotIncludedLevels(UUID formulaId) {
        int cleared = lineRepository.clearNotIncludedLevels(formulaId);
        if (cleared > 0) {
            log.info("Cleared the exclusion level of {} line(s) of formula {}, which is no longer a pre-mix", cleared,
                    formulaId);
        }
    }

    /**
     * Refuses to make a formula a pre-mix while one of its lines is marked "Not included" with no level (MP-691 rule
     * S7).
     *
     * <p>
     * Such a line is legal before the flip and incomplete after it, and the formulator is never asked because the box
     * is already ticked. Package-private and called by {@link FormulaService} before it flips {@code is_premix} from
     * {@code FALSE} to {@code TRUE}, so the refusal aborts the whole update rather than leaving a half-applied edit.
     *
     * @param formulaId the formula about to become a pre-mix
     * @throws BusinessRuleException if any line is ticked with no level
     */
    void requireEveryNotIncludedLineHasLevel(UUID formulaId) {
        long incomplete = lineRepository.countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull(formulaId);
        if (incomplete > 0) {
            log.warn("Refusing to make formula {} a pre-mix: {} line(s) are Not included with no level", formulaId,
                    incomplete);
            throw new BusinessRuleException("exception.formula.premix.not.included.level.missing");
        }
    }

    private Formula loadUnlockedFormula(UUID formulaId) {
        Formula formula = formulaRepository.findWithStatusById(formulaId).orElseThrow(() -> formulaNotFound(formulaId));
        if (Boolean.TRUE.equals(formula.getStatus().getLocksComposition())) {
            log.warn("Refusing a composition write on locked formula {} (status {})", formulaId,
                    formula.getStatus().getCode());
            throw new BusinessRuleException("exception.formula.composition.locked", formula.getCode(),
                    formula.getStatus().getLabel());
        }
        return formula;
    }

    private FormulaCompositionLayout loadLayout(UUID formulaId) {
        return FormulaCompositionLayout.of(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId),
                lineRepository.findCompositionByFormulaId(formulaId));
    }

    private FormulaPhaseLine requireLine(FormulaCompositionLayout layout, UUID lineId) {
        return layout.findLine(lineId).orElseThrow(() -> lineNotFound(lineId));
    }

    private FormulaPhaseLine requireLine(List<FormulaPhaseLine> lines, UUID lineId) {
        return lines.stream().filter(line -> line.getId().equals(lineId)).findFirst()
                .orElseThrow(() -> lineNotFound(lineId));
    }

    private FormulaPhase requirePhase(List<FormulaPhase> phases, UUID phaseId) {
        return phases.stream().filter(phase -> phase.getId().equals(phaseId)).findFirst().orElseThrow(() -> {
            log.warn("Formula phase not found with ID: {}", phaseId);
            return new ResourceNotFoundException("exception.formula.phase.not.found.by.id", phaseId);
        });
    }

    /**
     * Refuses a rename onto a label another phase of the same formula already carries (AC7). The pre-check runs on the
     * phases already loaded, so it costs no query; the per-formula unique constraint is the backstop under it.
     */
    private void refuseLabelTakenByAnotherPhase(List<FormulaPhase> phases, FormulaPhase renamed, String label) {
        boolean taken = phases.stream()
                .anyMatch(other -> !other.getId().equals(renamed.getId()) && other.getLabel().equals(label));
        if (taken) {
            log.warn("Refusing to rename phase {} to '{}', already used by another phase of formula {}",
                    renamed.getId(), label, renamed.getFormulaId());
            throw new DuplicateResourceException("exception.formula.phase.label.already.exists", label);
        }
    }

    /**
     * Normalises a procedure write: a blank or whitespace-only text means "not set" and is stored as {@code NULL}, so
     * "not set" has one spelling. A text that is not blank is stored UNCHANGED - the author's newlines and indentation
     * are content - and is never length-checked, which AC13 forbids.
     */
    private static String normalizeProcedureText(String text) {
        return text == null || text.isBlank() ? null : text;
    }

    /**
     * The subject a line's History entry names, as the approved DB design settled it (section 6.4): a human-readable
     * label AND the line's own id, rendered {@code "Lavender oil (3f1c…)"}.
     *
     * <p>
     * BOTH PARTS ARE NEEDED. The readable part is the raw material's commercial name, resolved now so a later rename of
     * the material does not rewrite the trail, falling back to the phase's label for a line that holds no material -
     * which the approved surface allows and AC3 requires. But a readable label alone is neither unique nor stable: the
     * same raw material can sit on a line in two different phases, and two material-less lines of one phase would
     * produce indistinguishable rows. The id is what makes the entry unambiguous, and it is written as plain text, not
     * as a foreign key, because the trail is append-only and outlives the rows it describes.
     *
     * <p>
     * A material-less line of the unnamed group has no readable part at all, so the entry carries the id alone rather
     * than an empty label in front of it.
     */
    private static String lineSubject(FormulaPhaseLine line) {
        RawMaterial material = line.getRawMaterial();
        String readable = material != null ? material.getCommercialName() : line.getPhase().getLabel();
        String id = line.getId().toString();
        return readable == null || readable.isBlank() ? id : readable + " (" + id + ")";
    }

    private FormulaProceduresResponse toProceduresResponse(Formula formula, List<FormulaPhase> phases) {
        return FormulaCompositionMapper.toProceduresResponse(formula, phases,
                lineRepository.findCompositionByFormulaId(formula.getId()));
    }

    private ResourceNotFoundException lineNotFound(UUID lineId) {
        log.warn("Formula line not found with ID: {}", lineId);
        return new ResourceNotFoundException("exception.formula.line.not.found.by.id", lineId);
    }

    private FormulaPhase findOrCreatePhase(FormulaCompositionLayout layout, UUID formulaId, String label) {
        return layout.findPhase(label).orElseGet(() -> {
            FormulaPhase created = phaseRepository.save(FormulaPhase.builder().formulaId(formulaId).label(label)
                    .sortOrder(layout.orderedPhases().size()).build());
            layout.appendPhase(created);
            log.debug("Created phase '{}' on formula {}", label, formulaId);
            return created;
        });
    }

    private void moveToPhaseIfRelabelled(FormulaCompositionLayout layout, FormulaPhaseLine line, UUID formulaId,
            String label) {
        if (!label.equals(line.getPhase().getLabel())) {
            layout.append(line, findOrCreatePhase(layout, formulaId, label));
        }
    }

    private FormulaCompositionResponse finishWrite(Formula formula, FormulaCompositionLayout layout) {
        List<FormulaPhase> emptied = layout.removeEmptyPhases();
        if (!emptied.isEmpty()) {
            phaseRepository.deleteAll(emptied);
            log.debug("Deleted {} emptied phase(s) of formula {}", emptied.size(), formula.getId());
        }
        layout.renumber();
        return toResponse(formula, layout);
    }

    private FormulaCompositionResponse toResponse(Formula formula, FormulaCompositionLayout layout) {
        return FormulaCompositionMapper.toResponse(formula.getId(), formula.getReferenceWeightG(),
                layout.orderedLines());
    }

    private String normalizePhase(String phase) {
        String label = phase == null ? UNNAMED_PHASE : phase.strip();
        if (label.length() > FormulaPhase.MAX_LABEL_LENGTH) {
            throw new BusinessRuleException("exception.formula.line.text.too.long");
        }
        return label;
    }

    private String normalizeLot(String lot) {
        if (lot == null || lot.isBlank()) {
            return null;
        }
        String stripped = lot.strip();
        if (stripped.length() > FormulaPhaseLine.MAX_LOT_LENGTH) {
            throw new BusinessRuleException("exception.formula.line.text.too.long");
        }
        return stripped;
    }

    private void validatePercentage(BigDecimal percentage) {
        if (percentage != null && (percentage.signum() < 0 || percentage.compareTo(MAX_PERCENTAGE) > 0)) {
            throw new BusinessRuleException("exception.formula.line.percentage.out.of.range");
        }
    }

    private void validateLotShape(String lot, UUID batchId, UUID rawMaterialId) {
        if (lot != null && batchId != null) {
            throw new BusinessRuleException("exception.formula.line.lot.and.batch.both.set");
        }
        if (batchId != null && rawMaterialId == null) {
            throw new BusinessRuleException("exception.formula.line.batch.requires.raw.material");
        }
    }

    /**
     * Rule S1 - a line holds AT MOST ONE reference (MP-691 AC7).
     *
     * <p>
     * An EMPTY line, both references {@code null}, stays legal: MP-690 creates one before the formulator picks
     * anything, which is why {@code chk_formula_phase_line_single_reference} says "never both" rather than "exactly
     * one". What is refused as unreferenced is a line asserting an EXCLUSION with nothing to exclude: "Not included" is
     * a statement about an ingredient, and on a row that names none it would put a nameless entry in the regulatory
     * exclusion list.
     */
    private void validateReferences(UUID rawMaterialId, UUID premixFormulaId, boolean notIncluded) {
        if (rawMaterialId != null && premixFormulaId != null) {
            log.warn("Refusing a line holding both raw material {} and pre-mix {}", rawMaterialId, premixFormulaId);
            throw new BusinessRuleException("exception.formula.line.single.reference");
        }
        if (rawMaterialId == null && premixFormulaId == null && notIncluded) {
            log.warn("Refusing the Not included flag on a line that references neither a raw material nor a pre-mix");
            throw new BusinessRuleException("exception.formula.line.reference.required");
        }
    }

    /**
     * A pre-mix line's lot is TYPED free text only: batch suggestions belong to a raw material (MP-691). Checked before
     * {@link #validateLotShape(String, UUID, UUID)} so the refusal names the real reason instead of asking for a raw
     * material the line is never going to have.
     */
    private void validatePremixBatch(UUID premixFormulaId, UUID batchId) {
        if (premixFormulaId != null && batchId != null) {
            log.warn("Refusing batch {} on a line referencing pre-mix {}", batchId, premixFormulaId);
            throw new BusinessRuleException("exception.formula.line.premix.batch.not.allowed");
        }
    }

    /**
     * Rule S5 - the exclusion level is required exactly when the ticked line belongs to a formula that is ITSELF a
     * pre-mix, and must be absent everywhere else (MP-691 AC11).
     *
     * <p>
     * An ordinary UNTICKED line of a pre-mix is {@code (FALSE, NULL)} and is the commonest row there is, so none of the
     * three refusals below may touch it.
     *
     * @param formula the formula being edited, whose own pre-mix flag decides whether the question is asked
     * @param notIncluded whether the line is ticked
     * @param requestedLevel the submitted level CODE, or {@code null}
     * @return the level to store, {@code null} when the question does not apply
     * @throws BusinessRuleException if the level is unknown, missing where it is required, or set where it is not
     */
    private NotIncludedLevel resolveNotIncludedLevel(Formula formula, boolean notIncluded, String requestedLevel) {
        NotIncludedLevel level = parseNotIncludedLevel(requestedLevel, formula.getId());
        boolean premixFormula = Boolean.TRUE.equals(formula.getIsPremix());
        if (level != null && !premixFormula) {
            log.warn("Refusing an exclusion level on formula {}, which is not a pre-mix", formula.getId());
            throw new BusinessRuleException("exception.formula.line.not.included.level.not.premix");
        }
        if (level != null && !notIncluded) {
            log.warn("Refusing an exclusion level on a line of formula {} that is not marked Not included",
                    formula.getId());
            throw new BusinessRuleException("exception.formula.line.not.included.level.needs.flag");
        }
        if (level == null && notIncluded && premixFormula) {
            log.warn("Refusing a Not included line with no level on pre-mix formula {}", formula.getId());
            throw new BusinessRuleException("exception.formula.line.not.included.level.required");
        }
        return level;
    }

    /**
     * Reads the submitted level code without letting an unknown value surface as an opaque failure: it is matched
     * against the enum rather than handed to {@code valueOf}, so a typo is refused with its own message naming the
     * value.
     *
     * <p>
     * <strong>This is the AUTHORITY, not the first filter.</strong> The shape of the value is refused one layer earlier
     * by {@code UpdateFormulaLineRequest}'s {@code @Pattern} and {@code @Size}, so by the time a value reaches here it
     * is already known to be short and free of control characters. That ordering is the point: the refusal below
     * renders the submitted value as {@code {0}}, and nothing untrusted may be rendered - or logged - before it has
     * been through a whitelist. The log line therefore names the FORMULA, never the value, so an embedded newline
     * cannot forge a log record even if the annotation were ever dropped.
     *
     * @param code the submitted level code, already shape-checked by Jakarta Validation
     * @param formulaId the formula being edited, logged instead of the submitted text
     * @return the matching level, or {@code null} when nothing was submitted
     * @throws BusinessRuleException if the code matches no level
     */
    private NotIncludedLevel parseNotIncludedLevel(String code, UUID formulaId) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String wanted = code.strip();
        return Arrays.stream(NotIncludedLevel.values()).filter(value -> value.name().equals(wanted)).findFirst()
                .orElseThrow(() -> {
                    log.warn("Refusing an unknown exclusion level on formula {}", formulaId);
                    return new BusinessRuleException("exception.formula.line.not.included.level.unknown", wanted);
                });
    }

    /**
     * Refuses a reference change that still carries the PREVIOUS ingredient's lot or batch: a lot is a batch number of
     * one ingredient, and carrying it across a change would record a wrong traceability link. The client clears them.
     *
     * <p>
     * <strong>EITHER reference changing arms the rule, in both directions</strong> (MP-691): a line may hold a raw
     * material or a pre-mix, and both carry a typed lot, so pre-mix &rarr; raw material, raw material &rarr; pre-mix
     * and pre-mix &rarr; another pre-mix are the same mistake as raw material &rarr; another raw material. Keying the
     * guard on the raw material alone let the first of those through and stamped a pre-mix's typed lot onto a newly
     * assigned raw material.
     *
     * <p>
     * A line that held NEITHER reference is exempt: an empty row's typed lot belongs to no previous ingredient, so
     * naming one for the first time while keeping the text is not a carried-over traceability link and the refusal's
     * message - "the lot belongs to the previous raw material" - would be untrue.
     */
    private void refuseStaleLot(FormulaPhaseLine line, boolean materialChanged, boolean premixChanged, String lot,
            UUID batchId) {
        boolean referenceChanged = materialChanged || premixChanged;
        boolean heldAnIngredient = line.getRawMaterial() != null || line.getPremixFormula() != null;
        if (!referenceChanged || !heldAnIngredient) {
            return;
        }
        boolean keepsBatch = batchId != null && line.getBatch() != null && line.getBatch().getId().equals(batchId);
        boolean keepsLot = lot != null && lot.equals(line.getLot());
        if (keepsBatch || keepsLot) {
            log.warn("Refusing to keep the previous material's lot on line {}", line.getId());
            throw new BusinessRuleException("exception.formula.line.lot.of.previous.raw.material");
        }
    }

    /**
     * Resolves the requested raw material. The line's current material is kept as is - its eligibility is not
     * re-checked, so an unrelated edit still works after its status changed or was unticked (MP-706 AC2). A NEWLY
     * assigned material must exist and carry an internal status that is usable in formulas.
     */
    private RawMaterial resolveMaterial(RawMaterial current, UUID requestedId) {
        if (requestedId == null) {
            return null;
        }
        if (current != null && current.getId().equals(requestedId)) {
            return current;
        }
        RawMaterial material = rawMaterialRepository.findById(requestedId).orElseThrow(() -> {
            log.warn("Raw material not found with ID: {}", requestedId);
            return new ResourceNotFoundException("exception.raw.material.not.found.by.id", requestedId);
        });
        InternalStatusFormulaUseRow status =
                internalStatusRepository.findFormulaUseByRawmaterialId(requestedId).orElseThrow(() -> {
                    log.warn("Raw material {} has no internal status and cannot enter a composition", requestedId);
                    return new BusinessRuleException("exception.formula.line.raw.material.no.status",
                            material.getCommercialName());
                });
        if (!RawMaterialFormulaEligibility.isEligible(status.usableInFormula())) {
            log.warn("Raw material {} has status {} which is not usable in formulas", requestedId,
                    status.internalStatusCode());
            throw new BusinessRuleException("exception.formula.line.raw.material.not.eligible",
                    material.getCommercialName(), status.internalStatusCode());
        }
        return material;
    }

    /**
     * Resolves the requested batch. A batch already linked to the line is kept on an unrelated edit even when it is
     * held at another site (AC23); a NEWLY picked batch must be a batch of the line's raw material, held at the
     * formula's industrial site (AC20).
     */
    private RawmaterialBatch resolveBatch(Formula formula, FormulaPhaseLine line, RawMaterial material, UUID batchId,
            boolean materialChanged) {
        if (batchId == null) {
            return null;
        }
        RawmaterialBatch current = line.getBatch();
        if (!materialChanged && current != null && current.getId().equals(batchId)) {
            return current;
        }
        RawmaterialBatch batch = batchRepository.findWithStatusById(batchId).orElseThrow(() -> {
            log.warn("Batch not found with ID: {}", batchId);
            return new ResourceNotFoundException("exception.batch.not.found.by.id", batchId);
        });
        if (!batch.getRawmaterialId().equals(material.getId())) {
            throw new BusinessRuleException("exception.formula.line.batch.not.of.raw.material",
                    batch.getInternalLotNo(), material.getCommercialName());
        }
        if (!batch.getSiteId().equals(formula.getSite().getId())) {
            throw new BusinessRuleException("exception.formula.line.batch.other.site", batch.getInternalLotNo());
        }
        return batch;
    }

    /**
     * Resolves the requested pre-mix, applying rules S4, S3 and S2 in that order (MP-691 AC1, AC6).
     *
     * <p>
     * A pre-mix already on the line is kept AS IS and is not re-checked, exactly as
     * {@link #resolveMaterial(RawMaterial, UUID)} keeps the line's current raw material: otherwise an unrelated edit -
     * a percentage, a phase - would start failing because the graph grew deeper somewhere else, and the formulator
     * would be unable to repair the line the refusal is about.
     *
     * <p>
     * <strong>The ceiling measures the WHOLE chain, not only the attached subtree</strong> (rule S2): what is compared
     * with {@link #MAX_PREMIX_DEPTH} is {@code premixChainDepth(requestedId) + heightAbove(formulaId)} - how deep the
     * requested pre-mix nests BELOW itself, plus how deep the formula being edited already sits INSIDE other
     * compositions. Measuring only downwards let nesting grow one legal save at a time: edit P1 and attach P2, then
     * edit P2 and attach P3, and so on, every single save passing a check that never looked up.
     *
     * <p>
     * <strong>The sum is right because of an OFFSET worth naming.</strong> {@code premixChainDepth} counts the
     * requested pre-mix and its descendants; {@code heightAbove} counts the formula's STRICT ancestors. Neither counts
     * the formula being edited - so when the top of the upward chain is an ordinary final formula, which is not a
     * pre-mix level at all, counting it compensates exactly for the uncounted edited pre-mix and the figure is the
     * number of pre-mix levels. When the top is itself a pre-mix nobody consumes there is nothing to compensate, which
     * is why {@link #heightAbove(UUID, Set, Map)} counts such a top as a level of its own: without that, P2 could be
     * attached to P1, P3 to P2 and so on to P6, every save reading at or under the ceiling, leaving a stored chain six
     * pre-mix levels deep whose root no formula could ever consume.
     *
     * @param current the pre-mix the line holds today, or {@code null}
     * @param formulaId the formula being edited, which may never appear inside its own composition
     * @param requestedId the pre-mix the request names, or {@code null}
     * @return the pre-mix formula to store, or {@code null}
     * @throws ResourceNotFoundException if the named formula does not exist
     * @throws BusinessRuleException if it is not a pre-mix, would create a cycle, or would take the whole chain past
     * {@link #MAX_PREMIX_DEPTH} levels
     */
    private Formula resolvePremix(Formula current, UUID formulaId, UUID requestedId) {
        if (requestedId == null) {
            return null;
        }
        if (current != null && current.getId().equals(requestedId)) {
            return current;
        }
        Formula premix = formulaRepository.findById(requestedId).orElseThrow(() -> formulaNotFound(requestedId));
        if (!Boolean.TRUE.equals(premix.getIsPremix())) {
            log.warn("Formula {} is not a pre-mix and cannot be used as an ingredient", premix.getCode());
            throw new BusinessRuleException("exception.formula.line.premix.not.a.premix");
        }
        if (wouldContainItself(formulaId, requestedId)) {
            log.warn("Refusing pre-mix {} on formula {}: the formula would contain itself", premix.getCode(),
                    formulaId);
            throw new BusinessRuleException("exception.formula.line.premix.cycle");
        }
        int below = premixChainDepth(requestedId, new HashSet<>(), new HashMap<>());
        int above = heightAbove(formulaId, new HashSet<>(), new HashMap<>());
        if (below + above > MAX_PREMIX_DEPTH) {
            log.warn("Refusing pre-mix {} on formula {}: the whole chain would nest {} levels ({} below, {} above)",
                    premix.getCode(), formulaId, below + above, below, above);
            throw new BusinessRuleException("exception.formula.line.premix.too.deep", MAX_PREMIX_DEPTH);
        }
        return premix;
    }

    /**
     * Rule S3 - whether referencing {@code premixFormulaId} would make {@code formulaId} contain itself, directly or
     * through other pre-mixes (MP-691 AC6).
     *
     * <p>
     * <strong>A pre-mix met twice on DIFFERENT paths is not a cycle.</strong> One preservative base reused by two
     * sub-pre-mixes is the normal case in this domain - a DIAMOND - and a flood fill with a single {@code seen} set
     * reports it as a cycle and refuses a perfectly legal composition. The walk is therefore depth-first with an
     * ON-PATH set, which is what makes a hit a back edge, plus a separate {@code settled} set that only deduplicates:
     * re-walking a pre-mix already walked to exhaustion could find nothing the first walk did not, and skipping it is
     * what keeps a wide graph linear instead of exponential. This walk is the ONE authority for the rule: the client
     * previews neither the cycle nor the depth and relies on this refusal.
     *
     * @param formulaId the formula being edited
     * @param premixFormulaId the pre-mix about to be referenced
     * @return true when the reference would close a loop
     */
    private boolean wouldContainItself(UUID formulaId, UUID premixFormulaId) {
        return reachesFormula(premixFormulaId, formulaId, new HashSet<>(), new HashSet<>());
    }

    /** One depth-first step of the cycle walk; see {@link #wouldContainItself(UUID, UUID)}. */
    private boolean reachesFormula(UUID current, UUID formulaId, Set<UUID> onPath, Set<UUID> settled) {
        if (current.equals(formulaId) || onPath.contains(current)) {
            return true;
        }
        if (settled.contains(current)) {
            return false;
        }
        onPath.add(current);
        for (UUID child : lineRepository.findDistinctPremixFormulaIdsByFormulaId(current)) {
            if (reachesFormula(child, formulaId, onPath, settled)) {
                return true;
            }
        }
        onPath.remove(current);
        settled.add(current);
        return false;
    }

    /**
     * Rule S2 - how many levels of pre-mix the given pre-mix nests, counting itself: {@code 1} when it references no
     * pre-mix of its own (MP-691 AC6).
     *
     * <p>
     * The {@code onPath} guard keeps the measurement terminating on data that already holds a loop - a cycle is refused
     * by {@link #wouldContainItself(UUID, UUID)} before this runs, so the guard is a belt and not the rule - and
     * {@code measured} memoises a shared sub-pre-mix so a diamond costs one walk rather than two.
     */
    private int premixChainDepth(UUID premixFormulaId, Set<UUID> onPath, Map<UUID, Integer> measured) {
        Integer known = measured.get(premixFormulaId);
        if (known != null) {
            return known;
        }
        if (!onPath.add(premixFormulaId)) {
            return 0;
        }
        int deepestChild = 0;
        for (UUID child : lineRepository.findDistinctPremixFormulaIdsByFormulaId(premixFormulaId)) {
            deepestChild = Math.max(deepestChild, premixChainDepth(child, onPath, measured));
        }
        onPath.remove(premixFormulaId);
        int depth = deepestChild + 1;
        measured.put(premixFormulaId, depth);
        return depth;
    }

    /**
     * Rule S2, the other half - how many levels sit ABOVE the given formula: the length of the longest UPWARD chain of
     * formulas that consume it (MP-691 AC6).
     *
     * <p>
     * It walks {@link FormulaPremixUseRepository#findConsumingFormulaIdsByPremixFormulaId(UUID)} - the same edge
     * {@link FormulaService#findDaughters(UUID)} reads, in the same direction - rather than the lines, because that
     * record is the one index of "who consumes this" and is reconciled after every write that could change it.
     *
     * <p>
     * <strong>A top of the chain that is ITSELF an unconsumed pre-mix counts as a level; an ordinary final formula does
     * not.</strong> That is the whole asymmetry, and it is what makes the sum in
     * {@link #resolvePremix(Formula, UUID, UUID)} count pre-mix levels rather than something one short of them: the
     * edited formula is never counted by either walk, so a non-pre-mix top compensates for it (see that method's offset
     * note) while a pre-mix top does not. So an ordinary formula that nothing consumes still answers {@code 0} - after
     * one query plus one flag read - and a pre-mix that nothing consumes answers {@code 1}, which is the level it will
     * itself occupy once someone consumes it. Without this, a six-deep chain could be assembled one legal save at a
     * time whenever its root was a pre-mix nobody consumes.
     *
     * <p>
     * The {@code onPath} guard keeps the measurement terminating on data that already holds a loop - the write rules
     * forbid one, but rows written before them, or by a fix-up script, must not hang a request - and {@code measured}
     * memoises a shared consumer so a diamond above the formula costs one walk rather than two. Both mirror
     * {@link #premixChainDepth(UUID, Set, Map)} exactly; only the direction differs.
     *
     * @param formulaId the formula being edited
     * @param onPath the formulas between the start and this step, so a loop terminates
     * @param measured the heights already settled, so a diamond is walked once
     * @return the number of levels above {@code formulaId}
     */
    private int heightAbove(UUID formulaId, Set<UUID> onPath, Map<UUID, Integer> measured) {
        Integer known = measured.get(formulaId);
        if (known != null) {
            return known;
        }
        if (!onPath.add(formulaId)) {
            return 0;
        }
        int highestConsumer = 0;
        for (UUID consumer : premixUseRepository.findConsumingFormulaIdsByPremixFormulaId(formulaId)) {
            highestConsumer = Math.max(highestConsumer, heightAbove(consumer, onPath, measured) + 1);
        }
        onPath.remove(formulaId);
        int height = highestConsumer == 0 ? unconsumedTopLevels(formulaId) : highestConsumer;
        measured.put(formulaId, height);
        return height;
    }

    /**
     * The levels a top of the upward chain contributes on its own: {@code 1} when it carries the pre-mix flag,
     * {@code 0} when it is an ordinary final formula (MP-691 AC6).
     *
     * @param formulaId the formula no other formula consumes
     * @return {@code 1} for a pre-mix, {@code 0} otherwise - including when no formula has that id
     */
    private int unconsumedTopLevels(UUID formulaId) {
        return Boolean.TRUE.equals(formulaRepository.findIsPremixById(formulaId).orElse(false)) ? 1 : 0;
    }

    /**
     * Writes the line's new values, applying the two references MUTUALLY EXCLUSIVELY (MP-691 AC7, design section 8.2).
     *
     * <p>
     * This is a FULL replacement, so a request naming a pre-mix on a line that holds a raw material must clear that raw
     * material - and its picked batch, which belongs to a raw material - rather than leave both references set and let
     * the flush fail {@code chk_formula_phase_line_single_reference} with a raw constraint violation. "Both at once" is
     * already refused by {@link #validateReferences(UUID, UUID, boolean)}; this method is what makes the swap itself
     * correct.
     */
    private void applyValues(FormulaPhaseLine line, RawMaterial material, Formula premix,
            UpdateFormulaLineRequest request, String lot, RawmaterialBatch batch, boolean notIncluded,
            NotIncludedLevel level) {
        if (premix != null) {
            line.setPremixFormula(premix);
            line.setRawMaterial(null);
            line.setBatch(null);
        } else {
            line.setPremixFormula(null);
            line.setRawMaterial(material);
            line.setBatch(batch);
        }
        line.setPercentage(request.percentage());
        line.setIsQsp(request.isQsp());
        line.setLot(lot);
        line.setNotIncluded(notIncluded);
        line.setNotIncludedLevel(level);
    }

    private void recordMaterialChange(Formula formula, RawMaterial previous, RawMaterial current,
            boolean materialChanged) {
        if (!materialChanged) {
            return;
        }
        if (previous != null) {
            auditService.recordLineMaterialRemoved(formula, previous.getCommercialName());
        }
        if (current != null) {
            auditService.recordLineMaterialAdded(formula, current.getCommercialName());
        }
    }

    /**
     * Records a pre-mix arriving on or leaving a composition line, with the pre-mix's CODE as the event detail (MP-691,
     * design section 8.2).
     *
     * <p>
     * It reuses MP-690's two event types rather than adding one: {@code INGREDIENT_ADDED} and
     * {@code INGREDIENT_REMOVED} describe an INGREDIENT, and a pre-mix line is an ingredient. The code rather than the
     * name because {@code formula.name} is nullable while the code is unique and not null, and because the audit trail
     * resolves display values at write time so a later rename cannot rewrite history.
     */
    private void recordPremixChange(Formula formula, Formula previous, Formula current, boolean premixChanged) {
        if (!premixChanged) {
            return;
        }
        if (previous != null) {
            auditService.recordLineMaterialRemoved(formula, previous.getCode());
        }
        if (current != null) {
            auditService.recordLineMaterialAdded(formula, current.getCode());
        }
    }

    /**
     * Rule S6 - makes the formula's {@code formula_premix_use} rows equal the DISTINCT pre-mix references of its lines
     * (MP-691 AC10, design section 7).
     *
     * <p>
     * This is the record's ONE writer. The rule is one row per {@code (formula, pre-mix)} pair even when two lines name
     * the same pre-mix - the table's {@code UNIQUE} constraint forbids a second - and the row goes with the LAST line
     * that referenced it. It runs at the end of every write that can change which pre-mixes a formula's lines
     * reference: {@code updateLine}, {@code deleteLine} and {@code copyComposition}. {@code moveLine} and
     * {@code reorderLines} change only positions, and {@code addLine} creates an EMPTY line that references nothing -
     * all three are deliberately not reconciled, because for them this method could only compare the record with
     * itself.
     *
     * <p>
     * Two statements when nothing changed, which is the common case. The line query is JPQL, so the pending insert,
     * update or delete of the write that called it is flushed first and the record is reconciled against what the
     * composition now says. MP-612's readers - {@code /daughters} and the pre-mix flag-off guard - are untouched and
     * start telling the truth the moment these rows exist.
     *
     * <p>
     * <strong>The insert is IDEMPOTENT, because this read-modify-write is not atomic.</strong> Nothing serialises two
     * concurrent line writes of the same formula: both read "not recorded yet" and both insert, and without the guard
     * the loser's flush raises {@code uq_formula_premix_use} as a 500. The target state is idempotent by definition -
     * one row per pair - so each missing row goes in through
     * {@link FormulaPremixUseRepository#insertUseIfAbsent(UUID, UUID, UUID, String, java.time.ZonedDateTime)}, which is
     * a no-op when the row is already there. The cost is one statement per NEWLY referenced pre-mix, and a line write
     * adds at most one.
     *
     * @param formulaId the formula whose record is reconciled
     */
    private void reconcilePremixUses(UUID formulaId) {
        List<UUID> referenced = lineRepository.findDistinctPremixFormulaIdsByFormulaId(formulaId);
        List<UUID> recorded = premixUseRepository.findPremixFormulaIdsByFormulaId(formulaId);

        List<UUID> obsolete = recorded.stream().filter(premixId -> !referenced.contains(premixId)).toList();
        if (!obsolete.isEmpty()) {
            long removed = premixUseRepository.deleteByFormula_IdAndPremixFormula_IdIn(formulaId, obsolete);
            log.info("Formula {} no longer consumes {} pre-mix(es)", formulaId, removed);
        }

        List<UUID> missing = referenced.stream().filter(premixId -> !recorded.contains(premixId)).toList();
        if (missing.isEmpty()) {
            return;
        }
        String auditUser = SecurityContextHelper.getCurrentUsername();
        ZonedDateTime auditDate = DateTimeUtils.nowUtc();
        int inserted = missing.stream().mapToInt(premixId -> premixUseRepository.insertUseIfAbsent(UUID.randomUUID(),
                formulaId, premixId, auditUser, auditDate)).sum();
        log.info("Formula {} now consumes {} further pre-mix(es); {} usage row(s) were already recorded", formulaId,
                inserted, missing.size() - inserted);
    }

    /**
     * Loads the composition lines of every formula a walk may expand, generation by generation, in ONE query per
     * generation (MP-691 AC8, MP-727, MP-729 AC4).
     *
     * <p>
     * Generation {@code 0} is the roots' own lines; generation {@code g} holds the lines of the pre-mixes the previous
     * generation's lines reference, so at most {@code generations} generations are loaded. The pre-mix tree (one root
     * or a whole variant page of roots) passes {@link #MAX_PREMIX_DEPTH}: the pre-mixes themselves plus the pre-mixes
     * referenced at depths 1 to 4, so a pre-mix node at the last depth of its own tree has no children rendered, which
     * is exactly the cap - enforced by {@link PremixTreeMapper} through its {@code maxDepth}, so a formula loaded
     * because it sits closer to ANOTHER root changes nothing. The screening passes {@link #SCREENING_GENERATIONS}, one
     * more, because its root need not be a pre-mix level. Each distinct formula is loaded once, so a diamond, or a
     * sub-pre-mix shared by several roots, is read once.
     *
     * @param roots the formulas the walk starts at
     * @param generations how many generations of lines to load, the roots' own included
     * @return their lines and those of every formula the walk may expand, keyed by formula id; a formula with no line
     * maps to an empty list
     */
    private Map<UUID, List<FormulaPhaseLine>> loadTreeLines(Set<UUID> roots, int generations) {
        Map<UUID, List<FormulaPhaseLine>> linesByFormula = new HashMap<>();
        Set<UUID> generation = roots;
        for (int level = 0; level < generations && !generation.isEmpty(); level++) {
            Map<UUID, List<FormulaPhaseLine>> loaded = loadCompositions(generation);
            linesByFormula.putAll(loaded);
            generation = loaded.values().stream().flatMap(List::stream).map(FormulaPhaseLine::getPremixFormula)
                    .filter(Objects::nonNull).map(Formula::getId).filter(id -> !linesByFormula.containsKey(id))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }
        return linesByFormula;
    }

    /**
     * One generation's compositions in ONE query, grouped by formula in display order.
     *
     * @param formulaIds the formulas to read, never empty
     * @return an entry for EVERY requested formula - an empty list when it has no line - so that the walk never asks
     * for it again
     */
    private Map<UUID, List<FormulaPhaseLine>> loadCompositions(Set<UUID> formulaIds) {
        Map<UUID, List<FormulaPhaseLine>> loaded = new HashMap<>();
        formulaIds.forEach(formulaId -> loaded.put(formulaId, new ArrayList<>()));
        lineRepository.findCompositionByFormulaIdIn(formulaIds)
                .forEach(line -> loaded.get(line.getFormulaId()).add(line));
        return loaded;
    }

    /**
     * Resolves EVERY leaf of the tree at the requested site in ONE batched call (MP-691 AC2, AC3, design section 2.1
     * case 4).
     *
     * <p>
     * It reuses {@link RawMaterialSiteDataService#findSiteData(List, UUID)} - the same resolution the grid's own
     * raw-material rows go through - so a pre-mix line's ingredients and the raw-material lines beside it can never
     * report different prices for the same material at the same site. There is deliberately no second price path and
     * nothing is stored.
     *
     * @param linesByFormula every line the tree may render
     * @param siteId the EDITING formula's industrial site
     * @return the site data of each leaf that exists, keyed by raw material id
     */
    private Map<UUID, RawmaterialSiteDataResponse> resolveLeafSiteData(Map<UUID, List<FormulaPhaseLine>> linesByFormula,
            UUID siteId) {
        List<UUID> leafIds =
                linesByFormula.values().stream().flatMap(List::stream).map(FormulaPhaseLine::getRawMaterial)
                        .filter(Objects::nonNull).map(RawMaterial::getId).distinct().toList();
        if (leafIds.isEmpty()) {
            return Map.of();
        }
        return siteDataService.findSiteData(leafIds, siteId).stream()
                .collect(Collectors.toMap(RawmaterialSiteDataResponse::rawMaterialId, Function.identity()));
    }

    /**
     * Keeps only the INGREDIENT lines of each formula the tree or the screening may expand, in the composition's own
     * order (design section 2.1 case 1; MP-727 AC2).
     *
     * <p>
     * An EMPTY line - neither reference - contributes no node and no screened row, because it is not an ingredient,
     * including when it carries the QSP flag. Filtering here rather than in {@link PremixTreeMapper} or
     * {@link FormulaScreeningAggregator} keeps the one definition of "filled" ({@link #isFilled(FormulaPhaseLine)})
     * beside the share arithmetic that depends on it. Package-private so the aggregator's tests derive their input the
     * same way.
     *
     * @param linesByFormula every line the walk may expand, keyed by formula id
     * @return the ingredient lines, keyed by formula id; a formula whose lines are all empty maps to an empty list
     */
    static Map<UUID, List<FormulaPhaseLine>> ingredientLinesByFormula(
            Map<UUID, List<FormulaPhaseLine>> linesByFormula) {
        return linesByFormula.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                entry -> entry.getValue().stream().filter(FormulaCompositionService::isFilled).toList()));
    }

    /**
     * Each ingredient line's effective share inside its OWN pre-mix, keyed by line id (MP-691 AC2, design section 2.1
     * case 2).
     *
     * <p>
     * The arithmetic stays here, in {@link PremixCompositionMath}'s own layer, so the shares served inside a tree, the
     * total served beside a search candidate and the screening's percentages can never disagree; the mapper and
     * {@link FormulaScreeningAggregator} are handed the figures. A line id is a primary key, so one map carries every
     * formula's lines without collision. Package-private so the aggregator's tests derive their input the same way.
     *
     * @param ingredientLinesByFormula the ingredient lines of every formula the tree may render
     * @return one entry per ingredient line
     */
    static Map<UUID, BigDecimal> sharesByLine(Map<UUID, List<FormulaPhaseLine>> ingredientLinesByFormula) {
        Map<UUID, BigDecimal> shareByLineId = new HashMap<>();
        ingredientLinesByFormula.values().forEach(lines -> {
            BigDecimal typedShares = PremixCompositionMath.sumOfTypedShares(filledShares(lines));
            lines.forEach(line -> shareByLineId.put(line.getId(),
                    PremixCompositionMath.effectiveShare(line.getIsQsp(), line.getPercentage(), typedShares)));
        });
        return shareByLineId;
    }

    /** The FILLED lines of one formula, projected to what the share arithmetic reads. */
    private static List<PremixLineShareRow> filledShares(List<FormulaPhaseLine> lines) {
        return lines == null ? List.of()
                : lines.stream().filter(FormulaCompositionService::isFilled)
                        .map(line -> new PremixLineShareRow(line.getFormulaId(), line.getIsQsp(), line.getPercentage()))
                        .toList();
    }

    /** Whether a line references an ingredient at all. Both references set is refused before any write. */
    private static boolean isFilled(FormulaPhaseLine line) {
        return line.getRawMaterial() != null || line.getPremixFormula() != null;
    }

    /** One screened row with its warnings attached; a raw material with no warning gets an empty list. */
    private static ScreeningRawMaterialRowResponse toScreeningRow(FormulaScreeningAggregator.ScreenedRawMaterial row,
            Map<UUID, List<ScreeningWarningResponse>> warningsByRawMaterial) {
        return new ScreeningRawMaterialRowResponse(row.rawMaterialId(), row.commercialName(), row.totalPercentage(),
                row.phases(), row.viaPremixCodes(), warningsByRawMaterial.getOrDefault(row.rawMaterialId(), List.of()));
    }

    /** The deepest level present in a built tree; {@code 0} when the pre-mix has no ingredients. */
    private static int deepestDepth(List<PremixTreeNodeResponse> nodes) {
        return nodes.stream().mapToInt(node -> node.children().isEmpty() ? node.depth() : deepestDepth(node.children()))
                .max().orElse(0);
    }

    private static UUID idOf(RawMaterial material) {
        return material == null ? null : material.getId();
    }

    private static UUID idOf(Formula formula) {
        return formula == null ? null : formula.getId();
    }

    private ResourceNotFoundException formulaNotFound(UUID formulaId) {
        log.warn("Formula not found with ID: {}", formulaId);
        return new ResourceNotFoundException("exception.formula.not.found.by.id", formulaId);
    }
}
