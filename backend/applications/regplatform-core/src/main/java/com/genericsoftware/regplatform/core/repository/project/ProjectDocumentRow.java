package com.genericsoftware.regplatform.core.repository.project;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Flat projection of one project attachment for the attachment list (MP-729 AC3): the link's id and audit columns plus
 * the file's metadata.
 *
 * <p>
 * Deliberately a projection rather than the {@code ProjectDocument} entity with its {@code DocumentCore} fetched: under
 * the default {@code blob} storage strategy {@code document_core.file_content} holds the file's bytes and is not lazy,
 * so fetching the entity would read every listed file in full just to print its name and size.
 *
 * @param id the attachment ({@code project_document}) id
 * @param fileName the file's original name
 * @param fileSize the file size in bytes
 * @param mimeType the file's content type
 * @param createdBy the uploader, {@code null} for a system operation
 * @param createdDate the upload instant, {@code null} for a system operation
 * @since 1.0
 */
public record ProjectDocumentRow(UUID id, String fileName, Long fileSize, String mimeType, String createdBy,
        ZonedDateTime createdDate) {
}
