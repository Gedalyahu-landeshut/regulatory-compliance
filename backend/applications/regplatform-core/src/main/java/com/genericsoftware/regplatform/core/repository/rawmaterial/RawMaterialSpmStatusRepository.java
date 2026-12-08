package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpmStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing RawMaterialSpmStatus linking entities.
 *
 * <p>
 * Provides CRUD operations and custom queries for SPM status assessments linked to raw materials. Each raw material can
 * have at most one SPM status assessment.
 * </p>
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialSpmStatusRepository
        extends JpaRepository<RawMaterialSpmStatus, UUID>, JpaSpecificationExecutor<RawMaterialSpmStatus> {

    /**
     * Finds the SPM status assessment for a specific raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return Optional containing the RawMaterialSpmStatus if found
     */
    Optional<RawMaterialSpmStatus> findByRawMaterialId(UUID rawMaterialId);

    /**
     * Checks if an SPM status assessment exists for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return true if an SPM status assessment exists for this raw material, false otherwise
     */
    boolean existsByRawMaterialId(UUID rawMaterialId);

    /**
     * Deletes the SPM status assessment for a raw material.
     *
     * @param rawMaterialId the raw material ID
     */
    void deleteByRawMaterialId(UUID rawMaterialId);
}
