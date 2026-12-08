package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.CreateRestrictionListRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.RestrictionListResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.UpdateRestrictionListRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.RestrictionListRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImpurityReferenceDataService Unit Tests")
class ImpurityReferenceDataServiceTest {

    @Mock
    private RestrictionListRepository restrictionListRepository;

    @Mock
    private ImpurityRestrictionRepository impurityRestrictionRepository;

    @InjectMocks
    private ImpurityReferenceDataService impurityReferenceDataService;

    @Test
    @DisplayName("Should find all restriction lists with pagination")
    void findAllRestrictionLists_returnsPageOfRestrictionLists_when_called() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<RestrictionList> restrictionLists =
                List.of(RestrictionList.builder().id(id1).name("IFRA 50th Amendment").build(),
                        RestrictionList.builder().id(id2).name("CMR Category 1B").build());
        Page<RestrictionList> page = new PageImpl<>(restrictionLists, pageable, restrictionLists.size());

        when(restrictionListRepository.findAll(pageable)).thenReturn(page);

        // When
        Page<RestrictionListResponse> response = impurityReferenceDataService.findAllRestrictionLists(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(2);
        assertThat(response.getContent().get(0).name()).isEqualTo("IFRA 50th Amendment");
        assertThat(response.getContent().get(1).name()).isEqualTo("CMR Category 1B");
        verify(restrictionListRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should find restriction list by ID successfully")
    void findRestrictionListById_returnsRestrictionListResponse_when_restrictionListExists() {
        // Given
        UUID id = UUID.randomUUID();
        RestrictionList restrictionList = RestrictionList.builder().id(id).name("IFRA 50th Amendment")
                .description("IFRA Standards 50th Amendment").build();

        when(restrictionListRepository.findById(id)).thenReturn(Optional.of(restrictionList));

        // When
        RestrictionListResponse response = impurityReferenceDataService.findRestrictionListById(id);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(id);
        assertThat(response.name()).isEqualTo("IFRA 50th Amendment");
        verify(restrictionListRepository).findById(id);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restriction list not found by ID")
    void findRestrictionListById_throwsResourceNotFoundException_when_restrictionListNotFound() {
        // Given
        UUID id = UUID.randomUUID();
        when(restrictionListRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityReferenceDataService.findRestrictionListById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.restriction.list.not.found.by.id");

        verify(restrictionListRepository).findById(id);
    }

    @Test
    @DisplayName("Should find restriction list by name successfully")
    void findRestrictionListByName_returnsRestrictionListResponse_when_restrictionListExists() {
        // Given
        String name = "IFRA 50th Amendment";
        UUID id = UUID.randomUUID();
        RestrictionList restrictionList =
                RestrictionList.builder().id(id).name(name).description("IFRA Standards 50th Amendment").build();

        when(restrictionListRepository.findByName(name)).thenReturn(Optional.of(restrictionList));

        // When
        RestrictionListResponse response = impurityReferenceDataService.findRestrictionListByName(name);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(id);
        assertThat(response.name()).isEqualTo(name);
        verify(restrictionListRepository).findByName(name);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restriction list not found by name")
    void findRestrictionListByName_throwsResourceNotFoundException_when_restrictionListNotFound() {
        // Given
        String name = "Invalid Name";
        when(restrictionListRepository.findByName(name)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityReferenceDataService.findRestrictionListByName(name))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.restriction.list.not.found.by.name");

        verify(restrictionListRepository).findByName(name);
    }

    @Test
    @DisplayName("Should create restriction list successfully")
    void createRestrictionList_returnsRestrictionListResponse_when_validRequest() {
        // Given
        CreateRestrictionListRequest request =
                new CreateRestrictionListRequest("New Restriction List", "Description of new list");

        UUID generatedId = UUID.randomUUID();
        RestrictionList restrictionList = RestrictionList.builder().id(generatedId).name(request.name())
                .description(request.description()).build();

        when(restrictionListRepository.existsByName(request.name())).thenReturn(false);
        when(restrictionListRepository.save(any(RestrictionList.class))).thenReturn(restrictionList);

        // When
        RestrictionListResponse response = impurityReferenceDataService.createRestrictionList(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(generatedId);
        assertThat(response.name()).isEqualTo("New Restriction List");
        verify(restrictionListRepository).existsByName(request.name());
        verify(restrictionListRepository).save(any(RestrictionList.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when creating duplicate restriction list")
    void createRestrictionList_throwsDuplicateResourceException_when_nameExists() {
        // Given
        CreateRestrictionListRequest request = new CreateRestrictionListRequest("IFRA 50th Amendment", "Description");

        when(restrictionListRepository.existsByName(request.name())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> impurityReferenceDataService.createRestrictionList(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.restriction.list.name");

        verify(restrictionListRepository).existsByName(request.name());
        verify(restrictionListRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update restriction list successfully")
    void updateRestrictionList_returnsUpdatedRestrictionListResponse_when_validRequest() {
        // Given
        UUID id = UUID.randomUUID();
        RestrictionList existingRestrictionList =
                RestrictionList.builder().id(id).name("IFRA 50th Amendment").description("Old description").build();

        UpdateRestrictionListRequest request = new UpdateRestrictionListRequest(
                Optional.of("IFRA 50th Amendment (Updated)"), Optional.of("Updated description"), Optional.empty());

        when(restrictionListRepository.findById(id)).thenReturn(Optional.of(existingRestrictionList));
        when(restrictionListRepository.existsByNameAndIdNot(request.name().get(), id)).thenReturn(false);
        when(restrictionListRepository.save(any(RestrictionList.class))).thenReturn(existingRestrictionList);

        // When
        RestrictionListResponse response = impurityReferenceDataService.updateRestrictionList(id, request);

        // Then
        assertThat(response).isNotNull();
        verify(restrictionListRepository).findById(id);
        verify(restrictionListRepository).existsByNameAndIdNot(request.name().get(), id);
        verify(restrictionListRepository).save(any(RestrictionList.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent restriction list")
    void updateRestrictionList_throwsResourceNotFoundException_when_restrictionListNotFound() {
        // Given
        UUID id = UUID.randomUUID();
        UpdateRestrictionListRequest request =
                new UpdateRestrictionListRequest(Optional.of("Updated Name"), Optional.empty(), Optional.empty());

        when(restrictionListRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityReferenceDataService.updateRestrictionList(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.restriction.list.not.found.by.id");

        verify(restrictionListRepository).findById(id);
        verify(restrictionListRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when updating to existing name")
    void updateRestrictionList_throwsDuplicateResourceException_when_nameExists() {
        // Given
        UUID id = UUID.randomUUID();
        RestrictionList existingRestrictionList =
                RestrictionList.builder().id(id).name("IFRA 50th Amendment").description("Description").build();

        UpdateRestrictionListRequest request =
                new UpdateRestrictionListRequest(Optional.of("CMR Category 1B"), Optional.empty(), Optional.empty());

        when(restrictionListRepository.findById(id)).thenReturn(Optional.of(existingRestrictionList));
        when(restrictionListRepository.existsByNameAndIdNot("CMR Category 1B", id)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> impurityReferenceDataService.updateRestrictionList(id, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.restriction.list.name");

        verify(restrictionListRepository).findById(id);
        verify(restrictionListRepository).existsByNameAndIdNot("CMR Category 1B", id);
        verify(restrictionListRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete restriction list successfully when not in use")
    void deleteRestrictionList_deletesRestrictionList_when_notInUse() {
        // Given
        UUID id = UUID.randomUUID();
        RestrictionList restrictionList =
                RestrictionList.builder().id(id).name("IFRA 50th Amendment").description("Description").build();

        when(restrictionListRepository.findById(id)).thenReturn(Optional.of(restrictionList));
        when(impurityRestrictionRepository.countByRestrictionListId(id)).thenReturn(0L);

        // When
        impurityReferenceDataService.deleteRestrictionList(id);

        // Then
        verify(restrictionListRepository).findById(id);
        verify(impurityRestrictionRepository).countByRestrictionListId(id);
        verify(restrictionListRepository).deleteById(id);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent restriction list")
    void deleteRestrictionList_throwsResourceNotFoundException_when_restrictionListNotFound() {
        // Given
        UUID id = UUID.randomUUID();
        when(restrictionListRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityReferenceDataService.deleteRestrictionList(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.restriction.list.not.found.by.id");

        verify(restrictionListRepository).findById(id);
        verify(impurityRestrictionRepository, never()).countByRestrictionListId(any(UUID.class));
        verify(restrictionListRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("Should throw ResourceInUseException when deleting restriction list in use")
    void deleteRestrictionList_throwsResourceInUseException_when_restrictionListInUse() {
        // Given
        UUID id = UUID.randomUUID();
        long usageCount = 5L;
        RestrictionList restrictionList =
                RestrictionList.builder().id(id).name("IFRA 50th Amendment").description("Description").build();

        when(restrictionListRepository.findById(id)).thenReturn(Optional.of(restrictionList));
        when(impurityRestrictionRepository.countByRestrictionListId(id)).thenReturn(usageCount);

        // When & Then
        assertThatThrownBy(() -> impurityReferenceDataService.deleteRestrictionList(id))
                .isInstanceOf(ResourceInUseException.class).hasMessageContaining("exception.restriction.list.in.use");

        verify(restrictionListRepository).findById(id);
        verify(impurityRestrictionRepository).countByRestrictionListId(id);
        verify(restrictionListRepository, never()).deleteById(any(UUID.class));
    }
}
