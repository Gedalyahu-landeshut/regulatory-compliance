package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialNaturalIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialNaturalIndex entities.
 *
 * <p>
 * Provides CRUD and query methods for managing raw material natural index scores based on ISO 16128 and COSMOS
 * standards.
 *
 * @since 4.1.1
 */
@Repository
public interface RawMaterialNaturalIndexRepository extends JpaRepository<RawMaterialNaturalIndex, UUID> {

    /**
     * Finds the natural index for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return the natural index, if found
     */
    Optional<RawMaterialNaturalIndex> findByRawMaterialId(UUID rawMaterialId);

    /**
     * Checks if a natural index exists for the given raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return true if exists, false otherwise
     */
    boolean existsByRawMaterialId(UUID rawMaterialId);

    /**
     * Deletes the natural index for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     */
    void deleteByRawMaterialId(UUID rawMaterialId);
}
