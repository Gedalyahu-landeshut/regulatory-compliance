package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionInventoryAssignment;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for SubstanceFunctionInventoryAssignment junction entities.
 *
 * <p>
 * Provides database access for substance-function inventory associations including find, exists, and delete operations.
 *
 * @since 1.0
 */
public interface SubstanceFunctionInventoryAssignmentRepository
        extends JpaRepository<SubstanceFunctionInventoryAssignment, UUID>,
        JpaSpecificationExecutor<SubstanceFunctionInventoryAssignment> {

    /**
     * Finds all function inventory assignments for a given substance.
     *
     * @param substanceId the substance ID
     * @return list of substance-function inventory associations
     */
    List<SubstanceFunctionInventoryAssignment> findBySubstanceId(UUID substanceId);

    /**
     * Checks if a substance-function inventory association exists.
     *
     * @param substanceId the substance ID
     * @param functionInventoryId the function inventory ID
     * @return true if association exists, false otherwise
     */
    boolean existsBySubstanceIdAndSubstanceFunctionInventoryId(UUID substanceId, UUID functionInventoryId);

    /**
     * Deletes a substance-function inventory association.
     *
     * @param substanceId the substance ID
     * @param functionInventoryId the function inventory ID
     */
    void deleteBySubstanceIdAndSubstanceFunctionInventoryId(UUID substanceId, UUID functionInventoryId);

    /**
     * Batch fetches function inventory assignments for multiple substances with eager loading of related entities.
     *
     * <p>
     * Uses LEFT JOIN FETCH to avoid N+1 query problems when loading function inventory assignments for multiple
     * substances. This method should be used when fetching paginated substance lists to optimize performance.
     *
     * @param substanceIds the list of substance IDs
     * @return list of function inventory assignments with substanceFunctionInventory eagerly loaded
     */
    @Query("SELECT sfia FROM SubstanceFunctionInventoryAssignment sfia "
            + "LEFT JOIN FETCH sfia.substanceFunctionInventory " + "WHERE sfia.substance.id IN :substanceIds")
    List<SubstanceFunctionInventoryAssignment> findBySubstanceIdInWithSubstanceFunctionInventory(
            @Param("substanceIds") List<UUID> substanceIds);

    /**
     * Returns the names of the Function Inventory entries assigned to each given substance, as a flat projection - ONE
     * query for the whole set of substances (MP-733).
     *
     * <p>
     * Entries without a name are skipped, so every returned name is non-null. Ordered by name within each substance.
     *
     * @param substanceIds the substances; never empty - callers return early
     * @return one row per (substance, function inventory entry) pair, ordered by name
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionName(
                   sfia.substance.id, sfi.name)
            FROM SubstanceFunctionInventoryAssignment sfia
            JOIN sfia.substanceFunctionInventory sfi
            WHERE sfia.substance.id IN :substanceIds AND sfi.name IS NOT NULL
            ORDER BY sfi.name
            """)
    List<SubstanceFunctionName> findFunctionNamesBySubstanceIdIn(@Param("substanceIds") Collection<UUID> substanceIds);
}
