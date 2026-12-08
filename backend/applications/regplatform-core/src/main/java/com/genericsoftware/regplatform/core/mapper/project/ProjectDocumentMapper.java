package com.genericsoftware.regplatform.core.mapper.project;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.project.ProjectDocument;
import com.genericsoftware.regplatform.core.dto.project.ProjectDocumentResponse;
import com.genericsoftware.regplatform.core.repository.project.ProjectDocumentRow;

/**
 * Static utility mapper for project attachments (MP-729 AC3).
 *
 * <p>
 * The uploader and upload date are the {@code project_document} row's own audit columns, not the {@code document_core}
 * row's: the link is what records "attached to this project, by whom, when".
 *
 * @since 1.0
 */
public final class ProjectDocumentMapper {

    private ProjectDocumentMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a freshly saved attachment, with its {@code documentCore} loaded, to a response.
     *
     * @param entity the attachment
     * @return the response DTO
     */
    public static ProjectDocumentResponse toResponse(ProjectDocument entity) {
        DocumentCore file = entity.getDocumentCore();
        return new ProjectDocumentResponse(entity.getId(), file.getFileName(), file.getFileSize(), file.getMimeType(),
                entity.getCreatedBy(), entity.getCreatedDate());
    }

    /**
     * Converts a list row to a response.
     *
     * @param row the attachment row
     * @return the response DTO
     */
    public static ProjectDocumentResponse toResponse(ProjectDocumentRow row) {
        return new ProjectDocumentResponse(row.id(), row.fileName(), row.fileSize(), row.mimeType(), row.createdBy(),
                row.createdDate());
    }
}
