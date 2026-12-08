package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Repository for SubstanceAlias entities.
 *
 * <p>
 * Provides database access for substance aliases including find, exists, and delete operations.
 *
 * @since 1.0
 */
public interface SubstanceAliasRepository
        extends JpaRepository<SubstanceAlias, UUID>, JpaSpecificationExecutor<SubstanceAlias> {

    /**
     * Finds all aliases for a given substance.
     *
     * @param substanceId the substance ID
     * @return list of substance aliases
     */
    List<SubstanceAlias> findBySubstanceId(UUID substanceId);

    /**
     * Checks if a substance alias exists with the given combination.
     *
     * @param substanceId the substance ID
     * @param aliasTypeId the alias type ID
     * @param inciId the INCI ID
     * @return true if alias exists, false otherwise
     */
    boolean existsBySubstanceIdAndAliasTypeIdAndInciId(UUID substanceId, UUID aliasTypeId, UUID inciId);

    /**
     * Finds a specific alias by substance and alias ID.
     *
     * @param substanceId the substance ID
     * @param aliasId the alias ID
     * @return the substance alias if found
     */
    java.util.Optional<SubstanceAlias> findBySubstanceIdAndId(UUID substanceId, UUID aliasId);

    /**
     * Finds the alias assignment for a substance and alias type.
     *
     * <p>
     * Each substance can have at most one INCI per alias type, so this method returns at most one result. Returns empty
     * if no assignment exists for this type.
     *
     * @param substanceId the substance ID
     * @param aliasTypeId the alias type ID
     * @return the substance alias if found, or empty if not assigned
     */
    java.util.Optional<SubstanceAlias> findBySubstanceIdAndAliasTypeId(UUID substanceId, UUID aliasTypeId);

    /**
     * Returns the alias values of every given substance as a flat projection - ONE query for a whole composition, or
     * for the compositions of a whole set of raw materials (MP-690 Delta 1 item 4a). Replaces a per-substance
     * {@link #findBySubstanceId(UUID)} loop, which is an N+1.
     *
     * @param substanceIds the substances; never empty - callers return early
     * @return one row per alias, in no particular order
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasValue(
                   sa.substance.id, sa.aliasType.id, i.name)
            FROM SubstanceAlias sa
            JOIN sa.inci i
            WHERE sa.substance.id IN :substanceIds
            """)
    List<SubstanceAliasValue> findBySubstanceIdIn(@Param("substanceIds") Collection<UUID> substanceIds);
}
