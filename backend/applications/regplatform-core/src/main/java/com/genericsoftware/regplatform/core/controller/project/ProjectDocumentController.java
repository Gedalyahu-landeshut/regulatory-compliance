package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.dto.project.ProjectDocumentResponse;
import com.genericsoftware.regplatform.core.service.project.ProjectDocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * REST controller for a project's attachments (MP-729 AC3), modelled on {@code RawMaterialDocumentController} but thin:
 * a file, its name and size, its uploader and upload date - no type, language, dates or status.
 *
 * <pre>
 * POST   /v1/projects/{projectId}/documents                          multipart "file"  -&gt; 201
 * GET    /v1/projects/{projectId}/documents?page&amp;size&amp;sort           -&gt; 200 page
 * GET    /v1/projects/{projectId}/documents/{documentId}/download    -&gt; 200 file stream
 * DELETE /v1/projects/{projectId}/documents/{documentId}             -&gt; 204
 * </pre>
 *
 * <p>
 * Authenticated by the central security chain like every {@code /v1} endpoint, and, like the other project controllers,
 * with no role restriction.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/projects/{projectId}/documents")
@RequiredArgsConstructor
@Slf4j
public class ProjectDocumentController {

    private final ProjectDocumentService projectDocumentService;

    /**
     * Attaches a file to a project.
     *
     * @param projectId the project ID
     * @param file the file to attach
     * @return 201 Created with the attachment; the Location header names its download URL, the only per-attachment read
     * @throws IOException if the file cannot be read or stored
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjectDocumentResponse> upload(@PathVariable UUID projectId,
            @RequestParam("file") MultipartFile file) throws IOException {
        log.info("POST /v1/projects/{}/documents", projectId);
        ProjectDocumentResponse response = projectDocumentService.upload(projectId, file);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}/download")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Lists a project's attachments, newest first by default.
     *
     * @param projectId the project ID
     * @param pageable pagination and sort, on attachment properties such as {@code createdDate}
     * @return 200 OK with a page of attachments
     */
    @GetMapping
    public ResponseEntity<Page<ProjectDocumentResponse>> list(@PathVariable UUID projectId,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(projectDocumentService.findByProjectId(projectId, pageable));
    }

    /**
     * Downloads an attachment's file.
     *
     * <p>
     * The {@code Content-Disposition} header is built with {@link ContentDisposition}, which quotes the file name and
     * adds an RFC 5987 {@code filename*} for non-ASCII names; a stored content type that is missing or unparseable
     * falls back to {@code application/octet-stream} (see {@link #contentTypeOf(String)}).
     *
     * @param projectId the project ID
     * @param documentId the attachment ID
     * @return 200 OK streaming the file
     * @throws IOException if the file cannot be loaded
     */
    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID projectId, @PathVariable UUID documentId)
            throws IOException {
        log.info("GET /v1/projects/{}/documents/{}/download", projectId, documentId);
        ProjectDocumentService.Download download = projectDocumentService.download(projectId, documentId);
        MediaType contentType = contentTypeOf(download.mimeType());
        String disposition = ContentDisposition.attachment().filename(download.fileName(), StandardCharsets.UTF_8)
                .build().toString();
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, disposition).contentType(contentType)
                .body(download.content());
    }

    /**
     * The response content type for a stored MIME type.
     *
     * <p>
     * The stored value is whatever the uploading client declared for the multipart part, unvalidated. A value Spring
     * cannot parse would otherwise make every download of that file a 500, although the bytes are intact; streaming it
     * as {@code application/octet-stream} - the type of an unknown binary - still delivers the file. This is the one
     * exception caught here: it is translated into a fallback, never into an error.
     *
     * @param mimeType the stored MIME type, possibly {@code null} or malformed
     * @return the parsed type, or {@code application/octet-stream} when it is missing or unparseable
     */
    private static MediaType contentTypeOf(String mimeType) {
        if (mimeType == null) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        try {
            return MediaType.parseMediaType(mimeType);
        } catch (InvalidMediaTypeException ex) {
            log.warn("Stored content type '{}' is not a valid MIME type; serving application/octet-stream", mimeType);
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    /**
     * Deletes an attachment and its stored file.
     *
     * @param projectId the project ID
     * @param documentId the attachment ID
     * @return 204 No Content
     * @throws IOException if the stored file cannot be deleted
     */
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> delete(@PathVariable UUID projectId, @PathVariable UUID documentId) throws IOException {
        log.info("DELETE /v1/projects/{}/documents/{}", projectId, documentId);
        projectDocumentService.delete(projectId, documentId);
        return ResponseEntity.noContent().build();
    }
}
