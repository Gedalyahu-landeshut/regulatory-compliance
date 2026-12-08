package com.genericsoftware.regplatform.core.repository.document;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing DocumentCore entities.
 *
 * @since 1.0
 */
@Repository
public interface DocumentCoreRepository extends JpaRepository<DocumentCore, UUID> {

    /**
     * Finds a document by its storage key.
     *
     * @param storageKey the storage key
     * @return DocumentCore if found
     */
    Optional<DocumentCore> findByStorageKey(String storageKey);

    /**
     * Finds a document by checksum and file size for duplicate detection.
     *
     * @param checksum SHA-256 checksum
     * @param fileSize file size in bytes
     * @return DocumentCore if found
     */
    @Query("SELECT dc FROM DocumentCore dc WHERE dc.checksum = :checksum AND dc.fileSize = :fileSize")
    Optional<DocumentCore> findByChecksumAndFileSize(@Param("checksum") String checksum,
            @Param("fileSize") Long fileSize);

    /**
     * Finds the latest version of a document by parent ID.
     *
     * @param parentId parent document ID
     * @return DocumentCore of latest version if found
     */
    @Query("SELECT dc FROM DocumentCore dc WHERE dc.parentDocument.id = :parentId AND dc.isLatest = true")
    Optional<DocumentCore> findLatestVersion(@Param("parentId") UUID parentId);
}
