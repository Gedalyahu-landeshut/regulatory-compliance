package com.genericsoftware.regplatform.core.repository.warning;

import com.genericsoftware.regplatform.core.domain.warning.RawMaterialFTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialFTO entities.
 *
 * <p>
 * Provides CRUD and query methods for managing Freedom to Operate (FTO) information associated with raw materials.
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialFTORepository extends JpaRepository<RawMaterialFTO, UUID> {

    /**
     * Finds FTO information by its associated raw material ID.
     *
     * @param rawMaterialId the raw material ID
     * @return the FTO information if found, empty otherwise
     */
    Optional<RawMaterialFTO> findByRawMaterialId(UUID rawMaterialId);

    /**
     * Checks if FTO information exists for the given raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return true if FTO information exists, false otherwise
     */
    boolean existsByRawMaterialId(UUID rawMaterialId);
}
