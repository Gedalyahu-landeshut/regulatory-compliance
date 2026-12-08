package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for ImpurityRestriction entity.
 *
 * @since 1.0
 */
@Repository
public interface ImpurityRestrictionRepository
        extends JpaRepository<ImpurityRestriction, UUID>, JpaSpecificationExecutor<ImpurityRestriction> {

    List<ImpurityRestriction> findAllByImpurityId(UUID impurityId);

    /**
     * Delete all impurity restrictions associated with a specific impurity.
     *
     * <p>
     * This method is typically called before deleting an impurity to avoid foreign key constraint violations.
     *
     * @param impurityId the impurity ID
     * @since 1.7
     */
    void deleteAllByImpurityId(UUID impurityId);

    /**
     * Batch fetch impurity restrictions with their restriction lists using LEFT JOIN FETCH.
     *
     * <p>
     * This method optimizes data fetching by loading all restrictions and their associated restriction lists in a
     * single query, avoiding N+1 query problems.
     *
     * @param impurityIds list of impurity IDs to fetch restrictions for
     * @return list of impurity restrictions with eagerly loaded restriction lists
     * @since 1.7
     */
    @Query("SELECT ir FROM ImpurityRestriction ir " + "LEFT JOIN FETCH ir.restrictionList "
            + "WHERE ir.impurity.id IN :impurityIds")
    List<ImpurityRestriction> findByImpurityIdInWithRestrictionList(@Param("impurityIds") List<UUID> impurityIds);

    boolean existsByImpurityIdAndRestrictionListId(UUID impurityId, UUID restrictionListId);

    long countByRestrictionListId(UUID restrictionListId);
}
