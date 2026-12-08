package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.repository.document.DocumentCoreRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectDocumentRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Abstract base class for {@code ProjectDocumentController} integration tests (MP-729 AC3): project attachments
 * uploaded, listed, downloaded and deleted over HTTP with a real Keycloak token and a real database.
 *
 * <p>
 * Covers what only a running application can answer: that every route is authenticated (401 without a token), that a
 * multipart upload round-trips byte for byte, that the uploader and upload date - the attachment row's audit columns -
 * arrive populated from the real principal, and that every 400 and 404 refusal arrives as an RFC 7807 ProblemDetail
 * whose title, detail and status are asserted exactly, in English and in French (the 401 cases assert the status only).
 * Nothing here mocks a user or relaxes security.
 *
 * <p>
 * NOT {@code @Transactional}: MockMvc requests commit in their own transactions, so fixtures are removed in
 * {@link #tearDown()} - attachment links first, then their files, then the projects and the statuses, because the test
 * schema carries no {@code ON DELETE CASCADE}.
 *
 * @since 1.0
 */
@DisplayName("ProjectDocumentController Integration Tests")
abstract class ProjectDocumentControllerAbstractIT {

    private static final String DOCUMENTS_PATH = "/v1/projects/{projectId}/documents";
    private static final String DOCUMENT_PATH = DOCUMENTS_PATH + "/{documentId}";
    private static final String DOWNLOAD_PATH = DOCUMENT_PATH + "/download";
    private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final String SYSADMIN = "sysadmin";
    private static final String PROJECT_NOT_FOUND_EN = "en|Resource Not Found|Project with ID '%s' not found";
    private static final String PROJECT_NOT_FOUND_FR = "fr|Ressource non trouvée|Projet avec l'ID '%s' non trouvé";
    private static final String ATTACHMENT_NOT_FOUND_EN =
            "en|Resource Not Found|Attachment with ID '%s' not found on project '%s'";
    private static final String ATTACHMENT_NOT_FOUND_FR =
            "fr|Ressource non trouvée|Pièce jointe avec l'ID '%s' introuvable sur le projet '%s'";

    /** {@code document_core.file_name} is {@code VARCHAR(255)}; mirrors {@code ProjectDocumentService}. */
    private static final int MAX_FILE_NAME_LENGTH = 255;

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected KeycloakAuthHelper authHelper;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected ProjectRepository projectRepository;

    @Autowired
    protected ProjectDocumentRepository projectDocumentRepository;

    @Autowired
    protected DocumentCoreRepository documentCoreRepository;

    @Autowired
    protected ProjectStatusRepository projectStatusRepository;

    @Autowired
    protected RinseStatusRepository rinseStatusRepository;

    protected HttpHeaders authHeaders;

    /**
     * The same bearer token WITHOUT a content type. {@code KeycloakAuthHelper} always adds
     * {@code Content-Type: application/json}, which would override the multipart content type MockMvc sets and make the
     * upload endpoint ({@code consumes = multipart/form-data}) answer 415.
     */
    protected HttpHeaders multipartHeaders;

    protected UUID projectId;
    protected UUID otherProjectId;

    private final List<UUID> createdProjectIds = new ArrayList<>();
    private UUID projectStatusId;
    private UUID rinseStatusId;

    @BeforeEach
    void setUp() {
        authHeaders = authHelper.sysadminHeaders();
        multipartHeaders = new HttpHeaders();
        multipartHeaders.set(HttpHeaders.AUTHORIZATION, authHeaders.getFirst(HttpHeaders.AUTHORIZATION));
        ProjectStatus projectStatus = projectStatusRepository
                .save(ProjectStatus.builder().name(unique("In progress")).color("#DBEAFE").active(true).build());
        RinseStatus rinseStatus =
                rinseStatusRepository.save(RinseStatus.builder().name(unique("Leave-on")).active(true).build());
        projectStatusId = projectStatus.getId();
        rinseStatusId = rinseStatus.getId();
        projectId = saveProject(projectStatus, rinseStatus);
        otherProjectId = saveProject(projectStatus, rinseStatus);
    }

    @AfterEach
    void tearDown() {
        for (UUID id : createdProjectIds) {
            List<UUID> fileIds = projectDocumentRepository.findDocumentCoreIdsByProjectId(id);
            projectDocumentRepository.findAll().stream()
                    .filter(attachment -> fileIds.contains(attachment.getDocumentCore().getId()))
                    .forEach(projectDocumentRepository::delete);
            documentCoreRepository.deleteAllById(fileIds);
        }
        projectRepository.deleteAllById(createdProjectIds);
        projectStatusRepository.deleteById(projectStatusId);
        rinseStatusRepository.deleteById(rinseStatusId);
    }

    private UUID saveProject(ProjectStatus projectStatus, RinseStatus rinseStatus) {
        Project project = projectRepository.save(Project.builder().name(unique("Hydrating serum"))
                .code(unique("P").substring(0, 10)).projectStatus(projectStatus).rinseStatus(rinseStatus).build());
        createdProjectIds.add(project.getId());
        return project.getId();
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static MockMultipartFile file(String name, String contentType, String content) {
        return new MockMultipartFile("file", name, contentType, content.getBytes(StandardCharsets.UTF_8));
    }

    /** Uploads a file to the given project and returns the new attachment's id. */
    private String upload(UUID targetProjectId, MockMultipartFile file) throws Exception {
        MvcResult result = mockMvc
                .perform(multipart(DOCUMENTS_PATH, targetProjectId).file(file).headers(multipartHeaders).with(csrf()))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    // ── 401: every route is authenticated ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST returns 401 when not authenticated, and stores nothing")
    void upload_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(
                multipart(DOCUMENTS_PATH, projectId).file(file("brief.pdf", "application/pdf", "PDF")).with(csrf()))
                .andExpect(status().isUnauthorized());

        assertThat(projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId)).isEmpty();
    }

    @Test
    @DisplayName("GET list returns 401 when not authenticated")
    void list_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(get(DOCUMENTS_PATH, projectId)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET download returns 401 when not authenticated")
    void download_returns401_when_notAuthenticated() throws Exception {
        String documentId = upload(projectId, file("brief.pdf", "application/pdf", "PDF"));

        mockMvc.perform(get(DOWNLOAD_PATH, projectId, documentId)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("DELETE returns 401 when not authenticated, and deletes nothing")
    void delete_returns401_when_notAuthenticated() throws Exception {
        String documentId = upload(projectId, file("brief.pdf", "application/pdf", "PDF"));

        mockMvc.perform(delete(DOCUMENT_PATH, projectId, documentId).with(csrf())).andExpect(status().isUnauthorized());

        assertThat(projectDocumentRepository.findById(UUID.fromString(documentId))).isPresent();
    }

    // ── upload ────────────────────────────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST uploads a multipart file: 201, Location to its download, metadata and audit fields populated")
    void upload_returns201WithAuditFields_when_authenticated() throws Exception {
        mockMvc.perform(multipart(DOCUMENTS_PATH, projectId).file(file("brief.pdf", "application/pdf", "PDF content"))
                .headers(multipartHeaders).with(csrf())).andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, endsWith("/download")))
                .andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.fileName").value("brief.pdf"))
                .andExpect(jsonPath("$.fileSize").value("PDF content".length()))
                .andExpect(jsonPath("$.mimeType").value("application/pdf"))
                .andExpect(jsonPath("$.uploadedBy").value(SYSADMIN)).andExpect(jsonPath("$.uploadedAt").exists());

        assertThat(projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId)).hasSize(1);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"',
            value = {"en|Validation Failed|Choose a file that is not empty.",
                    "fr|Échec de la validation|Choisissez un fichier qui n'est pas vide."})
    @DisplayName("POST returns 400 with the localized detail when the file is empty")
    void upload_returns400_when_fileEmpty(String language, String title, String detail) throws Exception {
        mockMvc.perform(multipart(DOCUMENTS_PATH, projectId).file(file("empty.pdf", "application/pdf", ""))
                .headers(multipartHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail)).andExpect(jsonPath("$.status").value(400));

        assertThat(projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|',
            value = {"en|Validation Failed|The file name must not exceed 255 characters.",
                    "fr|Échec de la validation|Le nom du fichier ne doit pas dépasser 255 caractères."})
    @DisplayName("POST returns 400 with the localized detail when the file name is one character too long")
    void upload_returns400_when_fileNameTooLong(String language, String title, String detail) throws Exception {
        String fileName = "a".repeat(MAX_FILE_NAME_LENGTH - ".pdf".length() + 1) + ".pdf";

        mockMvc.perform(multipart(DOCUMENTS_PATH, projectId).file(file(fileName, "application/pdf", "PDF"))
                .headers(multipartHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail)).andExpect(jsonPath("$.status").value(400));

        assertThat(projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId)).isEmpty();
    }

    /**
     * {@code document_core.file_name} stores the RAW original name, blanks included, so the length rule applies to it:
     * a name that fits only once stripped must be refused with the localized 400, never reach the column as a 500.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|',
            value = {"en|Validation Failed|The file name must not exceed 255 characters.",
                    "fr|Échec de la validation|Le nom du fichier ne doit pas dépasser 255 caractères."})
    @DisplayName("POST returns 400, never 500, when the name is 254 characters plus two trailing spaces")
    void upload_returns400_when_rawFileNameTooLongWithTrailingSpaces(String language, String title, String detail)
            throws Exception {
        String fileName = "a".repeat(MAX_FILE_NAME_LENGTH - 1) + "  ";

        mockMvc.perform(multipart(DOCUMENTS_PATH, projectId).file(file(fileName, "application/pdf", "PDF"))
                .headers(multipartHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail)).andExpect(jsonPath("$.status").value(400));

        assertThat(projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {PROJECT_NOT_FOUND_EN, PROJECT_NOT_FOUND_FR})
    @DisplayName("POST returns 404 with the localized detail when the project does not exist")
    void upload_returns404_when_projectMissing(String language, String title, String detail) throws Exception {
        mockMvc.perform(multipart(DOCUMENTS_PATH, UNKNOWN_ID).file(file("brief.pdf", "application/pdf", "PDF"))
                .headers(multipartHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(UNKNOWN_ID)))
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── list ──────────────────────────────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET lists only this project's attachments, with their uploader")
    void list_returnsOnlyThisProjectsAttachments_when_authenticated() throws Exception {
        upload(projectId, file("brief.pdf", "application/pdf", "one"));
        upload(projectId, file("label.png", "image/png", "two"));
        upload(otherProjectId, file("other.txt", "text/plain", "three"));

        mockMvc.perform(get(DOCUMENTS_PATH, projectId).headers(authHeaders)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].fileName").value(containsInAnyOrder("brief.pdf", "label.png")))
                .andExpect(jsonPath("$.content[*].uploadedBy").value(containsInAnyOrder(SYSADMIN, SYSADMIN)));
    }

    @Test
    @DisplayName("GET list returns an empty page when the project has no attachment")
    void list_returnsEmptyPage_when_noAttachment() throws Exception {
        mockMvc.perform(get(DOCUMENTS_PATH, projectId).headers(authHeaders)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(0)).andExpect(jsonPath("$.content").isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {PROJECT_NOT_FOUND_EN, PROJECT_NOT_FOUND_FR})
    @DisplayName("GET list returns 404 with the localized detail when the project does not exist")
    void list_returns404_when_projectMissing(String language, String title, String detail) throws Exception {
        mockMvc.perform(
                get(DOCUMENTS_PATH, UNKNOWN_ID).headers(authHeaders).header(HttpHeaders.ACCEPT_LANGUAGE, language))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(UNKNOWN_ID)))
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── download ──────────────────────────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET download streams the exact bytes with the file name and content type")
    void download_returnsFileContent_when_authenticated() throws Exception {
        String documentId = upload(projectId, file("brief.pdf", "application/pdf", "Download test content"));

        MvcResult result =
                mockMvc.perform(get(DOWNLOAD_PATH, projectId, documentId).headers(authHeaders))
                        .andExpect(status().isOk()).andExpect(content().contentType("application/pdf"))
                        .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"=?UTF-8?Q?brief.pdf?=\"; filename*=UTF-8''brief.pdf"))
                        .andReturn();

        assertThat(result.getResponse().getContentAsByteArray())
                .isEqualTo("Download test content".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("GET download serves application/octet-stream when the stored content type is not a valid MIME type")
    void download_fallsBackToOctetStream_when_storedContentTypeUnparseable() throws Exception {
        // The part's declared content type is stored as sent; "not a mime type" has no '/' and cannot be parsed.
        String documentId = upload(projectId, file("notes.bin", "not a mime type", "Raw bytes"));

        MvcResult result = mockMvc.perform(get(DOWNLOAD_PATH, projectId, documentId).headers(authHeaders))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andReturn();

        assertThat(result.getResponse().getContentAsByteArray())
                .isEqualTo("Raw bytes".getBytes(StandardCharsets.UTF_8));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {ATTACHMENT_NOT_FOUND_EN, ATTACHMENT_NOT_FOUND_FR})
    @DisplayName("GET download returns 404 with the localized detail when the attachment belongs to another project")
    void download_returns404_when_attachmentOfAnotherProject(String language, String title, String detail)
            throws Exception {
        String othersDocumentId = upload(otherProjectId, file("other.pdf", "application/pdf", "PDF"));

        mockMvc.perform(get(DOWNLOAD_PATH, projectId, othersDocumentId).headers(authHeaders)
                .header(HttpHeaders.ACCEPT_LANGUAGE, language)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(othersDocumentId, projectId)))
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── delete ────────────────────────────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("DELETE returns 204 and removes the attachment and its stored file")
    void delete_returns204AndRemovesFile_when_authenticated() throws Exception {
        String documentId = upload(projectId, file("brief.pdf", "application/pdf", "PDF"));
        UUID fileId = projectDocumentRepository.findDocumentCoreIdsByProjectId(projectId).get(0);

        mockMvc.perform(delete(DOCUMENT_PATH, projectId, documentId).headers(authHeaders).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(projectDocumentRepository.findById(UUID.fromString(documentId))).isEmpty();
        assertThat(documentCoreRepository.findById(fileId)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {ATTACHMENT_NOT_FOUND_EN, ATTACHMENT_NOT_FOUND_FR})
    @DisplayName("DELETE returns 404 with the localized detail, and deletes nothing, when the attachment belongs to another project")
    void delete_returns404_when_attachmentOfAnotherProject(String language, String title, String detail)
            throws Exception {
        String othersDocumentId = upload(otherProjectId, file("other.pdf", "application/pdf", "PDF"));

        mockMvc.perform(delete(DOCUMENT_PATH, projectId, othersDocumentId).headers(authHeaders)
                .header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(othersDocumentId, projectId)))
                .andExpect(jsonPath("$.status").value(404));

        assertThat(projectDocumentRepository.findById(UUID.fromString(othersDocumentId))).isPresent();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {ATTACHMENT_NOT_FOUND_EN, ATTACHMENT_NOT_FOUND_FR})
    @DisplayName("DELETE returns 404 with the localized detail for an unknown attachment id")
    void delete_returns404_when_attachmentUnknown(String language, String title, String detail) throws Exception {
        mockMvc.perform(delete(DOCUMENT_PATH, projectId, UNKNOWN_ID).headers(authHeaders)
                .header(HttpHeaders.ACCEPT_LANGUAGE, language).with(csrf())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail.formatted(UNKNOWN_ID, projectId)))
                .andExpect(jsonPath("$.status").value(404));
    }
}
