package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPremixUse;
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
 * Repository for FormulaPremixUse entities (MP-612 §4.5, §5.1).
 *
 * @since 1.0
 */
@Repository
public interface FormulaPremixUseRepository extends JpaRepository<FormulaPremixUse, UUID> {

    /**
     * Finds the uses of a given pre-mix, i.e. the daughter formulas that consume it.
     *
     * <p>
     * Backs the §4.5 guard that refuses to turn the pre-mix flag off while daughters still reference the formula, which
     * needs each daughter's CODE and nothing else. The {@code /daughters} endpoint reads
     * {@link #findDaughterFormulasByPremixFormulaId(UUID)} instead, because its response renders four LAZY associations
     * per daughter that this shape would resolve one statement at a time.
     *
     * @param premixFormulaId the pre-mix formula
     * @return the uses, each pointing at a consuming daughter formula
     */
    List<FormulaPremixUse> findByPremixFormula_Id(UUID premixFormulaId);

    /**
     * The daughter formulas consuming a given pre-mix, each loaded with everything its response renders, in ONE
     * statement (MP-612 §4.5).
     *
     * <p>
     * This is what {@code GET /v1/formulas/{id}/daughters} reads, and it exists because
     * {@code FormulaMapper#toResponse} dereferences four associations that are all {@code FetchType.LAZY} on
     * {@link com.genericsoftware.regplatform.core.domain.formula.Formula} - variant, site, formulator and status. Reading
     * the usage rows and walking to {@code getFormula()} instead made the endpoint {@code 1 + 5N} statements, which
     * went from harmless to real the moment MP-691 started writing {@code formula_premix_use} rows: the formula
     * description page reads this section on every load, so a widely reused base pre-mix with 300 daughters cost
     * roughly 1,500 statements. The four fetch joins are INNER by design - all four columns are {@code NOT NULL}, so
     * none of them can drop a row.
     *
     * <p>
     * Ordered by code so the section is stable between loads; the previous shape returned whatever order the usage rows
     * came back in and promised nothing.
     *
     * @param premixFormulaId the pre-mix being consumed
     * @return the consuming formulas with their variant, site, formulator and status initialised, by code; empty when
     * nothing consumes it
     */
    @Query("""
            SELECT daughter
            FROM FormulaPremixUse u
            JOIN u.formula daughter
            JOIN FETCH daughter.variant
            JOIN FETCH daughter.site
            JOIN FETCH daughter.formulator
            JOIN FETCH daughter.status
            WHERE u.premixFormula.id = :premixFormulaId
            ORDER BY daughter.code
            """)
    List<Formula> findDaughterFormulasByPremixFormulaId(@Param("premixFormulaId") UUID premixFormulaId);

    /**
     * Counts the daughter formulas consuming a given pre-mix.
     *
     * @param premixFormulaId the pre-mix formula
     * @return the number of consuming formulas
     */
    long countByPremixFormula_Id(UUID premixFormulaId);

    /**
     * Finds the pre-mix uses declared by a given formula, i.e. what it consumes.
     *
     * @param formulaId the consuming formula
     * @return the uses, each pointing at a consumed pre-mix formula
     */
    List<FormulaPremixUse> findByFormula_Id(UUID formulaId);

    /**
     * The pre-mix formula ids this formula is currently RECORDED as consuming (MP-691, design section 7).
     *
     * <p>
     * Projected down to ids on purpose: the reconciliation that follows every composition write compares this record
     * with the authoritative references on the lines, and reading whole rows would initialise two lazy associations per
     * row to learn one id each.
     *
     * @param formulaId the consuming formula
     * @return the recorded pre-mix formula ids, empty when the formula consumes none
     */
    @Query("SELECT u.premixFormula.id FROM FormulaPremixUse u WHERE u.formula.id = :formulaId")
    List<UUID> findPremixFormulaIdsByFormulaId(@Param("formulaId") UUID formulaId);

    /**
     * The formulas RECORDED as consuming the given pre-mix, projected down to their ids (MP-691 AC6).
     *
     * <p>
     * This is the UPWARD direction of the nesting graph - the same edge {@link #findByPremixFormula_Id(UUID)} reads for
     * {@code /daughters}, read one step at a time by the walk that measures how deep the formula being edited already
     * sits inside OTHER compositions. Projected to ids on purpose: that walk needs one id per row and reading whole
     * rows would initialise two lazy associations per row to learn it.
     *
     * @param premixFormulaId the pre-mix being consumed
     * @return the ids of the formulas consuming it, empty when nothing does
     */
    @Query("SELECT u.formula.id FROM FormulaPremixUse u WHERE u.premixFormula.id = :premixFormulaId")
    List<UUID> findConsumingFormulaIdsByPremixFormulaId(@Param("premixFormulaId") UUID premixFormulaId);

    /**
     * Deletes the given formula's usage rows for the named pre-mixes - the rows whose last referencing line has just
     * gone (MP-691, design section 7).
     *
     * @param formulaId the consuming formula
     * @param premixFormulaIds the pre-mixes it no longer consumes; never empty - callers return early
     * @return the number of rows deleted
     */
    long deleteByFormula_IdAndPremixFormula_IdIn(UUID formulaId, Collection<UUID> premixFormulaIds);

    /**
     * Records that {@code formulaId} consumes {@code premixFormulaId}, doing NOTHING when the row already exists
     * (MP-691, design section 7).
     *
     * <p>
     * <strong>Why a native statement rather than {@code save}:</strong> the reconciliation that calls this is a
     * read-modify-write against a {@code UNIQUE}-constrained table - it reads what is recorded, subtracts it from what
     * the lines reference, and inserts the difference - and nothing serialises two concurrent line writes of the same
     * formula. Both read "not recorded yet" and both insert, and the loser's flush raises a raw integrity violation the
     * caller sees as a 500. The target state is idempotent BY DEFINITION (one row per {@code (formula, pre-mix)} pair),
     * so the insert is made idempotent instead. Catching the violation around {@code saveAll} would not do: a
     * constraint violation at flush poisons the transaction.
     *
     * <p>
     * <strong>{@code ON CONFLICT} carries no conflict target deliberately.</strong> H2 2.3.232 - the engine behind the
     * {@code h2} profile and behind {@code FormulaPremixUseIdempotentInsertH2IT} - parses the bare form and rejects
     * {@code ON CONFLICT (formula_id, premix_formula_id)} with a syntax error, so a targeted statement could not be
     * executed by any test harness here. The bare form is equivalent on this table: besides
     * {@code uq_formula_premix_use} the only other unique index is the primary key, and {@code id} is a freshly
     * generated UUID that cannot collide.
     *
     * <p>
     * The audit columns are passed in rather than left to {@link com.genericsoftware.regplatform.core.config
     * .SystemAwareAuditingEntityListener}, which a native statement bypasses - the same thing
     * {@link FormulaPhaseLineRepository#copyLines(UUID, UUID, String, ZonedDateTime)} does for the same reason.
     *
     * @param id the new row's primary key, generated by the caller because a native insert bypasses
     * {@code GenerationType.UUID}
     * @param formulaId the consuming daughter formula
     * @param premixFormulaId the pre-mix it consumes
     * @param auditUser the user recorded in {@code created_by} / {@code modified_by}
     * @param auditDate the instant recorded in {@code created_date} / {@code modified_date}
     * @return {@code 1} when the row was inserted, {@code 0} when it was already there
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
            INSERT INTO formula_premix_use (id, formula_id, premix_formula_id,
                                            created_date, modified_date, created_by, modified_by)
            VALUES (:id, :formulaId, :premixFormulaId, :auditDate, :auditDate, :auditUser, :auditUser)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertUseIfAbsent(@Param("id") UUID id, @Param("formulaId") UUID formulaId,
            @Param("premixFormulaId") UUID premixFormulaId, @Param("auditUser") String auditUser,
            @Param("auditDate") ZonedDateTime auditDate);
}
