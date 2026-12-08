package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialTestingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for accessing RawMaterialTestingStatus entities.
 *
 * <p>
 * Provides CRUD operations and custom query methods for testing status records.
 *
 * <p>
 * Usage:
 * 
 * <pre>
 * // Find by ID
 * Optional&lt;RawMaterialTestingStatus&gt; status = repository.findById(id);
 *
 * // Find by raw material
 * Optional&lt;RawMaterialTestingStatus&gt; status = repository.findByRawMaterial(rawMaterial);
 *
 * // Check existence
 * boolean exists = repository.existsByRawMaterial(rawMaterial);
 * </pre>
 *
 * @since 1.1
 */
@Repository
public interface RawMaterialTestingStatusRepository extends JpaRepository<RawMaterialTestingStatus, UUID> {

    /**
     * Finds a testing status record by its associated raw material.
     *
     * <p>
     * Since each raw material can have at most one testing status record, this query returns at most one result.
     *
     * @param rawMaterial the raw material entity
     * @return an Optional containing the testing status if found
     */
    Optional<RawMaterialTestingStatus> findByRawMaterial(RawMaterial rawMaterial);

    /**
     * Checks whether a testing status record exists for a given raw material.
     *
     * <p>
     * More efficient than findByRawMaterial() when only existence needs to be checked.
     *
     * @param rawMaterial the raw material entity
     * @return true if a testing status record exists for this raw material, false otherwise
     */
    boolean existsByRawMaterial(RawMaterial rawMaterial);

    /**
     * Finds a testing status record by raw material ID.
     *
     * <p>
     * Convenient method to look up by ID without needing to fetch the raw material entity first.
     *
     * @param rawMaterialId the ID of the raw material
     * @return an Optional containing the testing status if found
     */
    Optional<RawMaterialTestingStatus> findByRawMaterialId(UUID rawMaterialId);

    /**
     * Checks whether a testing status record exists for a given raw material ID.
     *
     * @param rawMaterialId the ID of the raw material
     * @return true if a testing status record exists for this raw material, false otherwise
     */
    boolean existsByRawMaterialId(UUID rawMaterialId);
}
