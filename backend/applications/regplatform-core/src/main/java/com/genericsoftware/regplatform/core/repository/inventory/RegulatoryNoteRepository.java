package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.RegulatoryNote;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for RegulatoryNote entity.
 *
 * @since 1.0
 */
@Repository
public interface RegulatoryNoteRepository extends JpaRepository<RegulatoryNote, UUID> {

    /**
     * Find all notes for a substance with pagination.
     *
     * @param substanceId the substance ID
     * @param pageable the pagination information
     * @return page of regulatory notes
     */
    Page<RegulatoryNote> findBySubstanceIdOrderByCreatedDateDesc(UUID substanceId, Pageable pageable);

    /**
     * Count notes for a substance.
     *
     * @param substanceId the substance ID
     * @return the count of notes
     */
    long countBySubstanceId(UUID substanceId);
}
