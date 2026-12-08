package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link FormulaPhaseLine} entities (MP-690).
 *
 * @since 1.0
 */
@Repository
public interface FormulaPhaseLineRepository extends JpaRepository<FormulaPhaseLine, UUID> {

    /**
     * Reads a formula's whole composition in ONE query, in display order: phase {@code sortOrder}, then line
     * {@code sortOrder}.
     *
     * <p>
     * Every association the composition response renders is fetch-joined - the phase, the raw material, the referenced
     * pre-mix formula (MP-691, its {@code code} and {@code name} are rendered on a pre-mix line), the picked batch and
     * its status - and all of them are to-one, so there is no collection fetch and no cartesian product. Nothing is
     * lazily loaded afterwards.
     *
     * @param formulaId the formula id
     * @return the formula's lines, phase, material, pre-mix formula and batch initialised
     */
    @Query("""
            SELECT l FROM FormulaPhaseLine l
            JOIN FETCH l.phase p
            LEFT JOIN FETCH l.rawMaterial
            LEFT JOIN FETCH l.premixFormula
            LEFT JOIN FETCH l.batch b
            LEFT JOIN FETCH b.batchStatus
            WHERE l.formulaId = :formulaId
            ORDER BY p.sortOrder, l.sortOrder
            """)
    List<FormulaPhaseLine> findCompositionByFormulaId(@Param("formulaId") UUID formulaId);

    /**
     * Reads the whole composition of SEVERAL formulas in ONE query: the same fetch joins as
     * {@link #findCompositionByFormulaId(UUID)}, grouped by formula and in display order within each.
     *
     * <p>
     * Backs the batched pre-mix pricing of a page of variants (MP-729 AC4): one call per tree GENERATION, whatever the
     * number of pre-mixes in it. Rows are ordered by formula id, then phase {@code sortOrder}, then line
     * {@code sortOrder}, so grouping them by formula keeps each formula's display order.
     *
     * @param formulaIds the formulas whose lines are read; never empty - callers return early
     * @return their lines, phase, material, pre-mix formula and batch initialised; a formula with no line contributes
     * no row
     */
    @Query("""
            SELECT l FROM FormulaPhaseLine l
            JOIN FETCH l.phase p
            LEFT JOIN FETCH l.rawMaterial
            LEFT JOIN FETCH l.premixFormula
            LEFT JOIN FETCH l.batch b
            LEFT JOIN FETCH b.batchStatus
            WHERE l.formulaId IN :formulaIds
            ORDER BY l.formulaId, p.sortOrder, l.sortOrder
            """)
    List<FormulaPhaseLine> findCompositionByFormulaIdIn(@Param("formulaIds") Collection<UUID> formulaIds);

    /**
     * Codes of the formulas with at least one line holding the given raw material, sorted. Backs the raw-material
     * delete guard, which must name the formulas before the {@code ON DELETE RESTRICT} foreign key refuses opaquely.
     *
     * @param rawMaterialId the raw material id
     * @return the distinct formula codes, empty when the material is used nowhere
     */
    @Query("""
            SELECT DISTINCT f.code FROM FormulaPhaseLine l
            JOIN Formula f ON f.id = l.formulaId
            WHERE l.rawMaterial.id = :rawMaterialId
            ORDER BY f.code
            """)
    List<String> findFormulaCodesByRawMaterialId(@Param("rawMaterialId") UUID rawMaterialId);

    /**
     * Codes of the formulas with at least one line linked to the given batch, sorted. Backs the batch delete guard
     * (AC24 as amended).
     *
     * @param batchId the batch id
     * @return the distinct formula codes, empty when the batch is picked nowhere
     */
    @Query("""
            SELECT DISTINCT f.code FROM FormulaPhaseLine l
            JOIN Formula f ON f.id = l.formulaId
            WHERE l.batch.id = :batchId
            ORDER BY f.code
            """)
    List<String> findFormulaCodesByBatchId(@Param("batchId") UUID batchId);

    /**
     * The DISTINCT pre-mix formulas a formula's lines reference (MP-691, design section 7).
     *
     * <p>
     * This is the authoritative answer to "what does this formula consume", from which {@code formula_premix_use} is
     * reconciled after every composition write. Two lines naming the same pre-mix yield ONE id, which is exactly the
     * record's {@code UNIQUE (formula_id, premix_formula_id)} rule.
     *
     * @param formulaId the formula id
     * @return the distinct referenced pre-mix formula ids, empty when the formula consumes none
     */
    @Query("""
            SELECT DISTINCT l.premixFormula.id FROM FormulaPhaseLine l
            WHERE l.formulaId = :formulaId AND l.premixFormula IS NOT NULL
            """)
    List<UUID> findDistinctPremixFormulaIdsByFormulaId(@Param("formulaId") UUID formulaId);

    /**
     * The FILLED lines of the given formulas, projected down to what the MP-691 share arithmetic needs (design section
     * 2.1, cases 1 and 2).
     *
     * <p>
     * "Filled" is "exactly one reference is set"; because {@code chk_formula_phase_line_single_reference} forbids both,
     * "at least one" is the same test and is the one expressible here. An EMPTY line is excluded on purpose - it
     * contributes no node and no percentage, <strong>including when it carries {@code is_qsp}</strong>, which is
     * storable today since nothing ties the QSP flag to a reference. Without that exclusion a pre-mix whose filled
     * lines total 40 would report a total of 100 and silently suppress AC5's warning.
     *
     * <p>
     * ONE query for any number of formulas, so pricing a whole tree or ranking a whole candidate list costs one round
     * trip rather than one per pre-mix.
     *
     * @param formulaIds the formulas whose lines are read; never empty - callers return early
     * @return one row per filled line, in no particular order
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.formula.PremixLineShareRow(
                   l.formulaId,
                   l.isQsp,
                   l.percentage)
            FROM FormulaPhaseLine l
            WHERE l.formulaId IN :formulaIds
              AND (l.rawMaterial IS NOT NULL OR l.premixFormula IS NOT NULL)
            """)
    List<PremixLineShareRow> findFilledLineShares(@Param("formulaIds") Collection<UUID> formulaIds);

    /**
     * The FILLED lines of the given formulas, in grid order, projected down to what the estimated cost per kg needs
     * (MP-729 AC4, see {@code FormulaCostService}).
     *
     * <p>
     * ONE query for any number of formulas - a whole page of variants' latest formulas costs one round trip. Rows are
     * ordered by formula, then phase {@code sortOrder}, then line {@code sortOrder}: the cost's majority-currency
     * tie-break is "first in grid order", so the order is part of the result, exactly as in
     * {@link #findCompositionByFormulaId(UUID)}. An EMPTY line is excluded: it contributes to no total and no cost,
     * including when it carries {@code is_qsp}.
     *
     * @param formulaIds the formulas to cost; never empty - callers return early
     * @return one row per filled line, grouped by formula and in grid order within each
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.formula.FormulaCostLineRow(
                   l.formulaId,
                   s.id,
                   f.referenceWeightG,
                   rm.id,
                   pf.id,
                   l.percentage,
                   l.isQsp)
            FROM FormulaPhaseLine l
            JOIN l.phase p
            JOIN Formula f ON f.id = l.formulaId
            JOIN f.site s
            LEFT JOIN l.rawMaterial rm
            LEFT JOIN l.premixFormula pf
            WHERE l.formulaId IN :formulaIds
              AND (l.rawMaterial IS NOT NULL OR l.premixFormula IS NOT NULL)
            ORDER BY l.formulaId, p.sortOrder, l.sortOrder
            """)
    List<FormulaCostLineRow> findCostLinesByFormulaIdIn(@Param("formulaIds") Collection<UUID> formulaIds);

    /**
     * Counts the lines of a formula that are marked "Not included" with no level (MP-691 rule S7).
     *
     * <p>
     * Backs the refusal to make a formula a pre-mix while such a line exists: the pair {@code (TRUE, NULL)} is legal
     * before the flip and incomplete after it, and the formulator is never asked because the box is already ticked.
     *
     * @param formulaId the formula id
     * @return the number of incomplete lines, {@code 0} when the flip is safe
     */
    long countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull(UUID formulaId);

    /**
     * Clears the exclusion level on every line of a formula, keeping the "Not included" flag itself (MP-691 rule S7).
     *
     * <p>
     * Run in the same transaction as the {@code is_premix} flag going {@code TRUE -> FALSE}: the level names a position
     * in a nesting relation, so on a formula that is no longer a pre-mix it means nothing and
     * {@code chk_formula_phase_line_not_included_level_needs_flag}'s sibling rule - "NULL on a formula that is not a
     * pre-mix" - is a service rule this statement upholds. One statement whatever the size of the composition.
     *
     * <p>
     * {@code flushAutomatically} so the pending {@code is_premix} change lands first; deliberately NOT
     * {@code clearAutomatically}, because clearing the persistence context would DETACH the very {@code Formula} the
     * caller is still updating, auditing and mapping, and its lazy associations would then fail to initialise. That
     * caller loads no composition line in the same transaction, so nothing stale can be read.
     *
     * @param formulaId the formula whose lines are cleared
     * @return the number of lines that carried a level
     */
    @Modifying(flushAutomatically = true)
    @Query("""
            UPDATE FormulaPhaseLine l SET l.notIncludedLevel = NULL
            WHERE l.formulaId = :formulaId AND l.notIncludedLevel IS NOT NULL
            """)
    int clearNotIncludedLevels(@Param("formulaId") UUID formulaId);

    /**
     * Copies every line of the source formula onto the target formula in ONE statement - raw material, pre-mix
     * reference, percentage, QSP flag, the "Not included" FLAG, order and the line's instruction (MP-723 AC12) - and
     * deliberately NEVER the lot, the batch nor the exclusion LEVEL (MP-690 AC10, MP-691).
     *
     * <p>
     * The column list is explicit, so it must carry every column that is composition CONTENT. {@code premix_formula_id}
     * and {@code not_included} are content (MP-691, design section 7): left out, duplicating a formula would turn each
     * pre-mix line of the copy into an EMPTY line - both references {@code NULL}, a row the constraints happily accept
     * - and drop the exclusion flag with it. The lot and the batch stay out, which is MP-690's AC10 and not an
     * oversight.
     *
     * <p>
     * <strong>{@code not_included_level} selects {@code NULL}, exactly as the lot and the batch do.</strong>
     * {@link com.genericsoftware.regplatform.core.service.formula.FormulaService#create} builds every new formula with
     * {@code isPremix(false)}, the duplicate included, and a level on a formula that is not a pre-mix is precisely the
     * state the approved design calls invalid (rule S5). Carrying it would leave each ticked line of the copy
     * permanently uneditable: the next {@code PUT} on it refuses with
     * {@code exception.formula.line.not.included.level.not.premix}, and the formulator has no way to clear a value the
     * copy was born with. The flag itself is kept, which is the same shape S7 leaves behind when a formula stops being
     * a pre-mix.
     *
     * <p>
     * <strong>{@code instruction} is copied while {@code lot} and {@code rawmaterial_batch_id} stay
     * {@code NULL}</strong>, and that difference is intentional: an instruction is part of HOW the formula is made, so
     * it belongs to the duplicate, whereas a lot and a batch are traceability links to the source's own trials.
     *
     * <p>
     * <strong>The column lists are enumerated, so a new line column is lost silently until it is added to BOTH the
     * {@code INSERT} list and the {@code SELECT} list</strong> - no error is raised, the duplicate simply comes out
     * missing the value. {@code FormulaCompositionCopyH2IT#copyLines_copiesInstruction_when_duplicating} is what keeps
     * {@code instruction} in both, and it runs without Docker.
     *
     * <p>
     * The timestamp cast is spelled {@code TIMESTAMP WITH TIME ZONE}, the standard name, rather than PostgreSQL's
     * {@code TIMESTAMPTZ} alias - the same type on the real database, and the only spelling the H2 test profile also
     * understands.
     *
     * <p>
     * Must run after {@link FormulaPhaseRepository#copyPhases(UUID, UUID, String, ZonedDateTime)}: each copied line is
     * attached to the target's phase carrying the same label, which is exact because a label is unique per formula.
     *
     * @param sourceFormulaId the formula being duplicated
     * @param targetFormulaId the newly created formula
     * @param auditUser the user recorded in {@code created_by} / {@code modified_by}
     * @param auditDate the instant recorded in {@code created_date} / {@code modified_date}
     * @return the number of lines copied
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
            INSERT INTO formula_phase_line (formula_id, formula_phase_id, rawmaterial_id, premix_formula_id,
                                            percentage, is_qsp, lot, rawmaterial_batch_id, not_included,
                                            not_included_level, sort_order, instruction, created_date, modified_date,
                                            created_by, modified_by)
            SELECT CAST(:targetFormulaId AS UUID), np.id, l.rawmaterial_id, l.premix_formula_id,
                   l.percentage, l.is_qsp, NULL, NULL, l.not_included,
                   NULL, l.sort_order, l.instruction, CAST(:auditDate AS TIMESTAMP WITH TIME ZONE),
                   CAST(:auditDate AS TIMESTAMP WITH TIME ZONE), CAST(:auditUser AS VARCHAR),
                   CAST(:auditUser AS VARCHAR)
            FROM formula_phase_line l
            JOIN formula_phase sp ON sp.id = l.formula_phase_id
            JOIN formula_phase np ON np.formula_id = CAST(:targetFormulaId AS UUID) AND np.label = sp.label
            WHERE l.formula_id = CAST(:sourceFormulaId AS UUID)
            """, nativeQuery = true)
    int copyLines(@Param("sourceFormulaId") UUID sourceFormulaId, @Param("targetFormulaId") UUID targetFormulaId,
            @Param("auditUser") String auditUser, @Param("auditDate") ZonedDateTime auditDate);
}
