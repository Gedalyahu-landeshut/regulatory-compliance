package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.document.StorageType;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceDocument;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceDocumentResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for SubstanceDocumentMapper.
 *
 * <p>
 * Tests the conversion between SubstanceDocument entities and SubstanceDocumentResponse DTOs.
 *
 * @since 1.0
 */
@DisplayName("SubstanceDocumentMapper Tests")
class SubstanceDocumentMapperTest {

    private UUID substanceId = UUID.randomUUID();
    private UUID documentId = UUID.randomUUID();

    private DocumentCore createTestDocumentCore() {
        DocumentCore doc = DocumentCore.builder().id(UUID.randomUUID()).name("Test Document")
                .fileName("test-document.pdf").fileSize(1024L).mimeType("application/pdf")
                .storageType(StorageType.LOCAL_FS).storageKey("/documents/test").build();
        doc.setCreatedBy("testuser");
        doc.setModifiedBy("modifyuser");
        doc.setCreatedDate(ZonedDateTime.now());
        doc.setModifiedDate(ZonedDateTime.now());
        return doc;
    }

    private SubstanceDocument createTestSubstanceDocument() {
        SubstanceDocument doc = new SubstanceDocument();
        doc.setId(documentId);
        doc.setSubstanceId(substanceId);
        doc.setComment("Test comment");
        doc.setDocumentCore(createTestDocumentCore());
        return doc;
    }

    @Test
    @DisplayName("toResponse converts SubstanceDocument entity to SubstanceDocumentResponse")
    void toResponse_convertsEntity_toResponse() {
        // Given
        SubstanceDocument entity = createTestSubstanceDocument();

        // When
        SubstanceDocumentResponse response = SubstanceDocumentMapper.toResponse(entity);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(documentId);
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.documentName()).isEqualTo("Test Document");
        assertThat(response.comment()).isEqualTo("Test comment");
        assertThat(response.fileName()).isEqualTo("test-document.pdf");
        assertThat(response.fileSize()).isEqualTo(1024L);
        assertThat(response.mimeType()).isEqualTo("application/pdf");
        assertThat(response.createdBy()).isEqualTo("testuser");
        assertThat(response.modifiedBy()).isEqualTo("modifyuser");
    }

    @Test
    @DisplayName("toResponse returns null when entity is null")
    void toResponse_returnsNull_when_entityIsNull() {
        // When
        SubstanceDocumentResponse response = SubstanceDocumentMapper.toResponse(null);

        // Then
        assertThat(response).isNull();
    }

    @Test
    @DisplayName("toResponseList converts list of entities to list of responses")
    void toResponseList_convertsListOfEntities_toListOfResponses() {
        // Given
        SubstanceDocument entity1 = createTestSubstanceDocument();
        SubstanceDocument entity2 = createTestSubstanceDocument();
        entity2.setId(UUID.randomUUID());
        List<SubstanceDocument> entities = List.of(entity1, entity2);

        // When
        List<SubstanceDocumentResponse> responses = SubstanceDocumentMapper.toResponseList(entities);

        // Then
        assertThat(responses).isNotNull();
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).id()).isEqualTo(entity1.getId());
        assertThat(responses.get(1).id()).isEqualTo(entity2.getId());
    }

    @Test
    @DisplayName("toResponseList returns empty list when entities list is null")
    void toResponseList_returnsEmptyList_when_entitiesListIsNull() {
        // When
        List<SubstanceDocumentResponse> responses = SubstanceDocumentMapper.toResponseList(null);

        // Then
        assertThat(responses).isNotNull();
        assertThat(responses).isEmpty();
    }

    @Test
    @DisplayName("toResponseList returns empty list when entities list is empty")
    void toResponseList_returnsEmptyList_when_entitiesListIsEmpty() {
        // When
        List<SubstanceDocumentResponse> responses = SubstanceDocumentMapper.toResponseList(List.of());

        // Then
        assertThat(responses).isNotNull();
        assertThat(responses).isEmpty();
    }

    @Test
    @DisplayName("toResponse includes audit dates when present")
    void toResponse_includesAuditDates_when_present() {
        // Given
        SubstanceDocument entity = createTestSubstanceDocument();
        ZonedDateTime createdDate = ZonedDateTime.now();
        ZonedDateTime modifiedDate = ZonedDateTime.now().plusDays(1);
        entity.getDocumentCore().setCreatedDate(createdDate);
        entity.getDocumentCore().setModifiedDate(modifiedDate);

        // When
        SubstanceDocumentResponse response = SubstanceDocumentMapper.toResponse(entity);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.createdDate()).isEqualTo(createdDate);
        assertThat(response.modifiedDate()).isEqualTo(modifiedDate);
    }

    @Test
    @DisplayName("toResponse handles null document core fields gracefully")
    void toResponse_handlesNullDocumentCoreFields_gracefully() {
        // Given
        SubstanceDocument entity = createTestSubstanceDocument();
        DocumentCore core = entity.getDocumentCore();
        core.setCreatedBy(null);
        core.setModifiedBy(null);

        // When
        SubstanceDocumentResponse response = SubstanceDocumentMapper.toResponse(entity);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.createdBy()).isNull();
        assertThat(response.modifiedBy()).isNull();
    }
}
