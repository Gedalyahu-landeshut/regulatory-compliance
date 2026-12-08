package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Language;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.DocumentType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDocumentRequest;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDocumentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.LanguageRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.DocumentTypeRepository;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Abstract base class for RawMaterialDocumentService integration tests.
 *
 * <p>
 * Tests document type, language, expiration tracking, status calculation, and dynamic search with real database
 * persistence. No mocking - uses real Spring beans and database.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("RawMaterialDocumentService Integration Tests")
@Transactional
abstract class RawMaterialDocumentServiceAbstractIT {

    @Autowired
    protected RawMaterialDocumentService rawMaterialDocumentService;

    @Autowired
    protected RawMaterialDocumentRepository rawMaterialDocumentRepository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected DocumentTypeRepository documentTypeRepository;

    @Autowired
    protected LanguageRepository languageRepository;

    protected UUID rawMaterialId;
    protected UUID documentTypeId;
    protected String languageCode;

    @BeforeEach
    void setUp() {
        // Create reference data
        Language language =
                languageRepository.save(Language.builder().code("en").name("English").nativeName("English").build());
        languageCode = language.getCode();

        DocumentType documentType = documentTypeRepository
                .save(DocumentType.builder().name("Certificate").code("CERT").description("Test Certificate").build());
        documentTypeId = documentType.getId();

        // Create raw material
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Test Raw Material").build());
        rawMaterialId = rawMaterial.getId();
    }

    @AfterEach
    void tearDown() {
        rawMaterialDocumentRepository.deleteAll();
        rawMaterialRepository.deleteAll();
        documentTypeRepository.deleteAll();
        // Only delete languages created by this test, not the migrated data
        languageRepository.deleteById("en");
        languageRepository.deleteById("fr");
    }

    @Test
    @DisplayName("createDocument should persist all fields correctly")
    void testCreateDocument_persistsAllFields() throws IOException {
        // Given
        String documentName = "Test Certificate";
        LocalDate documentDate = DateTimeUtils.today();
        LocalDate expirationDate = DateTimeUtils.today().plusYears(1);
        LocalDate requestDate = DateTimeUtils.today().minusDays(5);
        String comment = "Test comment";
        byte[] fileContent = "Certificate content".getBytes();
        MultipartFile file = new MockMultipartFile("cert.pdf", "cert.pdf", "application/pdf", fileContent);

        // When
        RawMaterialDocumentResponse response = rawMaterialDocumentService.createDocument(rawMaterialId, documentName,
                documentTypeId, languageCode, documentDate, expirationDate, requestDate, comment, file);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isNotNull();
        assertThat(response.rawMaterialId()).isEqualTo(rawMaterialId);
        assertThat(response.documentCore().fileName()).isEqualTo("cert.pdf");
        assertThat(response.documentType().id()).isEqualTo(documentTypeId);
        assertThat(response.language().code()).isEqualTo(languageCode);
        assertThat(response.documentDate()).isEqualTo(documentDate);
        assertThat(response.documentExpirationDate()).isEqualTo(expirationDate);
        assertThat(response.documentRequestDate()).isEqualTo(requestDate);
        assertThat(response.comment()).isEqualTo(comment);
        assertThat(response.status()).isNotNull();

        // Verify audit fields (created during system operation without authenticated user)
        // System operations result in NULL audit columns - no tracking of system-created documents
        // Only real user modifications are tracked for audit trail
        assertThat(response.createdOn()).isNull();
        assertThat(response.createdBy()).isNull();
        assertThat(response.updatedOn()).isNull();
        assertThat(response.updatedBy()).isNull();
    }

    @Test
    @DisplayName("createDocument should calculate status as ACTIVE for far future expiration")
    void testCreateDocument_calculatesStatus_active() throws IOException {
        // Given
        LocalDate farFutureExpiration = DateTimeUtils.today().plusYears(5);
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());

        // When
        RawMaterialDocumentResponse response = rawMaterialDocumentService.createDocument(rawMaterialId, "Active Doc",
                documentTypeId, languageCode, null, farFutureExpiration, null, null, file);

        // Then
        assertThat(response.status()).isEqualTo(DocumentStatus.ACTIVE);
    }

    @Test
    @DisplayName("createDocument should calculate status as EXPIRING_SOON for near expiration")
    void testCreateDocument_calculatesStatus_expiringSoon() throws IOException {
        // Given
        // Use a fixed offset of 5 days (well within 30-day threshold with 25-day safety margin)
        // This avoids timing issues where test execution delays cause DateTimeUtils.today() to vary
        LocalDate today = DateTimeUtils.today();
        LocalDate nearExpiration = today.plusDays(5);
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());

        // When
        RawMaterialDocumentResponse response = rawMaterialDocumentService.createDocument(rawMaterialId,
                "Expiring Soon Doc", documentTypeId, languageCode, null, nearExpiration, null, null, file);

        // Then
        assertThat(response.status()).isEqualTo(DocumentStatus.EXPIRING_SOON);
    }

    @Test
    @DisplayName("createDocument should calculate status as EXPIRED for past expiration")
    void testCreateDocument_calculatesStatus_expired() throws IOException {
        // Given
        LocalDate pastExpiration = DateTimeUtils.today().minusDays(10);
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());

        // When
        RawMaterialDocumentResponse response = rawMaterialDocumentService.createDocument(rawMaterialId, "Expired Doc",
                documentTypeId, languageCode, null, pastExpiration, null, null, file);

        // Then
        assertThat(response.status()).isEqualTo(DocumentStatus.EXPIRED);
    }

    @Test
    @DisplayName("findById should return document by ID")
    void testFindById_returnsDocument() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());
        RawMaterialDocumentResponse created = rawMaterialDocumentService.createDocument(rawMaterialId,
                "Find By ID Test", documentTypeId, languageCode, null, null, null, null, file);

        // When
        RawMaterialDocumentResponse retrieved = rawMaterialDocumentService.findById(rawMaterialId, created.id());

        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.id()).isEqualTo(created.id());
        assertThat(retrieved.documentCore().fileName()).isEqualTo("test.txt");
    }

    @Test
    @DisplayName("findByRawMaterialId should return paginated results")
    void testFindByRawMaterialId_returnsPaginatedResults() throws IOException {
        // Given
        MultipartFile file1 = new MockMultipartFile("file1.txt", "file1.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("file2.txt", "file2.txt", "text/plain", "content2".getBytes());
        MultipartFile file3 = new MockMultipartFile("file3.txt", "file3.txt", "text/plain", "content3".getBytes());

        RawMaterialDocumentResponse doc1 = rawMaterialDocumentService.createDocument(rawMaterialId, "Doc 1",
                documentTypeId, languageCode, null, null, null, null, file1);
        RawMaterialDocumentResponse doc2 = rawMaterialDocumentService.createDocument(rawMaterialId, "Doc 2",
                documentTypeId, languageCode, null, null, null, null, file2);
        RawMaterialDocumentResponse doc3 = rawMaterialDocumentService.createDocument(rawMaterialId, "Doc 3",
                documentTypeId, languageCode, null, null, null, null, file3);

        Pageable pageable = PageRequest.of(0, 2);

        // When
        Page<RawMaterialDocumentResponse> page =
                rawMaterialDocumentService.findByRawMaterialId(rawMaterialId, pageable);

        // Then
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getSize()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(2);

        // Verify all documents have NULL audit fields
        // (all created during system operation without authenticated user)
        assertThat(doc1.createdBy()).isNull();
        assertThat(doc2.createdBy()).isNull();
        assertThat(doc3.createdBy()).isNull();
    }

    @Test
    @DisplayName("searchDocuments should filter by document type")
    void testSearchDocuments_filtersByDocumentType() throws IOException {
        // Given
        DocumentType anotherType = documentTypeRepository.save(
                DocumentType.builder().name("Another Type").code("OTHER").description("Another Document Type").build());

        MultipartFile file1 = new MockMultipartFile("cert.txt", "cert.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("other.txt", "other.txt", "text/plain", "content2".getBytes());

        rawMaterialDocumentService.createDocument(rawMaterialId, "Cert Doc", documentTypeId, languageCode, null, null,
                null, null, file1);
        rawMaterialDocumentService.createDocument(rawMaterialId, "Other Doc", anotherType.getId(), languageCode, null,
                null, null, null, file2);

        RawMaterialDocumentSearchCriteria criteria =
                new RawMaterialDocumentSearchCriteria(rawMaterialId, documentTypeId, null, null, null, null);

        // When
        Page<RawMaterialDocumentResponse> results =
                rawMaterialDocumentService.searchDocuments(criteria, PageRequest.of(0, 10));

        // Then
        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent().get(0).documentType().id()).isEqualTo(documentTypeId);
    }

    @Test
    @DisplayName("searchDocuments should filter by language")
    void testSearchDocuments_filtersByLanguage() throws IOException {
        // Given
        Language frenchLanguage =
                languageRepository.save(Language.builder().code("fr").name("French").nativeName("Français").build());

        MultipartFile file1 = new MockMultipartFile("en.txt", "en.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("fr.txt", "fr.txt", "text/plain", "content2".getBytes());

        rawMaterialDocumentService.createDocument(rawMaterialId, "English Doc", documentTypeId, "en", null, null, null,
                null, file1);
        rawMaterialDocumentService.createDocument(rawMaterialId, "French Doc", documentTypeId, "fr", null, null, null,
                null, file2);

        RawMaterialDocumentSearchCriteria criteria =
                new RawMaterialDocumentSearchCriteria(rawMaterialId, null, "en", null, null, null);

        // When
        Page<RawMaterialDocumentResponse> results =
                rawMaterialDocumentService.searchDocuments(criteria, PageRequest.of(0, 10));

        // Then
        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent().get(0).language().code()).isEqualTo("en");
    }

    @Test
    @DisplayName("searchDocuments should filter by status")
    void testSearchDocuments_filtersByStatus() throws IOException {
        // Given
        MultipartFile file1 = new MockMultipartFile("active.txt", "active.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("expired.txt", "expired.txt", "text/plain", "content2".getBytes());

        rawMaterialDocumentService.createDocument(rawMaterialId, "Active", documentTypeId, languageCode, null,
                DateTimeUtils.today().plusYears(1), null, null, file1);
        rawMaterialDocumentService.createDocument(rawMaterialId, "Expired", documentTypeId, languageCode, null,
                DateTimeUtils.today().minusDays(1), null, null, file2);

        RawMaterialDocumentSearchCriteria criteria =
                new RawMaterialDocumentSearchCriteria(rawMaterialId, null, null, DocumentStatus.EXPIRED, null, null);

        // When
        Page<RawMaterialDocumentResponse> results =
                rawMaterialDocumentService.searchDocuments(criteria, PageRequest.of(0, 10));

        // Then
        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent().get(0).status()).isEqualTo(DocumentStatus.EXPIRED);
    }

    @Test
    @DisplayName("searchDocuments should filter by expiration date range")
    void testSearchDocuments_filtersByExpirationDates() throws IOException {
        // Given
        MultipartFile file1 = new MockMultipartFile("soon.txt", "soon.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("later.txt", "later.txt", "text/plain", "content2".getBytes());

        LocalDate soonExpiration = DateTimeUtils.today().plusDays(10);
        LocalDate laterExpiration = DateTimeUtils.today().plusDays(100);

        rawMaterialDocumentService.createDocument(rawMaterialId, "Soon", documentTypeId, languageCode, null,
                soonExpiration, null, null, file1);
        rawMaterialDocumentService.createDocument(rawMaterialId, "Later", documentTypeId, languageCode, null,
                laterExpiration, null, null, file2);

        RawMaterialDocumentSearchCriteria criteria = new RawMaterialDocumentSearchCriteria(rawMaterialId, null, null,
                null, DateTimeUtils.today().plusDays(50), null);

        // When
        Page<RawMaterialDocumentResponse> results =
                rawMaterialDocumentService.searchDocuments(criteria, PageRequest.of(0, 10));

        // Then
        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent().get(0).documentExpirationDate()).isEqualTo(soonExpiration);
    }

    @Test
    @DisplayName("updateDocument should recalculate status when expiration date changes")
    void testUpdateDocument_recalculatesStatus() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());
        RawMaterialDocumentResponse created = rawMaterialDocumentService.createDocument(rawMaterialId, "Update Test",
                documentTypeId, languageCode, null, DateTimeUtils.today().plusYears(1), null, null, file);

        assertThat(created.status()).isEqualTo(DocumentStatus.ACTIVE);

        // Capture initial audit info (system-created document has NULL audit fields)
        String initialUpdatedBy = created.updatedBy();
        ZonedDateTime initialUpdatedOn = created.updatedOn();
        assertThat(initialUpdatedBy).isNull();
        assertThat(initialUpdatedOn).isNull();

        // When - Update expiration to past date (via service = SYSTEM user context)
        UpdateRawMaterialDocumentRequest updateRequest = new UpdateRawMaterialDocumentRequest(Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(DateTimeUtils.today().minusDays(1)),
                Optional.empty(), Optional.empty(), Optional.empty());

        RawMaterialDocumentResponse updated =
                rawMaterialDocumentService.updateDocument(rawMaterialId, created.id(), updateRequest);

        // Then
        assertThat(updated.status()).isEqualTo(DocumentStatus.EXPIRED);

        // Note: System operations do NOT update audit columns - they remain NULL
        // This preserves the audit trail showing only real user modifications
        assertThat(updated.updatedBy()).isNull();
    }

    @Test
    @DisplayName("deleteDocument should remove document and file")
    void testDeleteDocument_removesDocumentAndFile() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("delete.txt", "delete.txt", "text/plain", "content".getBytes());
        RawMaterialDocumentResponse created = rawMaterialDocumentService.createDocument(rawMaterialId, "Delete Test",
                documentTypeId, languageCode, null, null, null, null, file);

        // When
        rawMaterialDocumentService.deleteDocument(rawMaterialId, created.id());

        // Then
        assertThat(rawMaterialDocumentRepository.findById(created.id())).isEmpty();
    }
}
