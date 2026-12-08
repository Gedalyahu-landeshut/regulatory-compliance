package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionAssignment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for SubstanceFunctionAssignment one-to-one entities.
 *
 * <p>
 * Provides database access for substance-function (single-select) assignments including find, exists, and delete
 * operations.
 *
 * @since 1.0
 */
public interface SubstanceFunctionAssignmentRepository extends JpaRepository<SubstanceFunctionAssignment, UUID>,
        JpaSpecificationExecutor<SubstanceFunctionAssignment> {

    /**
     * Finds the function assignment for a given substance.
     *
     * @param substanceId the substance ID
     * @return the substance-function assignment if exists
     */
    Optional<SubstanceFunctionAssignment> findBySubstanceId(UUID substanceId);

    /**
     * Checks if a substance has a function assignment.
     *
     * @param substanceId the substance ID
     * @return true if assignment exists, false otherwise
     */
    boolean existsBySubstanceId(UUID substanceId);

    /**
     * Deletes the function assignment for a given substance.
     *
     * @param substanceId the substance ID
     */
    void deleteBySubstanceId(UUID substanceId);

    /**
     * Batch fetches function assignments for multiple substances with eager loading of related entities.
     *
     * <p>
     * Uses LEFT JOIN FETCH to avoid N+1 query problems when loading function assignments for multiple substances. This
     * method should be used when fetching paginated substance lists to optimize performance.
     *
     * @param substanceIds the list of substance IDs
     * @return list of function assignments with substanceFunction eagerly loaded
     */
    @Query("SELECT sfa FROM SubstanceFunctionAssignment sfa " + "LEFT JOIN FETCH sfa.substanceFunction "
            + "WHERE sfa.substance.id IN :substanceIds")
    List<SubstanceFunctionAssignment> findBySubstanceIdInWithSubstanceFunction(
            @Param("substanceIds") List<UUID> substanceIds);
}
