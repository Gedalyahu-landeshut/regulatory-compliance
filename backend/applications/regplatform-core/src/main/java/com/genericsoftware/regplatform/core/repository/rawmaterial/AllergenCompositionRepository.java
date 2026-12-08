package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Repository for managing AllergenComposition entities.
 *
 * <p>
 * Provides CRUD operations and custom queries for allergen entries in compositions:
 * <ul>
 * <li>Finding all allergens in a composition</li>
 * <li>Checking for duplicate allergen substances in a composition</li>
 * <li>Deleting allergens by composition or by ID</li>
 * <li>Querying allergens with related substance and allergen group data</li>
 * </ul>
 *
 * @since 1.0
 */
@Repository
public interface AllergenCompositionRepository
        extends JpaRepository<AllergenComposition, UUID>, JpaSpecificationExecutor<AllergenComposition> {

    /**
     * Find all allergen entries in a composition.
     *
     * @param compositionId the composition ID
     * @return list of allergen compositions
     */
    List<AllergenComposition> findByCompositionId(UUID compositionId);

    /**
     * Find all allergen entries in a composition with eager loading of related substance and identifiers.
     *
     * <p>
     * Loads substance, identifiers, and CAS/EINECS numbers. Allergen groups are loaded separately via
     * SubstanceAllergenGroupAssignmentRepository if needed.
     *
     * @param compositionId the composition ID
     * @return list of allergen compositions with substance and identifier data loaded
     */
    @Query("""
            SELECT DISTINCT ac FROM AllergenComposition ac
            LEFT JOIN FETCH ac.substance s
            LEFT JOIN FETCH ac.selectedIdentifier
            LEFT JOIN FETCH s.identifiers si
            LEFT JOIN FETCH si.casNumbers sic
            LEFT JOIN FETCH sic.casNumber
            LEFT JOIN FETCH si.einecsNumbers sie
            LEFT JOIN FETCH sie.einecsNumber
            WHERE ac.composition.id = :compositionId
            """)
    List<AllergenComposition> findByCompositionIdWithSubstanceAndAllergens(@Param("compositionId") UUID compositionId);

    /**
     * Check if an allergen with the same substance already exists in a composition. This prevents duplicate allergen
     * substances in the same composition.
     *
     * @param compositionId the composition ID
     * @param substanceId the substance ID
     * @return true if the allergen already exists, false otherwise
     */
    boolean existsByCompositionIdAndSubstanceId(UUID compositionId, UUID substanceId);

    /**
     * Delete all allergens in a composition. Used when deleting an entire composition or resetting allergen entries.
     *
     * @param compositionId the composition ID
     */
    void deleteByCompositionId(UUID compositionId);

    /**
     * Returns every allergen of the ACTIVE composition of each given raw material, with its substance's EU and US INCI
     * names, as a flat projection - ONE query for the whole set of materials, nothing lazily loaded (MP-690 AC17).
     *
     * @param rawMaterialIds the raw materials; never empty - callers return early
     * @param status the composition status to read, {@code ACTIVE}
     * @return one row per allergen, in no particular order
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionInciRow(
                   c.rawMaterialId, s.id, eu.name, us.name, e.percentageUsed)
            FROM AllergenComposition e
            JOIN e.composition c
            JOIN e.substance s
            JOIN s.euName eu
            JOIN s.usName us
            WHERE c.rawMaterialId IN :rawMaterialIds AND c.status = :status
            """)
    List<CompositionInciRow> findInciRowsByRawMaterialIdIn(@Param("rawMaterialIds") Collection<UUID> rawMaterialIds,
            @Param("status") CompositionStatus status);

    /**
     * Returns every allergen entry of one composition reduced to {substance id, recorded percentage} — the identity
     * source of a Multisourcing group (MP-701 AC4).
     *
     * <p>
     * The allergen entries are read <strong>and merged with the ingredient entries</strong> by the caller: the rule is
     * "ingredients and allergens taken together", so a group whose identity drops one allergen is a different group.
     *
     * <p>
     * {@code percentageUsed} is projected including its nulls, for the reason the ingredient twin states.
     *
     * @param compositionId the composition ID
     * @return one row per allergen entry, in no particular order
     * @see IngredientCompositionRepository#findSubstancePercentagesByCompositionId(UUID)
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionSubstancePercentageRow(
                   s.id, e.percentageUsed)
            FROM AllergenComposition e
            JOIN e.substance s
            WHERE e.composition.id = :compositionId
            """)
    List<CompositionSubstancePercentageRow> findSubstancePercentagesByCompositionId(
            @Param("compositionId") UUID compositionId);
}
