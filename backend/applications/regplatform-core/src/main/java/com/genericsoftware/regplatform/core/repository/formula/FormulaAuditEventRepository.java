package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.domain.formula.FormulaAuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for FormulaAuditEvent entities (MP-612 §6).
 *
 * <p>
 * The trail is append-only: entries are written and read, never updated or deleted, so no mutation methods are exposed
 * beyond the inherited {@code save}.
 *
 * @since 1.0
 */
@Repository
public interface FormulaAuditEventRepository extends JpaRepository<FormulaAuditEvent, UUID> {

    /**
     * Reads one formula's history, paginated. The caller supplies the ordering; the controller defaults it to
     * {@code eventDate} descending per §6.3.
     *
     * @param formulaId the formula whose history is read
     * @param pageable pagination and sort
     * @return a page of audit entries
     */
    Page<FormulaAuditEvent> findByFormula_Id(UUID formulaId, Pageable pageable);

    /**
     * Counts the entries referencing a given event type, so a type still in use is not deleted.
     *
     * @param eventTypeId the event type id
     * @return the number of entries of that type
     */
    long countByEventType_Id(UUID eventTypeId);
}
