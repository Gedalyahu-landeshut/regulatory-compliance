package com.genericsoftware.regplatform.core.repository.warning;

import com.genericsoftware.regplatform.core.domain.warning.RawMaterialNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialNote entities.
 *
 * <p>
 * Provides CRUD and query methods for managing notes associated with raw materials.
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialNoteRepository extends JpaRepository<RawMaterialNote, UUID> {

    /**
     * Finds a note by its associated raw material ID.
     *
     * @param rawMaterialId the raw material ID
     * @return the note if found, empty otherwise
     */
    Optional<RawMaterialNote> findByRawMaterialId(UUID rawMaterialId);

    /**
     * Checks if a note exists for the given raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return true if note exists, false otherwise
     */
    boolean existsByRawMaterialId(UUID rawMaterialId);
}
