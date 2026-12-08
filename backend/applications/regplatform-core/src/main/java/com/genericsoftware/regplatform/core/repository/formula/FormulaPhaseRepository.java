package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link FormulaPhase} entities (MP-690).
 *
 * @since 1.0
 */
@Repository
public interface FormulaPhaseRepository extends JpaRepository<FormulaPhase, UUID> {

    /**
     * Returns every phase of a formula in display order. One query whatever the number of phases.
     *
     * @param formulaId the formula id
     * @return the phases ordered by {@code sortOrder}
     */
    List<FormulaPhase> findByFormulaIdOrderBySortOrderAsc(UUID formulaId);

    /**
     * Copies every phase of the source formula onto the target formula in ONE statement (AC10), with its operating
     * procedure (MP-723 AC12).
     *
     * <p>
     * Native because the copy must cost a constant number of statements however many phases the source has; the ids
     * come from the column default {@code gen_random_uuid()}. The audit columns are written explicitly because the
     * entity listener does not run for a native statement. {@code flushAutomatically} pushes the just-persisted target
     * formula to the database first, since the new rows reference it.
     *
     * <p>
     * <strong>The column lists are enumerated, so a new phase column is lost silently until it is added to BOTH the
     * {@code INSERT} list and the {@code SELECT} list</strong> - no error is raised, the duplicate simply comes out
     * missing the value. {@code operating_procedure} is in both, and
     * {@code FormulaCompositionCopyH2IT#copyPhases_copiesOperatingProcedure_when_duplicating} is what keeps it there.
     *
     * <p>
     * The timestamp cast is spelled {@code TIMESTAMP WITH TIME ZONE}, the standard name, rather than PostgreSQL's
     * {@code TIMESTAMPTZ} alias: both are the same type on the real database, and only the standard one is also
     * understood by the H2 test profile, which is what lets that guard run without Docker.
     *
     * @param sourceFormulaId the formula being duplicated
     * @param targetFormulaId the newly created formula
     * @param auditUser the user recorded in {@code created_by} / {@code modified_by}
     * @param auditDate the instant recorded in {@code created_date} / {@code modified_date}
     * @return the number of phases copied
     * @see FormulaPhaseLineRepository#copyLines(UUID, UUID, String, ZonedDateTime)
     */
    @Modifying(flushAutomatically = true)
    @Query(value = """
            INSERT INTO formula_phase (formula_id, label, sort_order, operating_procedure, created_date, modified_date,
                                       created_by, modified_by)
            SELECT CAST(:targetFormulaId AS UUID), p.label, p.sort_order, p.operating_procedure,
                   CAST(:auditDate AS TIMESTAMP WITH TIME ZONE), CAST(:auditDate AS TIMESTAMP WITH TIME ZONE),
                   CAST(:auditUser AS VARCHAR), CAST(:auditUser AS VARCHAR)
            FROM formula_phase p
            WHERE p.formula_id = CAST(:sourceFormulaId AS UUID)
            """, nativeQuery = true)
    int copyPhases(@Param("sourceFormulaId") UUID sourceFormulaId, @Param("targetFormulaId") UUID targetFormulaId,
            @Param("auditUser") String auditUser, @Param("auditDate") ZonedDateTime auditDate);
}
