package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.SpmStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing SpmStatus (Synthetic Polymer Microparticles) entities.
 *
 * <p>
 * Provides standard CRUD operations and custom querying capabilities for SPM status records used in raw material
 * microplastic assessment and regulatory class.
 * </p>
 *
 * @since 1.0
 */
@Repository
public interface SpmStatusRepository extends JpaRepository<SpmStatus, UUID>, JpaSpecificationExecutor<SpmStatus> {

    /**
     * Finds an SPM status record by its status value.
     *
     * @param statusValue the SPM status value (e.g., "Banned", "Derogation 4A")
     * @return Optional containing the SpmStatus if found
     */
    Optional<SpmStatus> findByStatusValue(String statusValue);

    /**
     * Checks if an SPM status with the given value exists.
     *
     * @param statusValue the SPM status value
     * @return true if an SPM status with this value exists, false otherwise
     */
    boolean existsByStatusValue(String statusValue);

    /**
     * Checks if an SPM status with the given value exists, excluding a specific ID. Used for validating unique values
     * during updates.
     *
     * @param statusValue the SPM status value
     * @param id the ID to exclude from the search
     * @return true if an SPM status with this value exists (excluding the given ID), false otherwise
     */
    boolean existsByStatusValueAndIdNot(String statusValue, UUID id);

    /**
     * Finds SPM statuses by status value containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of SPM statuses matching the search term
     */
    Page<SpmStatus> findByStatusValueIgnoreCaseContaining(String search, Pageable pageable);
}
