package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RawmaterialManufacturer entities.
 *
 * <p>
 * Provides data access methods for raw material and manufacturer company associations.
 *
 * @since 3.1.1
 */
@Repository
public interface RawmaterialManufacturerRepository extends JpaRepository<RawmaterialManufacturer, UUID> {

    /**
     * Finds a raw material manufacturer by raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return optional containing the raw material manufacturer if found
     */
    Optional<RawmaterialManufacturer> findByRawmaterialId(UUID rawmaterialId);

    /**
     * Finds the manufacturer associations for a set of raw material IDs.
     *
     * @param rawmaterialIds the raw material IDs
     * @return the manufacturer associations for the given raw materials
     */
    List<RawmaterialManufacturer> findAllByRawmaterialIdIn(Collection<UUID> rawmaterialIds);

    /**
     * Checks if a raw material manufacturer exists for the given raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return true if a raw material manufacturer exists for the raw material
     */
    boolean existsByRawmaterialId(UUID rawmaterialId);

    /**
     * Deletes the raw material manufacturer association for the given raw material ID.
     *
     * @param rawmaterialId the raw material ID
     */
    void deleteByRawmaterialId(UUID rawmaterialId);
}
