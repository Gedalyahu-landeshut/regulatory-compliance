package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing RawMaterialDocument entities.
 *
 * <p>
 * Provides advanced querying capabilities including dynamic filtering via Specifications.
 * </p>
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialDocumentRepository
        extends JpaRepository<RawMaterialDocument, UUID>, JpaSpecificationExecutor<RawMaterialDocument> {

    /**
     * Finds all documents for a raw material with pagination and eager loading.
     *
     * @param rawMaterialId raw material ID
     * @param pageable pagination parameters
     * @return page of RawMaterialDocuments
     */
    @Query("SELECT rmd FROM RawMaterialDocument rmd " + "LEFT JOIN FETCH rmd.documentCore "
            + "LEFT JOIN FETCH rmd.documentType " + "LEFT JOIN FETCH rmd.language "
            + "WHERE rmd.rawMaterialId = :rawMaterialId")
    Page<RawMaterialDocument> findByRawMaterialId(@Param("rawMaterialId") UUID rawMaterialId, Pageable pageable);

    /**
     * Finds a specific document by ID and raw material ID with eager loading.
     *
     * @param id document ID
     * @param rawMaterialId raw material ID
     * @return RawMaterialDocument if found
     */
    @Query("SELECT rmd FROM RawMaterialDocument rmd " + "LEFT JOIN FETCH rmd.documentCore "
            + "LEFT JOIN FETCH rmd.documentType " + "LEFT JOIN FETCH rmd.language "
            + "WHERE rmd.id = :id AND rmd.rawMaterialId = :rawMaterialId")
    Optional<RawMaterialDocument> findByIdAndRawMaterialId(@Param("id") UUID id,
            @Param("rawMaterialId") UUID rawMaterialId);

    /**
     * Counts documents for a raw material.
     *
     * @param rawMaterialId raw material ID
     * @return document count
     */
    long countByRawMaterialId(UUID rawMaterialId);

    /**
     * Counts documents for a raw material with a specific status.
     *
     * @param rawMaterialId raw material ID
     * @param status document status
     * @return document count
     */
    long countByRawMaterialIdAndStatus(UUID rawMaterialId, DocumentStatus status);

    /**
     * Counts expired documents for a raw material.
     *
     * @param rawMaterialId raw material ID
     * @param date the date to compare against (typically today)
     * @return count of expired documents
     */
    @Query("SELECT COUNT(rmd) FROM RawMaterialDocument rmd " + "WHERE rmd.rawMaterialId = :rawMaterialId "
            + "AND rmd.documentExpirationDate <= :date")
    long countExpiredDocuments(@Param("rawMaterialId") UUID rawMaterialId, @Param("date") LocalDate date);

    /**
     * Counts documents expiring within a date range.
     *
     * @param rawMaterialId raw material ID
     * @param startDate range start date
     * @param endDate range end date
     * @return count of documents expiring in the range
     */
    @Query("SELECT COUNT(rmd) FROM RawMaterialDocument rmd " + "WHERE rmd.rawMaterialId = :rawMaterialId "
            + "AND rmd.documentExpirationDate BETWEEN :startDate AND :endDate")
    long countExpiringSoonDocuments(@Param("rawMaterialId") UUID rawMaterialId, @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Checks if a document type is used by any raw material documents.
     *
     * @param documentTypeId the document type ID
     * @return true if the document type is in use
     */
    boolean existsByDocumentTypeId(UUID documentTypeId);

    /**
     * Counts how many documents use a specific document type.
     *
     * @param documentTypeId the document type ID
     * @return the count of documents using this document type
     */
    long countByDocumentTypeId(UUID documentTypeId);
}
