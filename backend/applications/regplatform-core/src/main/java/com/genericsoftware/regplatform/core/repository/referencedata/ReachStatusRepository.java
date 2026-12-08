package com.genericsoftware.regplatform.core.repository.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ReachStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ReachStatus reference data entities.
 *
 * @since 5.1
 */
@Repository
public interface ReachStatusRepository extends JpaRepository<ReachStatus, UUID>, JpaSpecificationExecutor<ReachStatus> {

    /**
     * Finds a ReachStatus by its code.
     *
     * @param code the REACH status code
     * @return the ReachStatus if found
     */
    Optional<ReachStatus> findByCode(String code);

    /**
     * Checks if a ReachStatus exists with the given code.
     *
     * @param code the REACH status code
     * @return true if exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if a ReachStatus exists with the given code, excluding a specific ID.
     *
     * @param code the REACH status code
     * @param id the ID to exclude
     * @return true if another ReachStatus with this code exists
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Gets all ReachStatuses ordered by displayOrder.
     *
     * @return list of ReachStatuses
     */
    List<ReachStatus> findAllByOrderByDisplayOrder();

    /**
     * Gets all ReachStatuses paginated, ordered by displayOrder.
     *
     * @param pageable pagination parameters
     * @return paginated ReachStatuses
     */
    Page<ReachStatus> findAllByOrderByDisplayOrder(Pageable pageable);

    /**
     * Finds reach statuses by description or code containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of reach statuses matching the search term
     */
    @Query("SELECT r FROM ReachStatus r WHERE LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(r.code) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<ReachStatus> searchByDescriptionOrCode(@Param("search") String search, Pageable pageable);
}
