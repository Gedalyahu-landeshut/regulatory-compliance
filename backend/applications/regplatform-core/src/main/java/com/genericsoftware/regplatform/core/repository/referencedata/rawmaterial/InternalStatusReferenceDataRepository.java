package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for InternalStatus reference data entities.
 *
 * <p>
 * Provides data access methods for internal status reference data.
 *
 * @since 1.0
 */
@Repository
public interface InternalStatusReferenceDataRepository extends JpaRepository<InternalStatus, UUID> {

    /**
     * Finds the status a new raw material receives on creation (MP-706).
     *
     * <p>
     * At most one row is flagged - the partial unique index {@code uq_internal_status_single_default} (V034) guarantees
     * it - so this is an exact single-row lookup.
     *
     * @return optional containing the default internal status, empty when an administrator has not chosen one
     */
    Optional<InternalStatus> findByDefaultForNewRawMaterialTrue();

    /**
     * Checks if an internal status with the given code exists.
     *
     * @param code the internal status code
     * @return true if an internal status with the code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if an internal status with the given code exists, excluding a specific ID.
     *
     * <p>
     * Used for duplicate code validation during updates.
     *
     * @param code the internal status code
     * @param id the ID to exclude from the search
     * @return true if an internal status with the code exists (excluding the given ID)
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds internal statuses by code containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of internal statuses matching the search term in code
     */
    Page<InternalStatus> findByCodeIgnoreCaseContaining(String search, Pageable pageable);
}
