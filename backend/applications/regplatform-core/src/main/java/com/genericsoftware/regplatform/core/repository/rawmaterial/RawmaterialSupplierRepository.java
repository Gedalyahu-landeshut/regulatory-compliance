package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSupplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RawmaterialSupplier junction entity.
 *
 * <p>
 * Manages the one-to-one relationship between raw materials and suppliers.
 * </p>
 *
 * @since 3.1.1
 */
@Repository
public interface RawmaterialSupplierRepository extends JpaRepository<RawmaterialSupplier, UUID> {

    /**
     * Finds a raw material supplier by raw material ID.
     *
     * <p>
     * Returns an Optional since the relationship is one-to-one.
     * </p>
     *
     * @param rawmaterialId the raw material ID
     * @return the raw material supplier if found
     */
    Optional<RawmaterialSupplier> findByRawmaterialId(UUID rawmaterialId);

    /**
     * Checks if a raw material has a supplier association.
     *
     * @param rawmaterialId the raw material ID
     * @return true if the raw material has a supplier
     */
    boolean existsByRawmaterialId(UUID rawmaterialId);
}
