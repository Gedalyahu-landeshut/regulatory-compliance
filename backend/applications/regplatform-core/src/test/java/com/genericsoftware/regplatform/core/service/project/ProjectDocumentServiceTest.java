package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectDocument;
import com.genericsoftware.regplatform.core.dto.project.ProjectDocumentResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectDocumentRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectDocumentRow;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.service.document.DocumentCoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectDocumentService Unit Tests")
class ProjectDocumentServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Mock
    private ProjectDocumentRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DocumentCoreService documentCoreService;

    @InjectMocks
    private ProjectDocumentService service;

    private UUID projectId;
    private Project project;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        project = Project.builder().id(projectId).name("Acme Mascara").code("PRJ5235MA").build();
    }

    private static DocumentCore file(String fileName) {
        return DocumentCore.builder().id(UUID.randomUUID()).name(fileName).fileName(fileName).fileSize(42L)
                .mimeType("application/pdf").storageKey("key").build();
    }

    private ProjectDocument attachment(DocumentCore file) {
        ProjectDocument attachment =
                ProjectDocument.builder().id(UUID.randomUUID()).project(project).documentCore(file).build();
        attachment.setCreatedBy("jane.doe");
        return attachment;
    }

    @Test
    @DisplayName("upload stores the file under its original name and links it to the project")
    void upload_createsAttachment_when_projectExists() throws IOException {
        MockMultipartFile upload = new MockMultipartFile("file", "brief.pdf", "application/pdf",
                "content".getBytes(StandardCharsets.UTF_8));
        DocumentCore stored = file("brief.pdf");
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(documentCoreService.createDocument("brief.pdf", null, upload)).thenReturn(stored);
        when(repository.save(any(ProjectDocument.class))).thenAnswer(invocation -> {
            ProjectDocument saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            saved.setCreatedBy("jane.doe");
            return saved;
        });

        ProjectDocumentResponse response = service.upload(projectId, upload);

        assertThat(response.fileName()).isEqualTo("brief.pdf");
        assertThat(response.fileSize()).isEqualTo(42L);
        assertThat(response.mimeType()).isEqualTo("application/pdf");
        assertThat(response.uploadedBy()).isEqualTo("jane.doe");
    }

    @Test
    @DisplayName("upload throws ResourceNotFoundException and stores nothing when the project does not exist")
    void upload_throwsNotFound_when_projectMissing() throws IOException {
        MockMultipartFile upload = new MockMultipartFile("file", "brief.pdf", "application/pdf", new byte[] {1});
        when(projectRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.upload(MISSING_ID, upload)).isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("exception.project.not.found.by.id");
        verify(documentCoreService, never()).createDocument(anyString(), nullable(String.class),
                any(MultipartFile.class));
    }

    @Test
    @DisplayName("upload rejects an empty file before storing anything")
    void upload_throwsBusinessRule_when_fileEmpty() throws IOException {
        MockMultipartFile upload = new MockMultipartFile("file", "brief.pdf", "application/pdf", new byte[0]);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> service.upload(projectId, upload)).isInstanceOf(BusinessRuleException.class)
                .extracting("messageKey").isEqualTo("exception.project.document.file.required");
        verify(documentCoreService, never()).createDocument(anyString(), nullable(String.class),
                any(MultipartFile.class));
    }

    @Test
    @DisplayName("upload rejects a file name longer than the document_core column")
    void upload_throwsBusinessRule_when_fileNameTooLong() {
        String longName = "a".repeat(ProjectDocumentService.MAX_FILE_NAME_LENGTH) + ".pdf";
        MockMultipartFile upload = new MockMultipartFile("file", longName, "application/pdf", new byte[] {1});
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> service.upload(projectId, upload)).isInstanceOf(BusinessRuleException.class)
                .extracting("messageKey").isEqualTo("exception.project.document.file.name.too.long");
    }

    @Test
    @DisplayName("upload accepts a file name of exactly the column's 255 characters")
    void upload_createsAttachment_when_fileNameExactlyMaxLength() throws IOException {
        String maxName = "a".repeat(ProjectDocumentService.MAX_FILE_NAME_LENGTH - ".pdf".length()) + ".pdf";
        MockMultipartFile upload = new MockMultipartFile("file", maxName, "application/pdf", new byte[] {1});
        DocumentCore stored = file(maxName);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(documentCoreService.createDocument(maxName, null, upload)).thenReturn(stored);
        when(repository.save(any(ProjectDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectDocumentResponse response = service.upload(projectId, upload);

        assertThat(maxName).hasSize(ProjectDocumentService.MAX_FILE_NAME_LENGTH);
        assertThat(response.fileName()).isEqualTo(maxName);
    }

    @Test
    @DisplayName("upload rejects a non-empty file whose name is blank as a missing file")
    void upload_throwsFileRequired_when_fileNameBlank() throws IOException {
        MockMultipartFile upload = new MockMultipartFile("file", "   ", "application/pdf", new byte[] {1});
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> service.upload(projectId, upload)).isInstanceOf(BusinessRuleException.class)
                .extracting("messageKey").isEqualTo("exception.project.document.file.required");
        verify(documentCoreService, never()).createDocument(anyString(), nullable(String.class),
                any(MultipartFile.class));
    }

    @Test
    @DisplayName("upload measures the RAW name, which file_name stores: 254 characters plus two trailing spaces is refused")
    void upload_throwsBusinessRule_when_rawNameTooLongOnlyWithTrailingBlanks() throws IOException {
        String paddedName = "a".repeat(ProjectDocumentService.MAX_FILE_NAME_LENGTH - 1) + "  ";
        MockMultipartFile upload = new MockMultipartFile("file", paddedName, "application/pdf", new byte[] {1});
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> service.upload(projectId, upload)).isInstanceOf(BusinessRuleException.class)
                .extracting("messageKey").isEqualTo("exception.project.document.file.name.too.long");
        verify(documentCoreService, never()).createDocument(anyString(), nullable(String.class),
                any(MultipartFile.class));
    }

    @Test
    @DisplayName("list maps the metadata rows of an existing project")
    void findByProjectId_returnsRows_when_projectExists() {
        Pageable pageable = PageRequest.of(0, 20);
        ZonedDateTime uploadedAt = ZonedDateTime.now();
        ProjectDocumentRow row =
                new ProjectDocumentRow(UUID.randomUUID(), "spec.docx", 1024L, "application/msword", "jane", uploadedAt);
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(repository.findRowsByProjectId(projectId, pageable)).thenReturn(new PageImpl<>(List.of(row), pageable, 1));

        Page<ProjectDocumentResponse> result = service.findByProjectId(projectId, pageable);

        assertThat(result.getContent()).containsExactly(
                new ProjectDocumentResponse(row.id(), "spec.docx", 1024L, "application/msword", "jane", uploadedAt));
    }

    @Test
    @DisplayName("list returns an empty page when the project has no attachment")
    void findByProjectId_returnsEmptyPage_when_noAttachment() {
        Pageable pageable = PageRequest.of(0, 20);
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(repository.findRowsByProjectId(projectId, pageable)).thenReturn(Page.empty(pageable));

        assertThat(service.findByProjectId(projectId, pageable).getContent()).isEmpty();
    }

    @Test
    @DisplayName("list throws ResourceNotFoundException when the project does not exist")
    void findByProjectId_throwsNotFound_when_projectMissing() {
        when(projectRepository.existsById(MISSING_ID)).thenReturn(false);

        assertThatThrownBy(() -> service.findByProjectId(MISSING_ID, PageRequest.of(0, 20)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).findRowsByProjectId(any(UUID.class), any(Pageable.class));
    }

    @Test
    @DisplayName("download returns the file's name, content type and content")
    void download_returnsFile_when_attachmentOnProject() throws IOException {
        DocumentCore stored = file("brief.pdf");
        ProjectDocument attachment = attachment(stored);
        Resource content = new ByteArrayResource(new byte[] {1, 2});
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(repository.findByIdAndProjectId(attachment.getId(), projectId)).thenReturn(Optional.of(attachment));
        when(documentCoreService.loadFileContentAsResource(stored.getId())).thenReturn(content);

        ProjectDocumentService.Download download = service.download(projectId, attachment.getId());

        assertThat(download.fileName()).isEqualTo("brief.pdf");
        assertThat(download.mimeType()).isEqualTo("application/pdf");
        assertThat(download.content()).isSameAs(content);
    }

    @Test
    @DisplayName("download throws ResourceNotFoundException when the attachment belongs to another project")
    void download_throwsNotFound_when_attachmentOfAnotherProject() throws IOException {
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(repository.findByIdAndProjectId(MISSING_ID, projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.download(projectId, MISSING_ID)).isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("exception.project.document.not.found");
        verify(documentCoreService, never()).loadFileContentAsResource(any(UUID.class));
    }

    @Test
    @DisplayName("delete removes and flushes the link, then deletes the file row and its stored file")
    void delete_removesLinkThenFile_when_attachmentOnProject() throws IOException {
        DocumentCore stored = file("brief.pdf");
        ProjectDocument attachment = attachment(stored);
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(repository.findByIdAndProjectId(attachment.getId(), projectId)).thenReturn(Optional.of(attachment));

        service.delete(projectId, attachment.getId());

        InOrder inOrder = inOrder(repository, documentCoreService);
        inOrder.verify(repository).delete(attachment);
        inOrder.verify(repository).flush();
        inOrder.verify(documentCoreService).deleteDocument(stored.getId());
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException and deletes nothing when the attachment is on another project")
    void delete_throwsNotFound_when_attachmentOfAnotherProject() throws IOException {
        UUID otherProjectsAttachment = UUID.randomUUID();
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(repository.findByIdAndProjectId(otherProjectsAttachment, projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(projectId, otherProjectsAttachment)).isInstanceOfSatisfying(
                ResourceNotFoundException.class,
                ex -> assertThat(ex.getParameters()).containsExactly(otherProjectsAttachment, projectId));
        verify(repository, never()).delete(any(ProjectDocument.class));
        verify(documentCoreService, never()).deleteDocument(any(UUID.class));
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when the project does not exist")
    void delete_throwsNotFound_when_projectMissing() {
        when(projectRepository.existsById(MISSING_ID)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(MISSING_ID, UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class).extracting("messageKey")
                .isEqualTo("exception.project.not.found.by.id");
        verify(repository, never()).findByIdAndProjectId(any(UUID.class), eq(MISSING_ID));
    }

    // ── project deletion: detachAll, then (after the caller's flushed DELETE) deleteFiles ────────────────────────────

    @Test
    @DisplayName("detachAll collects the attachments' file ids before bulk-deleting the links, and touches no file")
    void detachAll_returnsFileIdsAndDeletesLinks_when_projectHasAttachments() {
        UUID firstFile = UUID.randomUUID();
        UUID secondFile = UUID.randomUUID();
        when(repository.findDocumentCoreIdsByProjectId(projectId)).thenReturn(List.of(firstFile, secondFile));
        when(repository.deleteByProjectId(projectId)).thenReturn(2);

        List<UUID> detached = service.detachAll(projectId);

        assertThat(detached).containsExactly(firstFile, secondFile);
        InOrder inOrder = inOrder(repository);
        inOrder.verify(repository).findDocumentCoreIdsByProjectId(projectId);
        inOrder.verify(repository).deleteByProjectId(projectId);
        verifyNoInteractions(documentCoreService);
    }

    @Test
    @DisplayName("detachAll returns no file id when the project has no attachment")
    void detachAll_returnsEmpty_when_projectHasNoAttachment() {
        when(repository.findDocumentCoreIdsByProjectId(projectId)).thenReturn(List.of());

        assertThat(service.detachAll(projectId)).isEmpty();
        verify(repository).deleteByProjectId(projectId);
    }

    @Test
    @DisplayName("deleteFiles deletes each detached file, in order, through DocumentCoreService")
    void deleteFiles_deletesEachFile_when_idsGiven() throws IOException {
        UUID firstFile = UUID.randomUUID();
        UUID secondFile = UUID.randomUUID();

        service.deleteFiles(List.of(firstFile, secondFile));

        InOrder inOrder = inOrder(documentCoreService);
        inOrder.verify(documentCoreService).deleteDocument(firstFile);
        inOrder.verify(documentCoreService).deleteDocument(secondFile);
    }

    @Test
    @DisplayName("deleteFiles stops at the first file that cannot be deleted, leaving the later ones")
    void deleteFiles_propagatesIOException_when_fileCannotBeDeleted() throws IOException {
        UUID failing = UUID.randomUUID();
        UUID later = UUID.randomUUID();
        doThrow(new IOException("disk")).when(documentCoreService).deleteDocument(failing);

        assertThatThrownBy(() -> service.deleteFiles(List.of(failing, later))).isInstanceOf(IOException.class);
        verify(documentCoreService, never()).deleteDocument(later);
    }
}
