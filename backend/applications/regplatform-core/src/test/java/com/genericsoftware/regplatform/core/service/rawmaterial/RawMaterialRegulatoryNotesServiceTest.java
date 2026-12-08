package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialRegulatoryNotes;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialRegulatoryNotesRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialRegulatoryNotesResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialRegulatoryNotesRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.RawMaterialRegulatoryNotesRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RawMaterialRegulatoryNotesService.
 *
 * @since 5.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialRegulatoryNotesService Unit Tests")
class RawMaterialRegulatoryNotesServiceTest {

    @Mock
    private RawMaterialRegulatoryNotesRepository repository;

    @Mock
    private RawMaterialRepository rawmaterialRepository;

    @InjectMocks
    private RawMaterialRegulatoryNotesService service;

    private UUID testRawmaterialId;
    private UUID testNotesId;
    private RawMaterial testRawmaterial;
    private RawMaterialRegulatoryNotes testEntity;
    private CreateRawMaterialRegulatoryNotesRequest createRequest;

    @BeforeEach
    void setUp() {
        testRawmaterialId = UUID.randomUUID();
        testNotesId = UUID.randomUUID();

        testRawmaterial = RawMaterial.builder().id(testRawmaterialId).commercialName("Test Material").build();

        testEntity = RawMaterialRegulatoryNotes.builder().rawmaterial(testRawmaterial)
                .notes("Special handling required").build();
        testEntity.setId(testNotesId);
        testEntity.setCreatedDate(ZonedDateTime.now(ZoneOffset.UTC));
        testEntity.setCreatedBy("admin");
        testEntity.setModifiedDate(ZonedDateTime.now(ZoneOffset.UTC));
        testEntity.setModifiedBy("admin");

        createRequest = new CreateRawMaterialRegulatoryNotesRequest(testRawmaterialId, "Special handling required");
    }

    @Test
    @DisplayName("create saves new regulatory notes successfully")
    void create_savesNotes_when_notExistForRawmaterial() {
        // Given
        when(rawmaterialRepository.findById(testRawmaterialId)).thenReturn(Optional.of(testRawmaterial));
        when(repository.existsByRawmaterial(testRawmaterial)).thenReturn(false);
        when(repository.save(any(RawMaterialRegulatoryNotes.class))).thenReturn(testEntity);

        // When
        RawMaterialRegulatoryNotesResponse response = service.create(createRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testNotesId);
        assertThat(response.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(response.notes()).isEqualTo("Special handling required");
        assertThat(response.createdBy()).isEqualTo("admin");

        verify(rawmaterialRepository).findById(testRawmaterialId);
        verify(repository).existsByRawmaterial(testRawmaterial);
        verify(repository).save(any(RawMaterialRegulatoryNotes.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when notes already exist")
    void create_throwsDuplicate_when_notesExistForRawmaterial() {
        // Given
        when(rawmaterialRepository.findById(testRawmaterialId)).thenReturn(Optional.of(testRawmaterial));
        when(repository.existsByRawmaterial(testRawmaterial)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.create(createRequest))
                .isInstanceOf(DuplicateResourceException.class);

        verify(rawmaterialRepository).findById(testRawmaterialId);
        verify(repository).existsByRawmaterial(testRawmaterial);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("getById returns notes when found")
    void getById_returnsNotes_when_notesExists() {
        // Given
        when(repository.findById(testNotesId)).thenReturn(Optional.of(testEntity));

        // When
        RawMaterialRegulatoryNotesResponse response = service.getById(testNotesId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testNotesId);
        assertThat(response.notes()).isEqualTo("Special handling required");

        verify(repository).findById(testNotesId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when notes not found")
    void getById_throwsNotFound_when_notesDoesNotExist() {
        // Given
        when(repository.findById(testNotesId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.getById(testNotesId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).findById(testNotesId);
    }

    @Test
    @DisplayName("getByRawmaterial returns notes when found")
    void getByRawmaterial_returnsNotes_when_notesExists() {
        // Given
        when(rawmaterialRepository.findById(testRawmaterialId)).thenReturn(Optional.of(testRawmaterial));
        when(repository.findByRawmaterial(testRawmaterial))
                .thenReturn(Optional.of(testEntity));

        // When
        RawMaterialRegulatoryNotesResponse response = service.getByRawmaterial(testRawmaterialId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.notes()).isEqualTo("Special handling required");

        verify(rawmaterialRepository).findById(testRawmaterialId);
        verify(repository).findByRawmaterial(testRawmaterial);
    }

    @Test
    @DisplayName("getByRawmaterial throws ResourceNotFoundException when notes not found")
    void getByRawmaterial_throwsNotFound_when_notesDoesNotExist() {
        // Given
        when(rawmaterialRepository.findById(testRawmaterialId)).thenReturn(Optional.of(testRawmaterial));
        when(repository.findByRawmaterial(testRawmaterial))
                .thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.getByRawmaterial(testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(rawmaterialRepository).findById(testRawmaterialId);
        verify(repository).findByRawmaterial(testRawmaterial);
    }

    @Test
    @DisplayName("update updates notes successfully")
    void update_updatesNotes_when_notesExists() {
        // Given
        UpdateRawMaterialRegulatoryNotesRequest updateRequest =
                new UpdateRawMaterialRegulatoryNotesRequest("Updated notes");

        when(repository.findById(testNotesId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(RawMaterialRegulatoryNotes.class))).thenReturn(testEntity);

        // When
        RawMaterialRegulatoryNotesResponse response = service.update(testNotesId, updateRequest);

        // Then
        assertThat(response).isNotNull();
        verify(repository).findById(testNotesId);
        verify(repository).save(any(RawMaterialRegulatoryNotes.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when notes not found")
    void update_throwsNotFound_when_notesDoesNotExist() {
        // Given
        UpdateRawMaterialRegulatoryNotesRequest updateRequest =
                new UpdateRawMaterialRegulatoryNotesRequest("Updated notes");

        when(repository.findById(testNotesId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.update(testNotesId, updateRequest))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).findById(testNotesId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("deleteById deletes notes successfully")
    void deleteById_deletesNotes_when_notesExists() {
        // Given
        when(repository.existsById(testNotesId)).thenReturn(true);

        // When
        service.deleteById(testNotesId);

        // Then
        verify(repository).existsById(testNotesId);
        verify(repository).deleteById(testNotesId);
    }

    @Test
    @DisplayName("deleteById throws ResourceNotFoundException when notes not found")
    void deleteById_throwsNotFound_when_notesDoesNotExist() {
        // Given
        when(repository.existsById(testNotesId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.deleteById(testNotesId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).existsById(testNotesId);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteByRawmaterial deletes notes successfully")
    void deleteByRawmaterial_deletesNotes() {
        // Given
        when(rawmaterialRepository.findById(testRawmaterialId)).thenReturn(Optional.of(testRawmaterial));

        // When
        service.deleteByRawmaterial(testRawmaterialId);

        // Then
        verify(rawmaterialRepository).findById(testRawmaterialId);
        verify(repository).deleteByRawmaterial(testRawmaterial);
    }
}
