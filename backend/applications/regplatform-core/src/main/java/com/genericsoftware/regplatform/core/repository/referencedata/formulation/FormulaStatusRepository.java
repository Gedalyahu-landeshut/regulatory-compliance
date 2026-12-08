package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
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
 * Repository for FormulaStatus reference data entities (MP-612 §4.1).
 *
 * @since 1.0
 */
@Repository
public interface FormulaStatusRepository extends JpaRepository<FormulaStatus, UUID> {

    /**
     * Finds a status by its stable code. The service resolves every status this way rather than by id, so the workflow
     * rules can be written against the codes §4.2 names.
     *
     * @param code the status code
     * @return the status, if one exists with that code
     */
    Optional<FormulaStatus> findByCode(String code);

    /**
     * Checks whether a status with the given code exists.
     *
     * @param code the status code
     * @return true if one exists
     */
    boolean existsByCode(String code);

    /**
     * Checks whether a status with the given code exists, excluding one id.
     *
     * @param code the status code
     * @param id the id to exclude
     * @return true if another status already uses that code
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds all active statuses in workflow presentation order (§4.1).
     *
     * @return the active statuses, ordered by display order
     */
    List<FormulaStatus> findAllByActiveTrueOrderByDisplayOrderAsc();

    /**
     * Searches statuses by code or label, case-insensitively.
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of matching statuses
     */
    @Query("SELECT fs FROM FormulaStatus fs WHERE LOWER(fs.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(fs.label) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<FormulaStatus> searchByCodeOrLabel(@Param("search") String search, Pageable pageable);
}
