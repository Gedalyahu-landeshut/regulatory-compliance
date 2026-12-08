package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAllergenGroupAssignment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for SubstanceAllergenGroupAssignment entities.
 *
 * <p>
 * Provides database access for substance-allergen group assignments. Each substance can have at most one allergen group
 * assignment, enforcing a one-to-one relationship.
 *
 * @since 1.0
 */
public interface SubstanceAllergenGroupAssignmentRepository
        extends JpaRepository<SubstanceAllergenGroupAssignment, UUID>,
        JpaSpecificationExecutor<SubstanceAllergenGroupAssignment> {

    /**
     * Finds the allergen group assignment for a given substance.
     *
     * @param substanceId the substance ID
     * @return optional containing the assignment if it exists, empty otherwise
     */
    Optional<SubstanceAllergenGroupAssignment> findBySubstanceId(UUID substanceId);

    /**
     * Batch fetches allergen group assignments for multiple substances with eager loading of related entities.
     *
     * <p>
     * Uses LEFT JOIN FETCH to avoid N+1 query problems when loading allergen group assignments for multiple substances.
     * This method should be used when fetching paginated substance lists to optimize performance.
     *
     * @param substanceIds the list of substance IDs
     * @return list of allergen group assignments with substanceAllergenGroup eagerly loaded
     */
    @Query("SELECT saga FROM SubstanceAllergenGroupAssignment saga " + "LEFT JOIN FETCH saga.allergenGroup "
            + "WHERE saga.substance.id IN :substanceIds")
    List<SubstanceAllergenGroupAssignment> findBySubstanceIdInWithSubstanceAllergenGroup(
            @Param("substanceIds") List<UUID> substanceIds);
}
