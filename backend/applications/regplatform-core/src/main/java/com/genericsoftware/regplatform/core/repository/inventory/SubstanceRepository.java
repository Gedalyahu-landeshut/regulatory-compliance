package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubstanceRepository extends JpaRepository<Substance, UUID>, JpaSpecificationExecutor<Substance> {

    /**
     * Checks if a substance with the given EU name and US name combination already exists.
     *
     * @param euNameId the ID of the EU INCI name
     * @param usNameId the ID of the US INCI name
     * @return true if a substance with this combination exists, false otherwise
     */
    boolean existsByEuNameIdAndUsNameId(UUID euNameId, UUID usNameId);

    /**
     * Checks if a substance with the given EU name and US name combination exists, excluding the specified substance ID
     * (useful for update operations).
     *
     * @param euNameId the ID of the EU INCI name
     * @param usNameId the ID of the US INCI name
     * @param substanceId the substance ID to exclude from the check
     * @return true if another substance with this combination exists, false otherwise
     */
    boolean existsByEuNameIdAndUsNameIdAndIdNot(UUID euNameId, UUID usNameId, UUID substanceId);

    /**
     * Search substances by INCI name or CAS number.
     *
     * @param query the search query (partial INCI name or CAS number)
     * @return list of matching substances with eagerly loaded identifiers
     */
    @Query("""
            SELECT DISTINCT s FROM Substance s
            LEFT JOIN FETCH s.identifiers id
            LEFT JOIN FETCH id.casNumbers cas
            LEFT JOIN FETCH cas.casNumber
            LEFT JOIN FETCH id.einecsNumbers einecs
            LEFT JOIN FETCH einecs.einecsNumber
            WHERE LOWER(s.euName.name) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(s.usName.name) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    List<Substance> searchByInciOrCas(@Param("query") String query);

    /**
     * Finds substances that have a class assignment matching the given class name.
     *
     * @param className the substance class name (e.g., "ALLERGEN")
     * @param pageable pagination parameters
     * @return page of substances with the specified class
     */
    @Query("""
            SELECT s FROM Substance s
            WHERE s.id IN (
                SELECT sca.substanceId FROM SubstanceClassAssignment sca
                WHERE sca.substanceClass.name = :className
            )
            """)
    Page<Substance> findByClassName(@Param("className") String className, Pageable pageable);
}
