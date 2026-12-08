package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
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
 * Repository for BatchStatus reference data entities.
 *
 * <p>
 * Provides data access methods for the admin-managed batch status reference data (MP-647).
 *
 * @since 1.0
 */
@Repository
public interface BatchStatusRepository extends JpaRepository<BatchStatus, UUID> {

    /**
     * Finds a batch status by its code.
     *
     * @param code the batch status code
     * @return optional containing the batch status if found
     */
    Optional<BatchStatus> findByCode(String code);

    /**
     * Checks if a batch status with the given code exists.
     *
     * @param code the batch status code
     * @return true if a batch status with the code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if a batch status with the given code exists, excluding a specific ID.
     *
     * <p>
     * Used for duplicate code validation during updates.
     *
     * @param code the batch status code
     * @param id the ID to exclude from the search
     * @return true if a batch status with the code exists (excluding the given ID)
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds all active batch statuses.
     *
     * @return list of active batch statuses
     */
    List<BatchStatus> findAllByActiveTrue();

    /**
     * Finds batch statuses by code or label containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of batch statuses matching the search term in code or label
     */
    @Query("SELECT bs FROM BatchStatus bs WHERE LOWER(bs.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(bs.label) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<BatchStatus> searchByCodeOrLabel(@Param("search") String search, Pageable pageable);
}
