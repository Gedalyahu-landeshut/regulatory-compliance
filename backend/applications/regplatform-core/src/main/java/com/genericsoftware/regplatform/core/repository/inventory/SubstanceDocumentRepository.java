package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing SubstanceDocument entities.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceDocumentRepository extends JpaRepository<SubstanceDocument, UUID> {

    /**
     * Finds all documents for a substance with pagination.
     *
     * @param substanceId substance ID
     * @param pageable pagination parameters
     * @return page of SubstanceDocuments
     */
    @Query("SELECT sd FROM SubstanceDocument sd " + "LEFT JOIN FETCH sd.documentCore "
            + "WHERE sd.substanceId = :substanceId")
    Page<SubstanceDocument> findBySubstanceId(@Param("substanceId") UUID substanceId, Pageable pageable);

    /**
     * Finds a specific document by ID and substance ID.
     *
     * @param id document ID
     * @param substanceId substance ID
     * @return SubstanceDocument if found
     */
    @Query("SELECT sd FROM SubstanceDocument sd " + "LEFT JOIN FETCH sd.documentCore "
            + "WHERE sd.id = :id AND sd.substanceId = :substanceId")
    Optional<SubstanceDocument> findByIdAndSubstanceId(@Param("id") UUID id, @Param("substanceId") UUID substanceId);

    /**
     * Counts documents for a substance.
     *
     * @param substanceId substance ID
     * @return document count
     */
    long countBySubstanceId(UUID substanceId);

    /**
     * Checks if a document-substance relationship exists.
     *
     * @param substanceId substance ID
     * @param documentCoreId document core ID
     * @return true if exists
     */
    boolean existsBySubstanceIdAndDocumentCoreId(UUID substanceId, UUID documentCoreId);
}
