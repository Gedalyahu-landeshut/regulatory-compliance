package com.genericsoftware.regplatform.core.mapper.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCompositionResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaProceduresResponse;
import com.genericsoftware.regplatform.core.dto.formula.LineBatchResponse;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Static utility mapper for a formula's composition (MP-690): {@link FormulaPhaseLine} to {@link FormulaLineResponse}.
 *
 * <p>
 * The mapper reads only associations the caller has already initialised - the line's phase, raw material, referenced
 * pre-mix formula and batch with its status are fetch-joined by
 * {@code FormulaPhaseLineRepository#findCompositionByFormulaId} or were loaded by the write that set them - so mapping
 * never triggers a lazy load.
 *
 * @since 1.0
 */
public final class FormulaCompositionMapper {

    /** Commercial name served for a line with no raw material yet. */
    private static final String NO_COMMERCIAL_NAME = "";

    /** General procedure served for a formula whose procedure is not set (MP-723). */
    private static final String NO_PROCEDURE_TEXT = "";

    private FormulaCompositionMapper() {
    }

    /**
     * Maps a formula's lines to its composition response.
     *
     * @param formulaId the formula id
     * @param referenceWeightG the formula's reference weight in grams
     * @param orderedLines the lines, already in display order (phase order, then line order)
     * @return the composition response
     */
    public static FormulaCompositionResponse toResponse(UUID formulaId, BigDecimal referenceWeightG,
            List<FormulaPhaseLine> orderedLines) {
        return new FormulaCompositionResponse(formulaId, referenceWeightG,
                orderedLines.stream().map(FormulaCompositionMapper::toLineResponse).toList());
    }

    /**
     * Maps one line.
     *
     * <p>
     * The pre-mix trio is read through the line's {@code premixFormula} association, fetch-joined by the composition
     * query, so a pre-mix line costs no extra round trip. A {@code null} pre-mix name becomes
     * {@link FormulaMapper#NO_FORMULA_NAME} - the column is nullable and the client's type is not - and so does the
     * code of a line that references no pre-mix at all.
     *
     * @param line the line, with its phase, raw material, pre-mix formula and batch initialised
     * @return the line response
     */
    public static FormulaLineResponse toLineResponse(FormulaPhaseLine line) {
        FormulaPhase phase = line.getPhase();
        RawMaterial rawMaterial = line.getRawMaterial();
        Formula premix = line.getPremixFormula();
        return new FormulaLineResponse(line.getId(), phase.getId(), phase.getLabel(), phase.getSortOrder(),
                line.getSortOrder(), rawMaterial == null ? null : rawMaterial.getId(),
                rawMaterial == null ? NO_COMMERCIAL_NAME : rawMaterial.getCommercialName(),
                premix == null ? null : premix.getId(),
                premix == null ? FormulaMapper.NO_FORMULA_NAME : premix.getCode(),
                premix == null || premix.getName() == null ? FormulaMapper.NO_FORMULA_NAME : premix.getName(),
                line.getPercentage(), line.getIsQsp(), line.getLot(), toBatchResponse(line.getBatch()),
                line.getNotIncluded(), toLevelCode(line.getNotIncludedLevel()));
    }

    /**
     * An exclusion level as the CODE the API serves, {@code null} when the line carries none.
     *
     * <p>
     * The enum is never serialised by name elsewhere and never as an ordinal: {@code "THIS_PREMIX"} /
     * {@code "FINAL_FORMULA"} is the contract of both {@code FormulaLineResponse#notIncludedLevel} and
     * {@code PremixTreeNodeResponse#notIncludedLevel}, so the expression lives here once and {@link PremixTreeMapper}
     * reads it rather than repeating it.
     *
     * @param level the stored level, or {@code null}
     * @return the level's code, or {@code null}
     */
    public static String toLevelCode(NotIncludedLevel level) {
        return level == null ? null : level.name();
    }

    /**
     * Maps a formula's three kinds of operating procedure into one answer (MP-723): the general text, then the texts of
     * the phases and of the lines, each keyed by the row's own id.
     *
     * <p>
     * A phase or a line whose text is {@code NULL} or blank is <strong>left out</strong> of its map. That is what lets
     * the grid style "this phase has a procedure" from the answer alone, with no extra flag; the general text is
     * instead always present, served as {@code ""} when it is not set, because there is exactly one of it.
     *
     * <p>
     * Order is preserved from the caller's lists, so the answer of two identical reads is byte-identical.
     *
     * @param formula the formula, carrying its general procedure
     * @param phases the formula's phases, in display order
     * @param lines the formula's lines, in display order
     * @return the procedures response
     * @see FormulaProceduresResponse
     */
    public static FormulaProceduresResponse toProceduresResponse(Formula formula, List<FormulaPhase> phases,
            List<FormulaPhaseLine> lines) {
        return new FormulaProceduresResponse(formula.getId(), textOrEmpty(formula.getOperatingProcedure()),
                textsById(phases, FormulaPhase::getId, FormulaPhase::getOperatingProcedure),
                textsById(lines, FormulaPhaseLine::getId, FormulaPhaseLine::getInstruction));
    }

    /**
     * Maps the picked batch of a line.
     *
     * @param batch the batch with its status initialised, or {@code null}
     * @return the batch response, or {@code null} when no batch is picked
     */
    public static LineBatchResponse toBatchResponse(RawmaterialBatch batch) {
        if (batch == null) {
            return null;
        }
        BatchStatus status = batch.getBatchStatus();
        return new LineBatchResponse(batch.getId(), batch.getSupplierLotNo(), batch.getInternalLotNo(),
                batch.getSiteId(), batch.getBatchStatusId(), status == null ? null : status.getCode(),
                status == null ? null : status.getLabel(), status == null ? null : status.getColor());
    }

    /**
     * Collects the rows that carry a text into an id-keyed map, dropping the ones that do not. Insertion-ordered, so
     * the map mirrors the caller's display order.
     */
    private static <T> Map<UUID, String> textsById(List<T> rows, Function<T, UUID> idOf, Function<T, String> textOf) {
        return rows.stream().filter(row -> hasText(textOf.apply(row)))
                .collect(Collectors.toMap(idOf, textOf, (first, second) -> first, LinkedHashMap::new));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String textOrEmpty(String value) {
        return hasText(value) ? value : NO_PROCEDURE_TEXT;
    }
}
