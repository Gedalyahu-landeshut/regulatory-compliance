package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialOrigin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialOrigin entities.
 *
 * <p>
 * Provides CRUD and query methods for managing raw material main origin breakdowns with percentage information.
 *
 * @since 4.1.1
 */
@Repository
public interface RawMaterialOriginRepository extends JpaRepository<RawMaterialOrigin, UUID> {

    /**
     * Finds all origins for a given raw material, ordered by display order.
     *
     * @param rawMaterialId the raw material ID
     * @return list of origins
     */
    List<RawMaterialOrigin> findByRawMaterialIdOrderByDisplayOrder(UUID rawMaterialId);

    /**
     * Finds an origin by its raw material ID and main origin ID.
     *
     * @param rawMaterialId the raw material ID
     * @param mainOriginId the main origin ID
     * @return the matching origin, if found
     */
    Optional<RawMaterialOrigin> findByRawMaterialIdAndMainOriginId(UUID rawMaterialId, UUID mainOriginId);

    /**
     * Checks if an origin exists for the given raw material and main origin.
     *
     * @param rawMaterialId the raw material ID
     * @param mainOriginId the main origin ID
     * @return true if exists, false otherwise
     */
    boolean existsByRawMaterialIdAndMainOriginId(UUID rawMaterialId, UUID mainOriginId);

    /**
     * Deletes all origins for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     */
    void deleteByRawMaterialId(UUID rawMaterialId);

    /**
     * Returns the main origins of each given raw material with their share, as a flat projection - ONE query for the
     * whole set of materials, nothing lazily loaded (MP-733).
     *
     * <p>
     * Ordered by material, then {@code displayOrder}, then main origin name so that equal display orders still come
     * back in a stable order.
     *
     * @param rawMaterialIds the raw materials; never empty - callers return early
     * @return one row per (material, main origin), in display order within each material
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginShareRow(
                   o.rawMaterial.id, mo.name, o.percentage)
            FROM RawMaterialOrigin o
            JOIN o.mainOrigin mo
            WHERE o.rawMaterial.id IN :rawMaterialIds
            ORDER BY o.rawMaterial.id, o.displayOrder, mo.name
            """)
    List<RawMaterialOriginShareRow> findOriginSharesByRawMaterialIdIn(
            @Param("rawMaterialIds") Collection<UUID> rawMaterialIds);
}
