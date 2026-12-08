package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.RegulatoryNote;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.RegulatoryNoteResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for RegulatoryNoteMapper.
 *
 * <p>
 * Tests the conversion between RegulatoryNote entities and RegulatoryNoteResponse DTOs.
 *
 * @since 1.0
 */
@DisplayName("RegulatoryNoteMapper Tests")
class RegulatoryNoteMapperTest {

    private UUID substanceId = UUID.randomUUID();
    private UUID noteId = UUID.randomUUID();

    private Substance createTestSubstance() {
        return Substance.builder().id(substanceId).build();
    }

    private RegulatoryNote createTestNote() {
        return RegulatoryNote.builder().id(noteId).substance(createTestSubstance())
                .content("Test regulatory note content").build();
    }

    @Test
    @DisplayName("toResponse converts RegulatoryNote entity to RegulatoryNoteResponse")
    void toResponse_convertsEntity_toResponse() {
        // Given
        RegulatoryNote entity = createTestNote();
        entity.setCreatedBy("testuser");
        entity.setModifiedBy("modifyuser");

        // When
        RegulatoryNoteResponse response = RegulatoryNoteMapper.toResponse(entity);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(noteId.toString());
        assertThat(response.getSubstanceId()).isEqualTo(substanceId.toString());
        assertThat(response.getContent()).isEqualTo("Test regulatory note content");
        assertThat(response.getCreatedBy()).isEqualTo("testuser");
        assertThat(response.getModifiedBy()).isEqualTo("modifyuser");
    }

    @Test
    @DisplayName("toResponse returns null when entity is null")
    void toResponse_returnsNull_when_entityIsNull() {
        // When
        RegulatoryNoteResponse response = RegulatoryNoteMapper.toResponse(null);

        // Then
        assertThat(response).isNull();
    }

    @Test
    @DisplayName("toResponse includes audit dates when present")
    void toResponse_includesAuditDates_when_present() {
        // Given
        RegulatoryNote entity = createTestNote();
        ZonedDateTime now = ZonedDateTime.now();
        entity.setCreatedDate(now);
        entity.setModifiedDate(now.plusDays(1));

        // When
        RegulatoryNoteResponse response = RegulatoryNoteMapper.toResponse(entity);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getCreatedDate()).isNotNull();
        assertThat(response.getModifiedDate()).isNotNull();
    }

    @Test
    @DisplayName("toResponse handles empty content correctly")
    void toResponse_handlesEmptyContent_correctly() {
        // Given
        RegulatoryNote entity = createTestNote();
        entity.setContent("");

        // When
        RegulatoryNoteResponse response = RegulatoryNoteMapper.toResponse(entity);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEmpty();
    }
}
