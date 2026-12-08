package com.genericsoftware.regplatform.core.repository.project;

import com.genericsoftware.regplatform.core.domain.project.ProjectDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link ProjectDocument} - a project's attachments (MP-729).
 *
 * @since 1.0
 */
@Repository
public interface ProjectDocumentRepository extends JpaRepository<ProjectDocument, UUID> {

    /**
     * Finds a project's attachments, page by page, as flat rows carrying only the file's metadata.
     *
     * <p>
     * A projection rather than the entity with {@code documentCore} fetched: {@code document_core.file_content} is not
     * lazy, so under {@code blob} storage the entity would read every listed file's bytes (see
     * {@link ProjectDocumentRow}). The sort is applied to the root alias {@code pd}, so sort on {@code ProjectDocument}
     * properties such as {@code createdDate}. The separate {@code countQuery} keeps the count free of the join.
     *
     * @param projectId the project ID
     * @param pageable pagination parameters
     * @return a page of the project's attachments
     */
    @Query(value = """
            SELECT new com.genericsoftware.regplatform.core.repository.project.ProjectDocumentRow(
                   pd.id, dc.fileName, dc.fileSize, dc.mimeType, pd.createdBy, pd.createdDate)
            FROM ProjectDocument pd
            JOIN pd.documentCore dc
            WHERE pd.project.id = :projectId
            """, countQuery = "SELECT COUNT(pd) FROM ProjectDocument pd WHERE pd.project.id = :projectId")
    Page<ProjectDocumentRow> findRowsByProjectId(@Param("projectId") UUID projectId, Pageable pageable);

    /**
     * Finds one attachment of a project, with its {@code documentCore} fetched. Returns empty when the attachment does
     * not exist or belongs to another project.
     *
     * @param id the attachment ID
     * @param projectId the project ID
     * @return the attachment if found on that project
     */
    @Query("SELECT pd FROM ProjectDocument pd JOIN FETCH pd.documentCore WHERE pd.id = :id AND pd.project.id = :projectId")
    Optional<ProjectDocument> findByIdAndProjectId(@Param("id") UUID id, @Param("projectId") UUID projectId);

    /**
     * Returns the {@code document_core} IDs of every attachment of a project. Read before the project is deleted,
     * because the {@code ON DELETE CASCADE} removes the attachment rows but not the files they point to (see
     * {@code ProjectDocumentService#detachAll}).
     *
     * @param projectId the project ID
     * @return the document core IDs, empty if the project has no attachments
     */
    @Query("SELECT pd.documentCore.id FROM ProjectDocument pd WHERE pd.project.id = :projectId")
    List<UUID> findDocumentCoreIdsByProjectId(@Param("projectId") UUID projectId);

    /**
     * Deletes every attachment link of a project in ONE statement, leaving the {@code document_core} rows they point
     * to.
     *
     * <p>
     * {@code fk_project_document_project ... ON DELETE CASCADE} would remove these rows with the project, but
     * {@code ProjectDocumentService#detachAll} removes them explicitly first, so that the {@code document_core} rows
     * can be deleted afterwards ({@code fk_project_document_document_core} is {@code RESTRICT}) without depending on
     * the cascade or on the order Hibernate flushes deletions in. {@code flushAutomatically} writes pending changes
     * first; nothing is cleared, because the caller loads no {@code ProjectDocument} entity.
     *
     * @param projectId the project ID
     * @return the number of links deleted
     */
    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM ProjectDocument pd WHERE pd.project.id = :projectId")
    int deleteByProjectId(@Param("projectId") UUID projectId);
}
