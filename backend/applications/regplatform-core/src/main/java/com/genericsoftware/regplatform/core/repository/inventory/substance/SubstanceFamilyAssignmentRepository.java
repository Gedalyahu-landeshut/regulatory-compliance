package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFamilyAssignment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for SubstanceFamilyAssignment junction entities.
 *
 * <p>
 * Provides database access for substance-family associations including find, exists, and delete operations.
 *
 * @since 1.0
 */
public interface SubstanceFamilyAssignmentRepository
        extends JpaRepository<SubstanceFamilyAssignment, UUID>, JpaSpecificationExecutor<SubstanceFamilyAssignment> {

    /**
     * Finds all family assignments for a given substance.
     *
     * @param substanceId the substance ID
     * @return list of substance-family associations
     */
    List<SubstanceFamilyAssignment> findBySubstanceId(UUID substanceId);

    /**
     * Checks if a substance-family association exists.
     *
     * @param substanceId the substance ID
     * @param familyId the family ID
     * @return true if association exists, false otherwise
     */
    boolean existsBySubstanceIdAndSubstanceFamilyId(UUID substanceId, UUID familyId);

    /**
     * Deletes a substance-family association.
     *
     * @param substanceId the substance ID
     * @param familyId the family ID
     */
    void deleteBySubstanceIdAndSubstanceFamilyId(UUID substanceId, UUID familyId);

    /**
     * Deletes all family assignments for a given substance.
     *
     * @param substanceId the substance ID
     */
    void deleteBySubstanceId(UUID substanceId);

    /**
     * Batch fetches family assignments for multiple substances with eager loading of related entities.
     *
     * <p>
     * Uses LEFT JOIN FETCH to avoid N+1 query problems when loading family assignments for multiple substances. This
     * method should be used when fetching paginated substance lists to optimize performance.
     *
     * @param substanceIds the list of substance IDs
     * @return list of family assignments with substanceFamily eagerly loaded
     */
    @Query("SELECT sfa FROM SubstanceFamilyAssignment sfa " + "LEFT JOIN FETCH sfa.substanceFamily "
            + "WHERE sfa.substance.id IN :substanceIds")
    List<SubstanceFamilyAssignment> findBySubstanceIdInWithSubstanceFamily(
            @Param("substanceIds") List<UUID> substanceIds);
}
