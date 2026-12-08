package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectDocument;
import com.genericsoftware.regplatform.core.dto.project.ProjectDocumentResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.project.ProjectDocumentMapper;
import com.genericsoftware.regplatform.core.repository.project.ProjectDocumentRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.service.document.DocumentCoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Manages a project's attachments (MP-729 AC3): upload, list, download and delete.
 *
 * <p>
 * Deliberately thin (design decision 3): an attachment is a {@code project_document} link to one {@code document_core}
 * row, with no document type, language, dates or status. The file itself is stored, streamed and deleted through
 * {@link DocumentCoreService}, whatever the configured storage strategy.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProjectDocumentService {

    /** {@code document_core.name} and {@code document_core.file_name} are both {@code VARCHAR(255)}. */
    static final int MAX_FILE_NAME_LENGTH = 255;

    private final ProjectDocumentRepository repository;
    private final ProjectRepository projectRepository;
    private final DocumentCoreService documentCoreService;

    /**
     * Attaches a file to a project. The file's original name is used as the document name.
     *
     * @param projectId the project ID
     * @param file the uploaded file
     * @return the created attachment
     * @throws ResourceNotFoundException if the project does not exist
     * @throws BusinessRuleException if the file is missing, empty, unnamed, or its name exceeds
     * {@value #MAX_FILE_NAME_LENGTH} characters
     * @throws IOException if the file cannot be read or stored
     */
    public ProjectDocumentResponse upload(UUID projectId, MultipartFile file) throws IOException {
        log.info("Attaching a file to project {}", projectId);
        Project project = projectRepository.findById(projectId).orElseThrow(() -> projectNotFound(projectId));
        String fileName = requireUploadableFile(file);

        DocumentCore documentCore = documentCoreService.createDocument(fileName, null, file);
        ProjectDocument saved =
                repository.save(ProjectDocument.builder().project(project).documentCore(documentCore).build());
        log.info("Attachment {} added to project {}", saved.getId(), projectId);
        return ProjectDocumentMapper.toResponse(saved);
    }

    /**
     * Lists a project's attachments, page by page.
     *
     * @param projectId the project ID
     * @param pageable pagination and sort, on {@code ProjectDocument} properties such as {@code createdDate}
     * @return a page of attachments
     * @throws ResourceNotFoundException if the project does not exist
     */
    @Transactional(readOnly = true)
    public Page<ProjectDocumentResponse> findByProjectId(UUID projectId, Pageable pageable) {
        requireProjectExists(projectId);
        return repository.findRowsByProjectId(projectId, pageable).map(ProjectDocumentMapper::toResponse);
    }

    /**
     * Loads an attachment's file for download.
     *
     * @param projectId the project ID
     * @param documentId the attachment ID
     * @return the file's name, content type and content
     * @throws ResourceNotFoundException if the project or the attachment does not exist, or the attachment belongs to
     * another project
     * @throws IOException if the file cannot be loaded
     */
    @Transactional(readOnly = true)
    public Download download(UUID projectId, UUID documentId) throws IOException {
        DocumentCore file = getAttachment(projectId, documentId).getDocumentCore();
        Resource content = documentCoreService.loadFileContentAsResource(file.getId());
        return new Download(file.getFileName(), file.getMimeType(), content);
    }

    /**
     * Deletes an attachment: the link, then its {@code document_core} row and the stored file (design doc §5,
     * obligation 4).
     *
     * <p>
     * <b>Inline, inside this transaction</b> - the existing pattern; no after-commit file deletion exists in this
     * codebase. The order is forced by two facts. {@code fk_project_document_document_core} is
     * {@code ON DELETE RESTRICT}, so the link is deleted and FLUSHED before the file row goes. And the file is deleted
     * through {@link DocumentCoreService#deleteDocument(UUID)}, which reads the row's storage key and deletes the
     * stored file <em>before</em> removing the row - unlike {@code deleteFileOnly}, which looks the row up and silently
     * skips the file once the row is already deleted. If the file deletion fails, the {@link IOException} propagates
     * and, being checked, does not roll back the link's deletion: the file and its row are left behind, orphaned but
     * consistent.
     *
     * @param projectId the project ID
     * @param documentId the attachment ID
     * @throws ResourceNotFoundException if the project or the attachment does not exist, or the attachment belongs to
     * another project
     * @throws IOException if the stored file cannot be deleted
     */
    public void delete(UUID projectId, UUID documentId) throws IOException {
        log.info("Deleting attachment {} of project {}", documentId, projectId);
        ProjectDocument attachment = getAttachment(projectId, documentId);
        UUID documentCoreId = attachment.getDocumentCore().getId();

        repository.delete(attachment);
        repository.flush();
        documentCoreService.deleteDocument(documentCoreId);
        log.info("Attachment {} deleted from project {}", documentId, projectId);
    }

    /**
     * Detaches every attachment from a project, first of the three steps of deleting it (design doc §5, obligation 3):
     * collects the attachments' {@code document_core} ids, then bulk-deletes the project's links - one statement.
     *
     * <p>
     * {@code fk_project_document_project ... ON DELETE CASCADE} would remove the links with the project, but never the
     * {@code document_core} rows - nor the stored files - they point to, which is why the ids are collected BEFORE the
     * links go. Removing the links up front also clears the {@code RESTRICT} FK from a link to its file, so
     * {@link #deleteFiles(List)} can later remove the file rows. Nothing here touches a stored file: the caller deletes
     * the project and flushes in between, so a refused project delete rolls this back with every file intact.
     *
     * <pre>
     * 1. detachAll(projectId)          collect the file ids, bulk-delete the links   (this method)
     * 2. delete the project + flush    any database refusal surfaces HERE            (the caller)
     * 3. deleteFiles(fileIds)          only once the project's DELETE was accepted   ({@link #deleteFiles(List)})
     * </pre>
     *
     * @param projectId the project ID; its existence is the caller's check
     * @return the {@code document_core} ids of the detached attachments, for {@link #deleteFiles(List)}; empty when
     * there were none
     * @see com.genericsoftware.regplatform.core.service.project.ProjectService#delete(UUID)
     */
    public List<UUID> detachAll(UUID projectId) {
        List<UUID> documentCoreIds = repository.findDocumentCoreIdsByProjectId(projectId);
        int detached = repository.deleteByProjectId(projectId);
        log.info("Detached {} attachment(s) from project {}", detached, projectId);
        return documentCoreIds;
    }

    /**
     * Deletes detached attachment files - their stored content and their {@code document_core} rows - the last step of
     * deleting a project (see {@link #detachAll(UUID)}).
     *
     * <p>
     * Call it only once the project's DELETE has been flushed and accepted. Each file goes through
     * {@link DocumentCoreService#deleteDocument(UUID)}, which deletes the stored file and then schedules the row's
     * removal. Files are deleted inline rather than after commit - no after-commit file deletion exists in this
     * codebase - so the remaining window is a failure of the commit itself, after which a row would point at a deleted
     * file. If a stored file cannot be deleted, the {@link IOException} propagates and, being checked, does not roll
     * back: the files already removed are gone with their rows, and the failing file and every later one stay behind
     * with their rows, orphaned but consistent.
     *
     * @param documentCoreIds the ids {@link #detachAll(UUID)} returned
     * @throws IOException if a stored file cannot be deleted
     */
    public void deleteFiles(List<UUID> documentCoreIds) throws IOException {
        for (UUID documentCoreId : documentCoreIds) {
            documentCoreService.deleteDocument(documentCoreId);
        }
        log.info("Deleted {} detached attachment file(s)", documentCoreIds.size());
    }

    private ProjectDocument getAttachment(UUID projectId, UUID documentId) {
        requireProjectExists(projectId);
        return repository.findByIdAndProjectId(documentId, projectId).orElseThrow(() -> {
            log.warn("Attachment {} not found on project {}", documentId, projectId);
            return new ResourceNotFoundException("exception.project.document.not.found", documentId, projectId);
        });
    }

    private void requireProjectExists(UUID projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw projectNotFound(projectId);
        }
    }

    private static ResourceNotFoundException projectNotFound(UUID projectId) {
        log.warn("Project not found with ID: {}", projectId);
        return new ResourceNotFoundException("exception.project.not.found.by.id", projectId);
    }

    /**
     * Rejects a file that would fail {@code document_core}'s NOT NULL / length constraints as an opaque 500.
     *
     * <p>
     * The two names are checked as they are STORED: {@code document_core.name} receives the stripped name returned
     * here, while {@link DocumentCoreService#createDocument} writes {@code file_name} from the RAW
     * {@code getOriginalFilename()}, surrounding blanks included. The length rule is therefore applied to the raw name
     * - never shorter than the stripped one - so a 254-character name followed by two spaces is refused here rather
     * than by the {@code VARCHAR(255)} column.
     *
     * @param file the uploaded file
     * @return the file's original name, stripped, used as the document name
     * @throws BusinessRuleException if the file is missing or empty, its name is blank, or its raw name exceeds
     * {@value #MAX_FILE_NAME_LENGTH} characters
     */
    private static String requireUploadableFile(MultipartFile file) {
        String rawName = file == null || file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String fileName = rawName.strip();
        if (file == null || file.isEmpty() || fileName.isEmpty()) {
            throw new BusinessRuleException("exception.project.document.file.required");
        }
        if (rawName.length() > MAX_FILE_NAME_LENGTH) {
            throw new BusinessRuleException("exception.project.document.file.name.too.long", MAX_FILE_NAME_LENGTH);
        }
        return fileName;
    }

    /**
     * An attachment's file, ready to stream.
     *
     * @param fileName the original file name, for {@code Content-Disposition}
     * @param mimeType the stored content type
     * @param content the file content
     */
    public record Download(String fileName, String mimeType, Resource content) {
    }
}
