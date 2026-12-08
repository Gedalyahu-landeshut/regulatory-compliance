package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing RawMaterialComposition entities with version control.
 *
 * <p>
 * Provides CRUD operations and custom queries for composition version management:
 * <ul>
 * <li>Finding specific composition versions by ID</li>
 * <li>Retrieving active compositions for a raw material</li>
 * <li>Listing version history (paginated and sorted)</li>
 * <li>Querying the latest version</li>
 * <li>Counting total versions for a raw material</li>
 * </ul>
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialCompositionRepository
        extends JpaRepository<RawMaterialComposition, UUID>, JpaSpecificationExecutor<RawMaterialComposition> {

    /**
     * Find all compositions for a raw material by status, ordered by version number descending.
     *
     * @param rawMaterialId the raw material ID
     * @param status the composition status (DRAFT, ACTIVE, or SUPERSEDED)
     * @return list of compositions matching the criteria
     */
    List<RawMaterialComposition> findByRawMaterialIdAndStatusOrderByVersionNumberDesc(UUID rawMaterialId,
            CompositionStatus status);

    /**
     * Find all compositions for a raw material, ordered by version number descending.
     *
     * @param rawMaterialId the raw material ID
     * @return list of all compositions for the raw material
     */
    List<RawMaterialComposition> findByRawMaterialIdOrderByVersionNumberDesc(UUID rawMaterialId);

    /**
     * Find all compositions for a raw material (paginated), ordered by version number descending.
     *
     * @param rawMaterialId the raw material ID
     * @param pageable pagination and sorting information
     * @return page of compositions
     */
    Page<RawMaterialComposition> findByRawMaterialIdOrderByVersionNumberDesc(UUID rawMaterialId, Pageable pageable);

    /**
     * Find the latest composition version for a raw material (highest version number).
     *
     * @param rawMaterialId the raw material ID
     * @return optional containing the latest composition, or empty if none exist
     */
    @Query("""
            SELECT c FROM RawMaterialComposition c
            WHERE c.rawMaterialId = :rawMaterialId
            ORDER BY c.versionNumber DESC
            LIMIT 1
            """)
    Optional<RawMaterialComposition> findLatestVersionByRawMaterialId(@Param("rawMaterialId") UUID rawMaterialId);

    /**
     * Find the active composition for a raw material. There should only be one active composition per raw material at
     * any given time.
     *
     * @param rawMaterialId the raw material ID
     * @return optional containing the active composition, or empty if none
     */
    Optional<RawMaterialComposition> findByRawMaterialIdAndStatus(UUID rawMaterialId, CompositionStatus status);

    /**
     * Count the total number of composition versions for a raw material. Useful for determining the next version
     * number.
     *
     * @param rawMaterialId the raw material ID
     * @return total count of composition versions
     */
    int countByRawMaterialId(UUID rawMaterialId);

    /**
     * Check if a composition with specific version number exists for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @param versionNumber the version number to check
     * @return true if the composition version exists, false otherwise
     */
    boolean existsByRawMaterialIdAndVersionNumber(UUID rawMaterialId, Integer versionNumber);
}
