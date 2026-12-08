package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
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
 * Repository for BatchAuditEventType reference data entities.
 *
 * <p>
 * Provides data access methods for the batch audit trail's event type reference data. The service layer resolves an
 * event type by code when appending an audit entry.
 *
 * @since 1.0
 */
@Repository
public interface BatchAuditEventTypeRepository extends JpaRepository<BatchAuditEventType, UUID> {

    /**
     * Finds a batch audit event type by its code.
     *
     * @param code the event type code
     * @return optional containing the event type if found
     */
    Optional<BatchAuditEventType> findByCode(String code);

    /**
     * Checks if a batch audit event type with the given code exists.
     *
     * @param code the event type code
     * @return true if an event type with the code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if a batch audit event type with the given code exists, excluding a specific ID.
     *
     * <p>
     * Used for duplicate code validation during updates.
     *
     * @param code the event type code
     * @param id the ID to exclude from the search
     * @return true if an event type with the code exists (excluding the given ID)
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds all active batch audit event types.
     *
     * @return list of active event types
     */
    List<BatchAuditEventType> findAllByActiveTrue();

    /**
     * Finds batch audit event types by code or label containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of event types matching the search term in code or label
     */
    @Query("SELECT t FROM BatchAuditEventType t WHERE LOWER(t.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(t.label) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<BatchAuditEventType> searchByCodeOrLabel(@Param("search") String search, Pageable pageable);
}
