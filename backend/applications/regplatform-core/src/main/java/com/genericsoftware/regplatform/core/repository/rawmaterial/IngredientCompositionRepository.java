package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Repository for managing IngredientComposition entities.
 *
 * <p>
 * Provides CRUD operations and custom queries for ingredient entries in compositions:
 * <ul>
 * <li>Finding all ingredients in a composition</li>
 * <li>Checking for duplicate substances in a composition</li>
 * <li>Deleting ingredients by composition or by ID</li>
 * <li>Querying ingredients with related substance data</li>
 * </ul>
 *
 * @since 1.0
 */
@Repository
public interface IngredientCompositionRepository
        extends JpaRepository<IngredientComposition, UUID>, JpaSpecificationExecutor<IngredientComposition> {

    /**
     * Find all ingredient entries in a composition.
     *
     * @param compositionId the composition ID
     * @return list of ingredient compositions
     */
    List<IngredientComposition> findByCompositionId(UUID compositionId);

    /**
     * Find all ingredient entries in a composition with eager loading of related substance.
     *
     * @param compositionId the composition ID
     * @return list of ingredient compositions with substance data loaded
     */
    @Query("""
            SELECT DISTINCT ic FROM IngredientComposition ic
            LEFT JOIN FETCH ic.substance s
            LEFT JOIN FETCH ic.selectedIdentifier
            LEFT JOIN FETCH s.identifiers si
            LEFT JOIN FETCH si.casNumbers sic
            LEFT JOIN FETCH sic.casNumber
            LEFT JOIN FETCH si.einecsNumbers sie
            LEFT JOIN FETCH sie.einecsNumber
            WHERE ic.composition.id = :compositionId
            """)
    List<IngredientComposition> findByCompositionIdWithSubstance(@Param("compositionId") UUID compositionId);

    /**
     * Check if an ingredient with the same substance already exists in a composition. This prevents duplicate
     * substances in the same composition.
     *
     * @param compositionId the composition ID
     * @param substanceId the substance ID
     * @return true if the ingredient already exists, false otherwise
     */
    boolean existsByCompositionIdAndSubstanceId(UUID compositionId, UUID substanceId);

    /**
     * Delete all ingredients in a composition. Used when deleting an entire composition or resetting composition
     * entries.
     *
     * @param compositionId the composition ID
     */
    void deleteByCompositionId(UUID compositionId);

    /**
     * Returns every ingredient of the ACTIVE composition of each given raw material, with its substance's EU and US
     * INCI names, as a flat projection - ONE query for the whole set of materials, nothing lazily loaded (MP-690 AC17).
     *
     * @param rawMaterialIds the raw materials; never empty - callers return early
     * @param status the composition status to read, {@code ACTIVE}
     * @return one row per ingredient, in no particular order
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionInciRow(
                   c.rawMaterialId, s.id, eu.name, us.name, e.percentageUsed)
            FROM IngredientComposition e
            JOIN e.composition c
            JOIN e.substance s
            JOIN s.euName eu
            JOIN s.usName us
            WHERE c.rawMaterialId IN :rawMaterialIds AND c.status = :status
            """)
    List<CompositionInciRow> findInciRowsByRawMaterialIdIn(@Param("rawMaterialIds") Collection<UUID> rawMaterialIds,
            @Param("status") CompositionStatus status);

    /**
     * Returns every ingredient entry of one composition reduced to {substance id, recorded percentage} — the identity
     * source of a Multisourcing group (MP-701 AC4).
     *
     * <p>
     * Nothing is lazily loaded and no substance name is read: the compatibility rule is decided on the substance
     * <strong>id</strong>, because a substance carries several editable names and comparing them would change who is
     * interchangeable with whom whenever one is renamed.
     *
     * <p>
     * {@code percentageUsed} is projected <strong>including its nulls</strong>. It has been optional since
     * {@code V004__Make_Percentage_Used_Optional.sql}, and a blank percentage is not 0%, so the caller has to be able
     * to refuse such a composition — a SQL {@code SUM} would ignore the null and hide it.
     *
     * @param compositionId the composition ID
     * @return one row per ingredient entry, in no particular order
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionSubstancePercentageRow(
                   s.id, e.percentageUsed)
            FROM IngredientComposition e
            JOIN e.substance s
            WHERE e.composition.id = :compositionId
            """)
    List<CompositionSubstancePercentageRow> findSubstancePercentagesByCompositionId(
            @Param("compositionId") UUID compositionId);
}
