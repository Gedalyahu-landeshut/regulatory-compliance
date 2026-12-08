package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialOriginType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialOriginType entities.
 *
 * <p>
 * Provides CRUD and query methods for managing raw material origin type breakdowns with origin type and percentage
 * information.
 *
 * @since 4.2.0
 */
@Repository
public interface RawMaterialOriginTypeRepository extends JpaRepository<RawMaterialOriginType, UUID> {

    /**
     * Finds all origin types for a given raw material, ordered by display order.
     *
     * @param rawMaterialId the raw material ID
     * @return list of origin types
     */
    List<RawMaterialOriginType> findByRawMaterialIdOrderByDisplayOrder(UUID rawMaterialId);

    /**
     * Finds an origin type by its raw material ID and origin type ID.
     *
     * @param rawMaterialId the raw material ID
     * @param originTypeId the origin type ID
     * @return the matching origin type, if found
     */
    Optional<RawMaterialOriginType> findByRawMaterialIdAndOriginTypeId(UUID rawMaterialId, UUID originTypeId);

    /**
     * Checks if an origin type exists for the given raw material and origin type.
     *
     * @param rawMaterialId the raw material ID
     * @param originTypeId the origin type ID
     * @return true if exists, false otherwise
     */
    boolean existsByRawMaterialIdAndOriginTypeId(UUID rawMaterialId, UUID originTypeId);

    /**
     * Deletes all origin types for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     */
    void deleteByRawMaterialId(UUID rawMaterialId);
}
