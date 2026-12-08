package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSustainabilityComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialSustainabilityComponent entities.
 *
 * <p>
 * Provides CRUD and query methods for managing raw material sustainability components with certification and geographic
 * origin information.
 *
 * @since 4.1.1
 */
@Repository
public interface RawMaterialSustainabilityComponentRepository
        extends JpaRepository<RawMaterialSustainabilityComponent, UUID> {

    /**
     * Finds all sustainability components for a given raw material, ordered by display order.
     *
     * @param rawMaterialId the raw material ID
     * @return list of sustainability components
     */
    List<RawMaterialSustainabilityComponent> findByRawMaterialIdOrderByDisplayOrder(UUID rawMaterialId);

    /**
     * Deletes all sustainability components for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     */
    void deleteByRawMaterialId(UUID rawMaterialId);
}
