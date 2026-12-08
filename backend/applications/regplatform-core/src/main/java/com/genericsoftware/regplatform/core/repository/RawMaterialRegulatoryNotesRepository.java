package com.genericsoftware.regplatform.core.repository;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialRegulatoryNotes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Raw Material Regulatory Notes entities.
 *
 * <p>
 * Provides database operations for managing regulatory notes associated with raw materials.
 *
 * @since 5.1
 */
@Repository
public interface RawMaterialRegulatoryNotesRepository extends JpaRepository<RawMaterialRegulatoryNotes, UUID> {

    /**
     * Find regulatory notes by raw material.
     *
     * @param rawmaterial the raw material entity
     * @return optional containing the notes if found
     */
    Optional<RawMaterialRegulatoryNotes> findByRawmaterial(RawMaterial rawmaterial);

    /**
     * Check if regulatory notes exist for the given raw material.
     *
     * @param rawmaterial the raw material entity
     * @return true if notes exist
     */
    boolean existsByRawmaterial(RawMaterial rawmaterial);

    /**
     * Delete regulatory notes by raw material.
     *
     * @param rawmaterial the raw material entity
     */
    void deleteByRawmaterial(RawMaterial rawmaterial);
}
