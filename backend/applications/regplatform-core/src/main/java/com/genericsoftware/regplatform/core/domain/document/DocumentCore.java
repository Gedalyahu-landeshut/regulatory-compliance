package com.genericsoftware.regplatform.core.domain.document;

import jakarta.persistence.*;
import lombok.*;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import java.util.UUID;

/**
 * Core document entity that represents file metadata and storage information.
 *
 * <p>
 * This entity serves as the foundation for all document types in the system. It handles file storage abstraction and
 * versioning support. Extends AuditableEntity to track creation and modification timestamps and users.
 * </p>
 *
 * @since 1.0
 */
@Entity
@Table(name = "document_core")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(SystemAwareAuditingEntityListener.class)
public class DocumentCore extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String comment;

    // File metadata
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "file_extension", length = 10)
    private String fileExtension;

    @Column(length = 64)
    private String checksum;

    // Storage information
    @Enumerated(EnumType.STRING)
    @Column(name = "storage_type", nullable = false, length = 20)
    private StorageType storageType;

    @Column(name = "storage_key", nullable = false, length = 500)
    private String storageKey;

    @Column(name = "file_content", columnDefinition = "bytea")
    private byte[] fileContent;

    // Versioning (for future use)
    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_document_id")
    private DocumentCore parentDocument;

    @Column(name = "is_latest", nullable = false)
    @Builder.Default
    private Boolean isLatest = true;

    /**
     * Extracts file extension from the file name.
     *
     * @return The file extension in lowercase, or null if not found
     */
    public String getFileExtensionFromName() {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        }
        return null;
    }
}
