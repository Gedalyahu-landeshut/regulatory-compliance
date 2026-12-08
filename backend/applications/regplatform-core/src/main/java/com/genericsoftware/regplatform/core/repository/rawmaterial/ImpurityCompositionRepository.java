package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.ImpurityComposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ImpurityComposition entities.
 *
 * <p>
 * Provides data access methods for managing impurity entries within raw material compositions. Supports querying by
 * composition ID, impurity ID, and their combination.
 *
 * @since 1.0
 */
public interface ImpurityCompositionRepository extends JpaRepository<ImpurityComposition, UUID> {

    /**
     * Find all impurity entries for a given composition version.
     *
     * @param compositionId the composition version ID
     * @return list of impurity compositions for the composition
     */
    @Query("SELECT ic FROM ImpurityComposition ic WHERE ic.composition.id = :compositionId ORDER BY ic.createdDate DESC")
    List<ImpurityComposition> findByCompositionId(@Param("compositionId") UUID compositionId);

    /**
     * Find a specific impurity entry in a composition.
     *
     * @param compositionId the composition version ID
     * @param impurityId the impurity ID
     * @return optional containing the impurity composition if found
     */
    @Query("SELECT ic FROM ImpurityComposition ic WHERE ic.composition.id = :compositionId AND ic.impurity.id = :impurityId")
    Optional<ImpurityComposition> findByCompositionIdAndImpurityId(@Param("compositionId") UUID compositionId,
            @Param("impurityId") UUID impurityId);

    /**
     * Check if an impurity is already added to a composition.
     *
     * @param compositionId the composition version ID
     * @param impurityId the impurity ID
     * @return true if the impurity is already in the composition, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(ic) > 0 THEN true ELSE false END FROM ImpurityComposition ic WHERE ic.composition.id = :compositionId AND ic.impurity.id = :impurityId")
    boolean existsByCompositionIdAndImpurityId(@Param("compositionId") UUID compositionId,
            @Param("impurityId") UUID impurityId);

    /**
     * Delete all impurity entries for a given composition. Used when composition is deleted.
     *
     * @param compositionId the composition version ID
     */
    void deleteByCompositionId(UUID compositionId);
}
