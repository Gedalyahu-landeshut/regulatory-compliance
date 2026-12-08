package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for SubstanceClassAssignment entities.
 *
 * <p>
 * Provides database access for substance-class assignments. Each substance can have at most one class assignment,
 * enforcing a one-to-one relationship.
 *
 * @since 1.0
 */
public interface SubstanceClassAssignmentRepository
        extends JpaRepository<SubstanceClassAssignment, UUID>, JpaSpecificationExecutor<SubstanceClassAssignment> {

    /**
     * Finds the class assignment for a given substance.
     *
     * @param substanceId the substance ID
     * @return optional containing the assignment if it exists, empty otherwise
     */
    Optional<SubstanceClassAssignment> findBySubstanceId(UUID substanceId);

    /**
     * Batch fetches class assignments for multiple substances with eager loading of related entities.
     *
     * <p>
     * Uses LEFT JOIN FETCH to avoid N+1 query problems when loading class assignments for multiple substances. This
     * method should be used when fetching paginated substance lists to optimize performance.
     *
     * @param substanceIds the list of substance IDs
     * @return list of class assignments with substanceClass eagerly loaded
     */
    @Query("SELECT sca FROM SubstanceClassAssignment sca " + "LEFT JOIN FETCH sca.substanceClass "
            + "WHERE sca.substance.id IN :substanceIds")
    List<SubstanceClassAssignment> findBySubstanceIdInWithSubstanceClass(
            @Param("substanceIds") List<UUID> substanceIds);
}
