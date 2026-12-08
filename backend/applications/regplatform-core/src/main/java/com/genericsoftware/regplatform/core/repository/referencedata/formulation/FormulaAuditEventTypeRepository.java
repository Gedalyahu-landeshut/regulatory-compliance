package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for FormulaAuditEventType reference data entities (MP-612 §6.2).
 *
 * @since 1.0
 */
@Repository
public interface FormulaAuditEventTypeRepository extends JpaRepository<FormulaAuditEventType, UUID> {

    /**
     * Finds an event type by its stable code. The audit writer resolves every type this way.
     *
     * @param code the event type code
     * @return the event type, if one exists with that code
     */
    Optional<FormulaAuditEventType> findByCode(String code);

    /**
     * Checks whether an event type with the given code exists.
     *
     * @param code the event type code
     * @return true if one exists
     */
    boolean existsByCode(String code);

    /**
     * Checks whether an event type with the given code exists, excluding one id.
     *
     * @param code the event type code
     * @param id the id to exclude
     * @return true if another event type already uses that code
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds all active event types.
     *
     * @return the active event types
     */
    List<FormulaAuditEventType> findAllByActiveTrue();

    /**
     * Searches event types by code or label, case-insensitively.
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of matching event types
     */
    @Query("SELECT t FROM FormulaAuditEventType t WHERE LOWER(t.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(t.label) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<FormulaAuditEventType> searchByCodeOrLabel(@Param("search") String search, Pageable pageable);
}
