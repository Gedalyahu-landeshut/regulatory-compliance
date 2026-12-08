package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Repository for SubstanceIdentifier entities. Manages persistence of substance chemical identifiers (CAS/EINECS).
 */
@Repository
public interface SubstanceIdentifierRepository extends JpaRepository<SubstanceIdentifier, UUID> {

    /**
     * Find all identifiers for a specific substance.
     *
     * @param substanceId the substance ID
     * @return list of identifiers
     */
    List<SubstanceIdentifier> findBySubstanceId(UUID substanceId);

    /**
     * Delete all identifiers for a specific substance.
     *
     * @param substanceId the substance ID
     */
    @Modifying
    @Query("DELETE FROM SubstanceIdentifier si WHERE si.substance.id = :substanceId")
    void deleteBySubstanceId(@Param("substanceId") UUID substanceId);

    /**
     * Check if an identifier exists for a specific substance.
     *
     * @param substanceId the substance ID
     * @param identifierId the identifier ID
     * @return true if exists
     */
    boolean existsByIdAndSubstanceId(UUID identifierId, UUID substanceId);

    /**
     * Count identifiers for a specific substance.
     *
     * @param substanceId the substance ID
     * @return count of identifiers
     */
    long countBySubstanceId(UUID substanceId);

    /**
     * Returns every CAS number carried by the identifiers of the given substances, as a flat projection - ONE query for
     * the whole set (MP-690).
     *
     * @param substanceIds the substances; never empty - callers return early
     * @return one row per (substance, CAS number) pair, ordered by CAS number
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.inventory.SubstanceCasValue(
                   si.substance.id, sic.casNumber.value)
            FROM SubstanceIdentifierCas sic
            JOIN sic.substanceIdentifier si
            WHERE si.substance.id IN :substanceIds
            ORDER BY sic.casNumber.value
            """)
    List<SubstanceCasValue> findCasValuesBySubstanceIdIn(@Param("substanceIds") Collection<UUID> substanceIds);
}
