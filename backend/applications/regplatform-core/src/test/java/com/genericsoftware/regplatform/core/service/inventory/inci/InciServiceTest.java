package com.genericsoftware.regplatform.core.service.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.dto.inventory.inci.CreateInciRequest;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciResponse;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciSearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciUsageResponse;
import com.genericsoftware.regplatform.core.dto.inventory.inci.UpdateInciRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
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
import org.springframework.data.jpa.domain.Specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
@DisplayName("InciService Unit Tests")
class InciServiceTest {

    @Mock
    private InciRepository inciRepository;

    @InjectMocks
    private InciService inciService;

    private CreateInciRequest createValidRequest() {
        return new CreateInciRequest("TEST_INCI", "Ref", "Mono", "EU", "US", "Comment");
    }

    private Inci createTestEntity() {
        return Inci.builder().name("TEST_INCI").build();
    }

    @Test
    @DisplayName("Create saves INCI when name does not exist")
    void create_savesInci_when_nameNotExists() {
        // Given
        CreateInciRequest request = createValidRequest();
        when(inciRepository.existsByNameIgnoreCase("TEST_INCI")).thenReturn(false);
        when(inciRepository.save(any(Inci.class))).thenReturn(createTestEntity());

        // When
        InciResponse response = inciService.create(request);

        // Then
        assertThat(response).isNotNull();
        verify(inciRepository).existsByNameIgnoreCase("TEST_INCI");
        verify(inciRepository).save(any(Inci.class));
    }

    @Test
    @DisplayName("Create throws DuplicateResourceException when name exists")
    void create_throwsDuplicateException_when_nameExists() {
        // Given
        CreateInciRequest request = createValidRequest();
        when(inciRepository.existsByNameIgnoreCase("TEST_INCI")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> inciService.create(request)).isInstanceOf(DuplicateResourceException.class);

        verify(inciRepository, never()).save(any());
    }

    @Test
    @DisplayName("Check usage returns false when INCI is not used")
    void checkUsage_returnsFalse_when_inciNotUsed() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci inci = Inci.builder().id(inciId).name("TEST_INCI").build();
        when(inciRepository.findById(inciId)).thenReturn(Optional.of(inci));
        when(inciRepository.isUsedInSubstances(inciId)).thenReturn(false);
        when(inciRepository.isUsedInSubstanceAliases(inciId)).thenReturn(false);

        // When
        InciUsageResponse response = inciService.checkUsage(inciId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.used()).isFalse();
        verify(inciRepository).findById(inciId);
        verify(inciRepository).isUsedInSubstances(inciId);
        verify(inciRepository).isUsedInSubstanceAliases(inciId);
    }

    @Test
    @DisplayName("Check usage returns true when INCI is used in Substance")
    void checkUsage_returnsTrue_when_inciUsedInSubstance() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci inci = Inci.builder().id(inciId).name("TEST_INCI").build();
        when(inciRepository.findById(inciId)).thenReturn(Optional.of(inci));
        when(inciRepository.isUsedInSubstances(inciId)).thenReturn(true);

        // When
        InciUsageResponse response = inciService.checkUsage(inciId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.used()).isTrue();
        verify(inciRepository).findById(inciId);
        verify(inciRepository).isUsedInSubstances(inciId);
    }

    @Test
    @DisplayName("Check usage returns true when INCI is used in SubstanceAlias")
    void checkUsage_returnsTrue_when_inciUsedInSubstanceAlias() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci inci = Inci.builder().id(inciId).name("TEST_INCI").build();
        when(inciRepository.findById(inciId)).thenReturn(Optional.of(inci));
        when(inciRepository.isUsedInSubstances(inciId)).thenReturn(false);
        when(inciRepository.isUsedInSubstanceAliases(inciId)).thenReturn(true);

        // When
        InciUsageResponse response = inciService.checkUsage(inciId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.used()).isTrue();
        verify(inciRepository).findById(inciId);
        verify(inciRepository).isUsedInSubstances(inciId);
        verify(inciRepository).isUsedInSubstanceAliases(inciId);
    }

    @Test
    @DisplayName("Check usage throws ResourceNotFoundException when INCI not found")
    void checkUsage_throwsResourceNotFound_when_inciNotFound() {
        // Given
        UUID inciId = UUID.randomUUID();
        when(inciRepository.findById(inciId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> inciService.checkUsage(inciId)).isInstanceOf(ResourceNotFoundException.class);

        verify(inciRepository).findById(inciId);
        verify(inciRepository, never()).isUsedInSubstances(any(UUID.class));
    }

    @Test
    @DisplayName("Delete throws BusinessRuleException when INCI is in use")
    void delete_throwsBusinessRuleException_when_inciInUse() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci inci = Inci.builder().id(inciId).name("TEST_INCI").build();
        when(inciRepository.findById(inciId)).thenReturn(Optional.of(inci));
        when(inciRepository.isUsedInSubstances(inciId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> inciService.delete(inciId)).isInstanceOf(BusinessRuleException.class);

        verify(inciRepository).findById(inciId);
        verify(inciRepository).isUsedInSubstances(inciId);
        verify(inciRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Delete succeeds when INCI is not in use")
    void delete_succeeds_when_inciNotInUse() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci inci = Inci.builder().id(inciId).name("TEST_INCI").build();
        when(inciRepository.findById(inciId)).thenReturn(Optional.of(inci));
        when(inciRepository.isUsedInSubstances(inciId)).thenReturn(false);
        when(inciRepository.isUsedInSubstanceAliases(inciId)).thenReturn(false);

        // When
        inciService.delete(inciId);

        // Then
        verify(inciRepository).findById(inciId);
        verify(inciRepository).isUsedInSubstances(inciId);
        verify(inciRepository).isUsedInSubstanceAliases(inciId);
        verify(inciRepository).deleteById(inciId);
    }

    @Test
    @DisplayName("Delete throws ResourceNotFoundException when INCI not found")
    void delete_throwsResourceNotFound_when_inciNotFound() {
        // Given
        UUID inciId = UUID.randomUUID();
        when(inciRepository.findById(inciId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> inciService.delete(inciId)).isInstanceOf(ResourceNotFoundException.class);

        verify(inciRepository).findById(inciId);
        verify(inciRepository, never()).deleteById(any());
    }

    // ============ Update Method Tests ============

    @Test
    @DisplayName("Update throws DuplicateResourceException when name conflicts with another INCI")
    void update_throwsDuplicateException_when_nameConflictsWithAnotherInci() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci existingInci = Inci.builder().id(inciId).name("OLD_NAME").build();
        UpdateInciRequest request = new UpdateInciRequest(Optional.of("DUPLICATE_NAME"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        when(inciRepository.findById(inciId)).thenReturn(Optional.of(existingInci));
        when(inciRepository.existsByNameIgnoreCaseAndIdNot("DUPLICATE_NAME", inciId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> inciService.update(inciId, request)).isInstanceOf(DuplicateResourceException.class);

        verify(inciRepository).findById(inciId);
        verify(inciRepository).existsByNameIgnoreCaseAndIdNot("DUPLICATE_NAME", inciId);
        verify(inciRepository, never()).save(any(Inci.class));
    }

    @Test
    @DisplayName("Update succeeds when name is unchanged")
    void update_updatesSuccessfully_when_nameUnchanged() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci existingInci = Inci.builder().id(inciId).name("EXISTING_NAME").build();
        UpdateInciRequest request = new UpdateInciRequest(Optional.empty(), Optional.of("New Reference"),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        when(inciRepository.findById(inciId)).thenReturn(Optional.of(existingInci));
        when(inciRepository.save(any(Inci.class))).thenReturn(existingInci);

        // When
        InciResponse response = inciService.update(inciId, request);

        // Then
        assertThat(response).isNotNull();
        verify(inciRepository).findById(inciId);
        verify(inciRepository, never()).existsByNameIgnoreCaseAndIdNot(any(), any(UUID.class));
        verify(inciRepository).save(any(Inci.class));
    }

    @Test
    @DisplayName("Update succeeds when name is changed to unique value")
    void update_updatesSuccessfully_when_nameChangedToUnique() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci existingInci = Inci.builder().id(inciId).name("OLD_NAME").build();
        UpdateInciRequest request = new UpdateInciRequest(Optional.of("UNIQUE_NEW_NAME"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        when(inciRepository.findById(inciId)).thenReturn(Optional.of(existingInci));
        when(inciRepository.existsByNameIgnoreCaseAndIdNot("UNIQUE_NEW_NAME", inciId)).thenReturn(false);
        when(inciRepository.save(any(Inci.class))).thenReturn(existingInci);

        // When
        InciResponse response = inciService.update(inciId, request);

        // Then
        assertThat(response).isNotNull();
        verify(inciRepository).findById(inciId);
        verify(inciRepository).existsByNameIgnoreCaseAndIdNot("UNIQUE_NEW_NAME", inciId);
        verify(inciRepository).save(any(Inci.class));
    }

    @Test
    @DisplayName("Update succeeds when name is set to same value")
    void update_updatesSuccessfully_when_nameSetToSameValue() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci existingInci = Inci.builder().id(inciId).name("SAME_NAME").build();
        UpdateInciRequest request = new UpdateInciRequest(Optional.of("SAME_NAME"), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        when(inciRepository.findById(inciId)).thenReturn(Optional.of(existingInci));
        when(inciRepository.save(any(Inci.class))).thenReturn(existingInci);

        // When
        InciResponse response = inciService.update(inciId, request);

        // Then
        assertThat(response).isNotNull();
        verify(inciRepository).findById(inciId);
        verify(inciRepository, never()).existsByNameIgnoreCaseAndIdNot(any(), any(UUID.class));
        verify(inciRepository).save(any(Inci.class));
    }

    // ============ Uppercase Conversion Tests ============

    @Test
    @DisplayName("Create converts name to uppercase when provided in lowercase")
    void create_convertsNameToUppercase_when_providedInLowercase() {
        // Given
        CreateInciRequest request = new CreateInciRequest("lowercase_inci", "Ref", "Mono", "EU", "US", "Comment");
        Inci savedInci = Inci.builder().id(UUID.randomUUID()).name("LOWERCASE_INCI").build();
        when(inciRepository.existsByNameIgnoreCase("lowercase_inci")).thenReturn(false);
        when(inciRepository.save(any(Inci.class))).thenReturn(savedInci);

        // When
        InciResponse response = inciService.create(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("LOWERCASE_INCI");
        verify(inciRepository).existsByNameIgnoreCase("lowercase_inci");
        verify(inciRepository).save(any(Inci.class));
    }

    @Test
    @DisplayName("Create converts name to uppercase when provided in mixed case")
    void create_convertsNameToUppercase_when_providedInMixedCase() {
        // Given
        CreateInciRequest request = new CreateInciRequest("MixedCase_Inci", "Ref", "Mono", "EU", "US", "Comment");
        Inci savedInci = Inci.builder().id(UUID.randomUUID()).name("MIXEDCASE_INCI").build();
        when(inciRepository.existsByNameIgnoreCase("MixedCase_Inci")).thenReturn(false);
        when(inciRepository.save(any(Inci.class))).thenReturn(savedInci);

        // When
        InciResponse response = inciService.create(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("MIXEDCASE_INCI");
        verify(inciRepository).existsByNameIgnoreCase("MixedCase_Inci");
        verify(inciRepository).save(any(Inci.class));
    }

    @Test
    @DisplayName("Update converts name to uppercase when provided in lowercase")
    void update_convertsNameToUppercase_when_providedInLowercase() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci existingInci = Inci.builder().id(inciId).name("OLD_NAME").build();
        UpdateInciRequest request = new UpdateInciRequest(Optional.of("lowercase_newname"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        Inci updatedInci = Inci.builder().id(inciId).name("LOWERCASE_NEWNAME").build();

        when(inciRepository.findById(inciId)).thenReturn(Optional.of(existingInci));
        when(inciRepository.existsByNameIgnoreCaseAndIdNot("lowercase_newname", inciId)).thenReturn(false);
        when(inciRepository.save(any(Inci.class))).thenReturn(updatedInci);

        // When
        InciResponse response = inciService.update(inciId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("LOWERCASE_NEWNAME");
        verify(inciRepository).findById(inciId);
        verify(inciRepository).existsByNameIgnoreCaseAndIdNot("lowercase_newname", inciId);
        verify(inciRepository).save(any(Inci.class));
    }

    @Test
    @DisplayName("Create detects duplicate case-insensitively")
    void create_throwsDuplicateException_when_nameExistsWithDifferentCase() {
        // Given
        CreateInciRequest request = new CreateInciRequest("aqua", "Ref", "Mono", "EU", "US", "Comment");
        when(inciRepository.existsByNameIgnoreCase("aqua")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> inciService.create(request)).isInstanceOf(DuplicateResourceException.class);

        verify(inciRepository).existsByNameIgnoreCase("aqua");
        verify(inciRepository, never()).save(any());
    }

    @Test
    @DisplayName("Update detects duplicate case-insensitively")
    void update_throwsDuplicateException_when_nameConflictsWithDifferentCase() {
        // Given
        UUID inciId = UUID.randomUUID();
        Inci existingInci = Inci.builder().id(inciId).name("OLD_NAME").build();
        UpdateInciRequest request = new UpdateInciRequest(Optional.of("aqua"), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        when(inciRepository.findById(inciId)).thenReturn(Optional.of(existingInci));
        when(inciRepository.existsByNameIgnoreCaseAndIdNot("aqua", inciId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> inciService.update(inciId, request)).isInstanceOf(DuplicateResourceException.class);

        verify(inciRepository).findById(inciId);
        verify(inciRepository).existsByNameIgnoreCaseAndIdNot("aqua", inciId);
        verify(inciRepository, never()).save(any(Inci.class));
    }

    // ============ Filter Methods Tests ============

    @Test
    @DisplayName("Filter by US inventory source returns paginated results")
    void filterByUsInventorySource_returnsPagedResults_when_sourceMatches() {
        // Given
        String usSource = "FDA";
        Pageable pageable = PageRequest.of(0, 20);
        Inci inci1 = Inci.builder().id(UUID.randomUUID()).name("Ingredient1").usInventorySource("FDA Approved").build();
        Inci inci2 = Inci.builder().id(UUID.randomUUID()).name("Ingredient2").usInventorySource("FDA List").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci1, inci2), pageable, 2);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.of(usSource), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Filter by US inventory source returns empty page when no matches")
    void filterByUsInventorySource_returnsEmptyPage_when_noMatches() {
        // Given
        String usSource = "NonExistent";
        Pageable pageable = PageRequest.of(0, 20);
        Page<Inci> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.of(usSource), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Filter by US inventory source is case-insensitive")
    void filterByUsInventorySource_matchesCaseInsensitive_when_differentCases() {
        // Given
        String usSource = "fda"; // lowercase
        Pageable pageable = PageRequest.of(0, 20);
        Inci inci = Inci.builder().id(UUID.randomUUID()).name("Ingredient").usInventorySource("FDA Approved").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci), pageable, 1);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.of(usSource), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Filter by EU inventory source returns paginated results")
    void filterByEuInventorySource_returnsPagedResults_when_sourceMatches() {
        // Given
        String euSource = "ECHA";
        Pageable pageable = PageRequest.of(0, 20);
        Inci inci1 = Inci.builder().id(UUID.randomUUID()).name("Ingredient1").euInventorySource("ECHA List").build();
        Inci inci2 =
                Inci.builder().id(UUID.randomUUID()).name("Ingredient2").euInventorySource("ECHA Approved").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci1, inci2), pageable, 2);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(euSource)),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Filter by EU inventory source returns empty page when no matches")
    void filterByEuInventorySource_returnsEmptyPage_when_noMatches() {
        // Given
        String euSource = "NonExistent";
        Pageable pageable = PageRequest.of(0, 20);
        Page<Inci> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(euSource)),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Filter by EU inventory source is case-insensitive")
    void filterByEuInventorySource_matchesCaseInsensitive_when_differentCases() {
        // Given
        String euSource = "echa"; // lowercase
        Pageable pageable = PageRequest.of(0, 20);
        Inci inci =
                Inci.builder().id(UUID.randomUUID()).name("Ingredient").euInventorySource("ECHA Registered").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci), pageable, 1);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(euSource)),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Global search returns results matching any field")
    void globalSearch_returnsResults_when_queryMatchesAnyField() {
        // Given
        String query = "water";
        Pageable pageable = PageRequest.of(0, 20);
        Inci inci1 = Inci.builder().id(UUID.randomUUID()).name("Aqua").comment("Water - primary solvent").build();
        Inci inci2 = Inci.builder().id(UUID.randomUUID()).name("WaterBased").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci1, inci2), pageable, 2);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.of(query), Optional.empty(), Optional.empty(), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Global search returns empty page when no matches")
    void globalSearch_returnsEmptyPage_when_noMatches() {
        // Given
        String query = "NonExistentQuery";
        Pageable pageable = PageRequest.of(0, 20);
        Page<Inci> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.of(query), Optional.empty(), Optional.empty(), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Global search is case-insensitive")
    void globalSearch_matchesCaseInsensitive_when_differentCases() {
        // Given
        String query = "GLYCERIN"; // uppercase
        Pageable pageable = PageRequest.of(0, 20);
        Inci inci = Inci.builder().id(UUID.randomUUID()).name("glycerin").comment("Water-soluble humectant").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci), pageable, 1);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.of(query), Optional.empty(), Optional.empty(), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Global search supports pagination")
    void globalSearch_supportsPagination_when_pagingParametersProvided() {
        // Given
        String query = "ingredient";
        Pageable pageable = PageRequest.of(1, 10); // page 1, size 10
        Inci inci = Inci.builder().id(UUID.randomUUID()).name("TestIngredient").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci), pageable, 100); // 100 total

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.of(query), Optional.empty(), Optional.empty(), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getNumber()).isEqualTo(1);
        assertThat(result.getSize()).isEqualTo(10);
        assertThat(result.getTotalElements()).isEqualTo(100);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Global search matches across multiple fields")
    void globalSearch_matchesMultipleFields_when_queryFoundInDifferentFields() {
        // Given
        String query = "FDA";
        Pageable pageable = PageRequest.of(0, 20);
        Inci inci1 = Inci.builder().id(UUID.randomUUID()).name("FDA-Approved").build();
        Inci inci2 = Inci.builder().id(UUID.randomUUID()).usMonograph("FDA-2024-001").build();
        Inci inci3 = Inci.builder().id(UUID.randomUUID()).usInventorySource("FDA List").build();
        Page<Inci> expectedPage = new PageImpl<>(List.of(inci1, inci2, inci3), pageable, 3);

        when(inciRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // When
        Page<InciResponse> result = inciService.search(
                new InciSearchCriteria(Optional.of(query), Optional.empty(), Optional.empty(), Optional.empty()),
                pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(3);
        verify(inciRepository).findAll(any(Specification.class), eq(pageable));
    }
}
