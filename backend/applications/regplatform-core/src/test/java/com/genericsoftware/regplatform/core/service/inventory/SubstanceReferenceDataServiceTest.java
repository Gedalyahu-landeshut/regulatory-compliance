package com.genericsoftware.regplatform.core.service.inventory;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.CreateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.SubstanceApplicationAndUseResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.substance.UpdateSubstanceApplicationAndUseRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import com.genericsoftware.regplatform.core.service.referencedata.SubstanceReferenceDataService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceReferenceDataService Unit Tests")
class SubstanceReferenceDataServiceTest {

    @Mock
    private SubstanceApplicationAndUseRepository substanceApplicationAndUseRepository;

    @Mock
    private SubstanceRestrictionRepository substanceRestrictionRepository;

    @InjectMocks
    private SubstanceReferenceDataService service;

    private SubstanceApplicationAndUse testSubstanceApplicationAndUse;

    @BeforeEach
    void setUp() {
        testSubstanceApplicationAndUse = SubstanceApplicationAndUse.builder().id(UUID.randomUUID()).name("Lips")
                .category(SubstanceApplicationAndUseCategory.TARGET_AREA).description("Products applied to lips")
                .build();
    }

    @Test
    @DisplayName("GetRestrictionTypes returns all enum values")
    void getRestrictionTypes_returnsAllEnumValues() {
        // When
        List<String> response = service.getRestrictionTypes();

        // Then
        assertThat(response).isNotNull();
        assertThat(response).hasSize(11);
        assertThat(response).contains("LISTED", "UNLISTED", "REGULATED", "FORBIDDEN", "AUTHORIZED", "IN_PROGRESS",
                "CONTACT_MANUFACTURER", "NON_REGISTERED", "UNDER_DISCUSSION", "RECOMMENDED", "WAITING");
    }

    @Test
    @DisplayName("GetApplications returns all substanceApplicationsAndUses when no filters")
    void getApplications_returnsAllApplications_AndUses_when_noFilters() {
        // Given
        when(substanceApplicationAndUseRepository.findAll()).thenReturn(List.of(testSubstanceApplicationAndUse));

        // When
        List<SubstanceApplicationAndUseResponse> response = service.getSubstanceApplicationsAndUses(Optional.empty(), Optional.empty());

        // Then
        assertThat(response).isNotNull();
        assertThat(response).hasSize(1);
        assertThat(response.get(0).name()).isEqualTo("Lips");
        verify(substanceApplicationAndUseRepository).findAll();
    }

    @Test
    @DisplayName("GetApplications returns filtered by category")
    void getApplications_AndUses_returnsFilteredByCategory_when_categoryProvided() {
        // Given
        when(substanceApplicationAndUseRepository.findByCategory(SubstanceApplicationAndUseCategory.TARGET_AREA)).thenReturn(List.of(testSubstanceApplicationAndUse));

        // When
        List<SubstanceApplicationAndUseResponse> response =
                service.getSubstanceApplicationsAndUses(Optional.empty(), Optional.of(SubstanceApplicationAndUseCategory.TARGET_AREA));

        // Then
        assertThat(response).isNotNull();
        assertThat(response).hasSize(1);
        assertThat(response.get(0).category()).isEqualTo(SubstanceApplicationAndUseCategory.TARGET_AREA);
        verify(substanceApplicationAndUseRepository).findByCategory(SubstanceApplicationAndUseCategory.TARGET_AREA);
    }

    @Test
    @DisplayName("GetApplications returns filtered by search")
    void getApplications_AndUses_returnsFilteredBySearch_when_searchProvided() {
        // Given
        when(substanceApplicationAndUseRepository.findByNameContainingIgnoreCase("Lip")).thenReturn(List.of(testSubstanceApplicationAndUse));

        // When
        List<SubstanceApplicationAndUseResponse> response = service.getSubstanceApplicationsAndUses(Optional.of("Lip"), Optional.empty());

        // Then
        assertThat(response).isNotNull();
        assertThat(response).hasSize(1);
        assertThat(response.get(0).name()).contains("Lip");
        verify(substanceApplicationAndUseRepository).findByNameContainingIgnoreCase("Lip");
    }

    @Test
    @DisplayName("GetApplications returns filtered by both category and search")
    void getApplications_AndUses_returnsFilteredByBoth_when_bothProvided() {
        // Given
        when(substanceApplicationAndUseRepository.findByCategoryAndNameContainingIgnoreCase(SubstanceApplicationAndUseCategory.TARGET_AREA, "Lip"))
                .thenReturn(List.of(testSubstanceApplicationAndUse));

        // When
        List<SubstanceApplicationAndUseResponse> response =
                service.getSubstanceApplicationsAndUses(Optional.of("Lip"), Optional.of(SubstanceApplicationAndUseCategory.TARGET_AREA));

        // Then
        assertThat(response).isNotNull();
        assertThat(response).hasSize(1);
        verify(substanceApplicationAndUseRepository).findByCategoryAndNameContainingIgnoreCase(SubstanceApplicationAndUseCategory.TARGET_AREA, "Lip");
    }

    // =====================================
    // SubstanceApplicationAndUse CRUD Tests
    // =====================================

    @Test
    @DisplayName("CreateSubstanceApplicationAndUse saves application when name not exists")
    void createSubstanceApplicationAndUse_savesApplication_when_nameNotExists() {
        // Given
        CreateSubstanceApplicationAndUseRequest request = new CreateSubstanceApplicationAndUseRequest("Body",
                SubstanceApplicationAndUseCategory.TARGET_AREA, "Body products");
        when(substanceApplicationAndUseRepository.existsByName("Body")).thenReturn(false);
        when(substanceApplicationAndUseRepository.save(any(SubstanceApplicationAndUse.class)))
                .thenReturn(testSubstanceApplicationAndUse);

        // When
        SubstanceApplicationAndUseResponse response = service.createSubstanceApplicationAndUse(request);

        // Then
        assertThat(response).isNotNull();
        verify(substanceApplicationAndUseRepository).existsByName("Body");
        verify(substanceApplicationAndUseRepository).save(any(SubstanceApplicationAndUse.class));
    }

    @Test
    @DisplayName("CreateSubstanceApplicationAndUse throws DuplicateResourceException when name exists")
    void createSubstanceApplicationAndUse_throwsDuplicateException_when_nameExists() {
        // Given
        CreateSubstanceApplicationAndUseRequest request = new CreateSubstanceApplicationAndUseRequest("Lips",
                SubstanceApplicationAndUseCategory.TARGET_AREA, "Lip products");
        when(substanceApplicationAndUseRepository.existsByName("Lips")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.createSubstanceApplicationAndUse(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.application.duplicate.name");

        verify(substanceApplicationAndUseRepository).existsByName("Lips");
        verify(substanceApplicationAndUseRepository, never()).save(any());
    }

    @Test
    @DisplayName("FindSubstanceApplicationAndUseById returns application when found")
    void findSubstanceApplicationAndUseById_returnsApplication_when_found() {
        // Given
        UUID id = testSubstanceApplicationAndUse.getId();
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.of(testSubstanceApplicationAndUse));

        // When
        SubstanceApplicationAndUseResponse response = service.findSubstanceApplicationAndUseById(id);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(id);
        verify(substanceApplicationAndUseRepository).findById(id);
    }

    @Test
    @DisplayName("FindSubstanceApplicationAndUseById throws ResourceNotFoundException when not found")
    void findSubstanceApplicationAndUseById_throwsNotFoundException_when_notFound() {
        // Given
        UUID id = UUID.randomUUID();
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findSubstanceApplicationAndUseById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.application.not.found.by.id");

        verify(substanceApplicationAndUseRepository).findById(id);
    }

    @Test
    @DisplayName("FindSubstanceApplicationAndUseByName returns application when found")
    void findSubstanceApplicationAndUseByName_returnsApplication_when_found() {
        // Given
        when(substanceApplicationAndUseRepository.findByName("Lips")).thenReturn(Optional.of(testSubstanceApplicationAndUse));

        // When
        SubstanceApplicationAndUseResponse response = service.findSubstanceApplicationAndUseByName("Lips");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Lips");
        verify(substanceApplicationAndUseRepository).findByName("Lips");
    }

    @Test
    @DisplayName("FindSubstanceApplicationAndUseByName throws ResourceNotFoundException when not found")
    void findSubstanceApplicationAndUseByName_throwsNotFoundException_when_notFound() {
        // Given
        when(substanceApplicationAndUseRepository.findByName("Unknown")).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findSubstanceApplicationAndUseByName("Unknown"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.application.not.found.by.name");

        verify(substanceApplicationAndUseRepository).findByName("Unknown");
    }

    @Test
    @DisplayName("UpdateSubstanceApplicationAndUse updates application when found and name not duplicate")
    void updateSubstanceApplicationAndUse_updatesApplication_when_foundAndNameNotDuplicate() {
        // Given
        UUID id = testSubstanceApplicationAndUse.getId();
        UpdateSubstanceApplicationAndUseRequest request = new UpdateSubstanceApplicationAndUseRequest(
                Optional.of("Lips Updated"), Optional.of(SubstanceApplicationAndUseCategory.TARGET_AREA),
                Optional.of("Updated description"), Optional.empty());
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.of(testSubstanceApplicationAndUse));
        when(substanceApplicationAndUseRepository.existsByNameAndIdNot("Lips Updated", id)).thenReturn(false);
        when(substanceApplicationAndUseRepository.save(any(SubstanceApplicationAndUse.class)))
                .thenReturn(testSubstanceApplicationAndUse);

        // When
        SubstanceApplicationAndUseResponse response = service.updateSubstanceApplicationAndUse(id, request);

        // Then
        assertThat(response).isNotNull();
        verify(substanceApplicationAndUseRepository).findById(id);
        verify(substanceApplicationAndUseRepository).existsByNameAndIdNot("Lips Updated", id);
        verify(substanceApplicationAndUseRepository).save(any(SubstanceApplicationAndUse.class));
    }

    @Test
    @DisplayName("UpdateSubstanceApplicationAndUse throws DuplicateResourceException when name exists")
    void updateSubstanceApplicationAndUse_throwsDuplicateException_when_nameExists() {
        // Given
        UUID id = testSubstanceApplicationAndUse.getId();
        UpdateSubstanceApplicationAndUseRequest request = new UpdateSubstanceApplicationAndUseRequest(
                Optional.of("Body"), Optional.empty(), Optional.empty(), Optional.empty());
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.of(testSubstanceApplicationAndUse));
        when(substanceApplicationAndUseRepository.existsByNameAndIdNot("Body", id)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.updateSubstanceApplicationAndUse(id, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.application.duplicate.name");

        verify(substanceApplicationAndUseRepository).findById(id);
        verify(substanceApplicationAndUseRepository).existsByNameAndIdNot("Body", id);
        verify(substanceApplicationAndUseRepository, never()).save(any());
    }

    @Test
    @DisplayName("UpdateSubstanceApplicationAndUse throws ResourceNotFoundException when application not found")
    void updateSubstanceApplicationAndUse_throwsNotFoundException_when_applicationNotFound() {
        // Given
        UUID id = UUID.randomUUID();
        UpdateSubstanceApplicationAndUseRequest request = new UpdateSubstanceApplicationAndUseRequest(
                Optional.of("Updated Name"), Optional.empty(), Optional.empty(), Optional.empty());
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.updateSubstanceApplicationAndUse(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.application.not.found.by.id");

        verify(substanceApplicationAndUseRepository).findById(id);
        verify(substanceApplicationAndUseRepository, never()).save(any());
    }

    @Test
    @DisplayName("DeleteSubstanceApplicationAndUse deletes application when not in use")
    void deleteSubstanceApplicationAndUse_deletesApplication_when_notInUse() {
        // Given
        UUID id = testSubstanceApplicationAndUse.getId();
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.of(testSubstanceApplicationAndUse));
        when(substanceRestrictionRepository.existsBySubstanceApplicationsAndUsesId(id)).thenReturn(false);

        // When
        service.deleteSubstanceApplicationAndUse(id);

        // Then
        verify(substanceApplicationAndUseRepository).findById(id);
        verify(substanceRestrictionRepository).existsBySubstanceApplicationsAndUsesId(id);
        verify(substanceApplicationAndUseRepository).deleteById(id);
    }

    @Test
    @DisplayName("DeleteSubstanceApplicationAndUse throws BusinessRuleException when application in use")
    void deleteSubstanceApplicationAndUse_throwsBusinessRuleException_when_applicationInUse() {
        // Given
        UUID id = testSubstanceApplicationAndUse.getId();
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.of(testSubstanceApplicationAndUse));
        when(substanceRestrictionRepository.existsBySubstanceApplicationsAndUsesId(id)).thenReturn(true);
        when(substanceRestrictionRepository.countBySubstanceApplicationsAndUsesId(id)).thenReturn(3L);

        // When/Then
        assertThatThrownBy(() -> service.deleteSubstanceApplicationAndUse(id)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.application.in.use.cannot.delete");

        verify(substanceApplicationAndUseRepository).findById(id);
        verify(substanceRestrictionRepository).existsBySubstanceApplicationsAndUsesId(id);
        verify(substanceRestrictionRepository).countBySubstanceApplicationsAndUsesId(id);
        verify(substanceApplicationAndUseRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("DeleteSubstanceApplicationAndUse throws ResourceNotFoundException when application not found")
    void deleteSubstanceApplicationAndUse_throwsNotFoundException_when_applicationNotFound() {
        // Given
        UUID id = UUID.randomUUID();
        when(substanceApplicationAndUseRepository.findById(id)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.deleteSubstanceApplicationAndUse(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.application.not.found.by.id");

        verify(substanceApplicationAndUseRepository).findById(id);
        verify(substanceApplicationAndUseRepository, never()).deleteById(any());
    }
}
