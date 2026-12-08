package com.genericsoftware.regplatform.core.dto.project;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * One attachment of a project (MP-729 AC3) - deliberately thin: the file, its name and size, who uploaded it and when.
 *
 * @param id the attachment id, used in {@code /v1/projects/{projectId}/documents/{id}/download} and {@code DELETE}
 * @param fileName the uploaded file's original name
 * @param fileSize the file size in bytes
 * @param mimeType the file's content type as uploaded
 * @param uploadedBy the uploader's username, {@code null} when written by a system operation
 * @param uploadedAt the upload instant, {@code null} when written by a system operation
 * @since 1.0
 */
public record ProjectDocumentResponse(UUID id, String fileName, long fileSize, String mimeType, String uploadedBy,
        ZonedDateTime uploadedAt) {
}
