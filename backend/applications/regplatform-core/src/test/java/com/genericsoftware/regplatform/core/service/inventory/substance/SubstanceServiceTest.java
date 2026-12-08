package com.genericsoftware.regplatform.core.service.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceSearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionAssignmentMapper;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionInventoryAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.EinecsNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAllergenGroupAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFamilyAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionInventoryAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCompositionRepository;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceService;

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
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceService Unit Tests")
class SubstanceServiceTest {

    @Mock
    private SubstanceRepository substanceRepository;
    @Mock
    private InciRepository inciRepository;
    @Mock
    private CasNumberRepository casNumberRepository;
    @Mock
    private EinecsNumberRepository einecsNumberRepository;
    @Mock
    private SubstanceClassAssignmentRepository classRepository;
    @Mock
    private SubstanceFamilyAssignmentRepository familyRepository;
    @Mock
    private SubstanceAllergenGroupAssignmentRepository allergenGroupRepository;
    @Mock
    private SubstanceFunctionAssignmentRepository functionRepository;
    @Mock
    private SubstanceFunctionInventoryAssignmentRepository functionInventoryRepository;
    @Mock
    private SubstanceFunctionAssignmentMapper functionAssignmentMapper;
    @Mock
    private SubstanceFunctionInventoryAssignmentMapper functionInventoryAssignmentMapper;
    @Mock
    private MultisourcingGroupCompositionRepository multisourcingGroupCompositionRepository;

    @InjectMocks
    private SubstanceService substanceService;

    private CreateSubstanceRequest createValidRequest() {
        return new CreateSubstanceRequest("EU_INCI", "US_INCI", false, "Notes", Collections.emptyList());
    }

    private Substance createTestEntity() {
        return Substance.builder().id(UUID.randomUUID()).euName(Inci.builder().name("EU_INCI").build())
                .usName(Inci.builder().name("US_INCI").build()).build();
    }

    @Test
    @DisplayName("Create saves Substance when INCIs exist")
    void create_savesSubstance_when_incisExist() {
        // Given
        CreateSubstanceRequest request = createValidRequest();
        when(inciRepository.findByName("EU_INCI")).thenReturn(Optional.of(new Inci()));
        when(inciRepository.findByName("US_INCI")).thenReturn(Optional.of(new Inci()));
        when(substanceRepository.save(any(Substance.class))).thenReturn(createTestEntity());
        when(classRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(familyRepository.findBySubstanceId(any(UUID.class))).thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(functionRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(functionInventoryRepository.findBySubstanceId(any(UUID.class))).thenReturn(Collections.emptyList());
        lenient().when(functionAssignmentMapper.toResponse(any())).thenReturn(null);
        lenient().when(functionInventoryAssignmentMapper.toResponse(any())).thenReturn(null);

        // When
        SubstanceResponse response = substanceService.create(request);

        // Then
        assertThat(response).isNotNull();
        verify(substanceRepository).save(any(Substance.class));
    }

    @Test
    @DisplayName("Create throws ResourceNotFoundException when EU INCI does not exist")
    void create_throwsResourceNotFoundException_when_euInciNotFound() {
        // Given
        CreateSubstanceRequest request = createValidRequest();
        when(inciRepository.findByName("EU_INCI")).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> substanceService.create(request)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.inci.not.found.for.euname");

        verify(substanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create throws DuplicateResourceException when substance with same EU and US names already exists")
    void create_throwsDuplicateResourceException_when_substanceWithSameNamesExists() {
        // Given
        CreateSubstanceRequest request = createValidRequest();
        Inci euInci = Inci.builder().id(UUID.randomUUID()).name("EU_INCI").build();
        Inci usInci = Inci.builder().id(UUID.randomUUID()).name("US_INCI").build();

        when(inciRepository.findByName("EU_INCI")).thenReturn(Optional.of(euInci));
        when(inciRepository.findByName("US_INCI")).thenReturn(Optional.of(usInci));
        when(substanceRepository.existsByEuNameIdAndUsNameId(euInci.getId(), usInci.getId())).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> substanceService.create(request)).isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.substance.eu.us.name");

        verify(substanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create saves Substance when duplicate check passes")
    void create_savesSubstance_when_noDuplicate() {
        // Given
        CreateSubstanceRequest request = createValidRequest();
        Inci euInci = Inci.builder().id(UUID.randomUUID()).name("EU_INCI").build();
        Inci usInci = Inci.builder().id(UUID.randomUUID()).name("US_INCI").build();

        when(inciRepository.findByName("EU_INCI")).thenReturn(Optional.of(euInci));
        when(inciRepository.findByName("US_INCI")).thenReturn(Optional.of(usInci));
        when(substanceRepository.existsByEuNameIdAndUsNameId(euInci.getId(), usInci.getId())).thenReturn(false);
        when(substanceRepository.save(any(Substance.class))).thenReturn(createTestEntity());
        when(classRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(familyRepository.findBySubstanceId(any(UUID.class))).thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(functionRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(functionInventoryRepository.findBySubstanceId(any(UUID.class))).thenReturn(Collections.emptyList());
        lenient().when(functionAssignmentMapper.toResponse(any())).thenReturn(null);
        lenient().when(functionInventoryAssignmentMapper.toResponse(any())).thenReturn(null);

        // When
        SubstanceResponse response = substanceService.create(request);

        // Then
        assertThat(response).isNotNull();
        verify(substanceRepository).save(any(Substance.class));
    }

    @Test
    @DisplayName("Update throws DuplicateResourceException when another substance with same EU and US names exists")
    void update_throwsDuplicateResourceException_when_anotherSubstanceWithSameNamesExists() {
        // Given
        UUID substanceId = UUID.randomUUID();
        UpdateSubstanceRequest request = new UpdateSubstanceRequest(Optional.of("NEW_EU_INCI"),
                Optional.of("NEW_US_INCI"), Optional.empty(), Optional.empty(), Optional.empty());

        Inci existingEuInci = Inci.builder().id(UUID.randomUUID()).name("EU_INCI").build();
        Inci existingUsInci = Inci.builder().id(UUID.randomUUID()).name("US_INCI").build();
        Substance existingSubstance =
                Substance.builder().id(substanceId).euName(existingEuInci).usName(existingUsInci).build();

        Inci newEuInci = Inci.builder().id(UUID.randomUUID()).name("NEW_EU_INCI").build();
        Inci newUsInci = Inci.builder().id(UUID.randomUUID()).name("NEW_US_INCI").build();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(existingSubstance));
        when(inciRepository.findByName("NEW_EU_INCI")).thenReturn(Optional.of(newEuInci));
        when(inciRepository.findByName("NEW_US_INCI")).thenReturn(Optional.of(newUsInci));
        when(substanceRepository.existsByEuNameIdAndUsNameIdAndIdNot(newEuInci.getId(), newUsInci.getId(), substanceId))
                .thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> substanceService.update(substanceId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.substance.eu.us.name");

        verify(substanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("Update saves Substance when duplicate check passes")
    void update_savesSubstance_when_noDuplicate() {
        // Given
        UUID substanceId = UUID.randomUUID();
        UpdateSubstanceRequest request = new UpdateSubstanceRequest(Optional.of("NEW_EU_INCI"),
                Optional.of("NEW_US_INCI"), Optional.empty(), Optional.empty(), Optional.empty());

        Inci existingEuInci = Inci.builder().id(UUID.randomUUID()).name("EU_INCI").build();
        Inci existingUsInci = Inci.builder().id(UUID.randomUUID()).name("US_INCI").build();
        Substance existingSubstance =
                Substance.builder().id(substanceId).euName(existingEuInci).usName(existingUsInci).build();

        Inci newEuInci = Inci.builder().id(UUID.randomUUID()).name("NEW_EU_INCI").build();
        Inci newUsInci = Inci.builder().id(UUID.randomUUID()).name("NEW_US_INCI").build();

        Substance updatedSubstance = Substance.builder().id(substanceId).euName(newEuInci).usName(newUsInci).build();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(existingSubstance));
        when(inciRepository.findByName("NEW_EU_INCI")).thenReturn(Optional.of(newEuInci));
        when(inciRepository.findByName("NEW_US_INCI")).thenReturn(Optional.of(newUsInci));
        when(substanceRepository.existsByEuNameIdAndUsNameIdAndIdNot(newEuInci.getId(), newUsInci.getId(), substanceId))
                .thenReturn(false);
        when(substanceRepository.save(any(Substance.class))).thenReturn(updatedSubstance);
        when(classRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(familyRepository.findBySubstanceId(any(UUID.class))).thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(functionRepository.findBySubstanceId(any(UUID.class))).thenReturn(Optional.empty());
        when(functionInventoryRepository.findBySubstanceId(any(UUID.class))).thenReturn(Collections.emptyList());
        lenient().when(functionAssignmentMapper.toResponse(any())).thenReturn(null);
        lenient().when(functionInventoryAssignmentMapper.toResponse(any())).thenReturn(null);

        // When
        SubstanceResponse response = substanceService.update(substanceId, request);

        // Then
        assertThat(response).isNotNull();
        verify(substanceRepository).save(any(Substance.class));
    }

    @Test
    @DisplayName("Update throws DuplicateResourceException when updating only EU name to duplicate")
    void update_throwsDuplicateResourceException_when_updatingOnlyEuName() {
        // Given
        UUID substanceId = UUID.randomUUID();
        UpdateSubstanceRequest request = new UpdateSubstanceRequest(Optional.of("EXISTING_EU_INCI"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        Inci existingEuInci = Inci.builder().id(UUID.randomUUID()).name("EU_INCI").build();
        Inci existingUsInci = Inci.builder().id(UUID.randomUUID()).name("US_INCI").build();
        Substance existingSubstance =
                Substance.builder().id(substanceId).euName(existingEuInci).usName(existingUsInci).build();

        Inci existingEuInciToUpdate = Inci.builder().id(UUID.randomUUID()).name("EXISTING_EU_INCI").build();

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(existingSubstance));
        when(inciRepository.findByName("EXISTING_EU_INCI")).thenReturn(Optional.of(existingEuInciToUpdate));
        when(substanceRepository.existsByEuNameIdAndUsNameIdAndIdNot(existingEuInciToUpdate.getId(),
                existingUsInci.getId(), substanceId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> substanceService.update(substanceId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.substance.eu.us.name");

        verify(substanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("Search returns substances matching text criteria")
    void search_returnsSubstances_when_textCriteriaMatches() {
        // Given
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.of("aqua"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        Pageable pageable = PageRequest.of(0, 20);
        List<Substance> substances = List.of(createTestEntity());
        Page<Substance> substancePage = new PageImpl<>(substances, pageable, substances.size());

        when(substanceRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(substancePage);
        when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        Page<SubstanceResponse> result = substanceService.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(substanceRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Search returns substances matching class IDs")
    void search_returnsSubstances_when_classIdsCriteriaMatches() {
        // Given
        UUID classId1 = UUID.randomUUID();
        UUID classId2 = UUID.randomUUID();
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.of(List.of(classId1, classId2)), Optional.empty(), Optional.empty(), Optional.empty());

        Pageable pageable = PageRequest.of(0, 20);
        List<Substance> substances = List.of(createTestEntity());
        Page<Substance> substancePage = new PageImpl<>(substances, pageable, substances.size());

        when(substanceRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(substancePage);
        when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        Page<SubstanceResponse> result = substanceService.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(substanceRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Search returns substances matching function IDs")
    void search_returnsSubstances_when_functionIdsCriteriaMatches() {
        // Given
        UUID functionId = UUID.randomUUID();
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(List.of(functionId)), Optional.empty(), Optional.empty());

        Pageable pageable = PageRequest.of(0, 20);
        List<Substance> substances = List.of(createTestEntity());
        Page<Substance> substancePage = new PageImpl<>(substances, pageable, substances.size());

        when(substanceRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(substancePage);
        when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        Page<SubstanceResponse> result = substanceService.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(substanceRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Search returns substances matching family IDs")
    void search_returnsSubstances_when_familyIdsCriteriaMatches() {
        // Given
        UUID familyId1 = UUID.randomUUID();
        UUID familyId2 = UUID.randomUUID();
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.of(List.of(familyId1, familyId2)), Optional.empty());

        Pageable pageable = PageRequest.of(0, 20);
        List<Substance> substances = List.of(createTestEntity());
        Page<Substance> substancePage = new PageImpl<>(substances, pageable, substances.size());

        when(substanceRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(substancePage);
        when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        Page<SubstanceResponse> result = substanceService.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(substanceRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Search returns substances matching allergen status")
    void search_returnsSubstances_when_allergenStatusMatches() {
        // Given
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(true));

        Pageable pageable = PageRequest.of(0, 20);
        List<Substance> substances = List.of(createTestEntity());
        Page<Substance> substancePage = new PageImpl<>(substances, pageable, substances.size());

        when(substanceRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(substancePage);
        when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        Page<SubstanceResponse> result = substanceService.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(substanceRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Search returns substances matching combined criteria")
    void search_returnsSubstances_when_combinedCriteriaMatches() {
        // Given
        UUID classId = UUID.randomUUID();
        UUID functionId = UUID.randomUUID();
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.of("aqua"), Optional.empty(),
                Optional.of(List.of(classId)), Optional.of(List.of(functionId)), Optional.empty(), Optional.of(false));

        Pageable pageable = PageRequest.of(0, 20);
        List<Substance> substances = List.of(createTestEntity());
        Page<Substance> substancePage = new PageImpl<>(substances, pageable, substances.size());

        when(substanceRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(substancePage);
        when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        Page<SubstanceResponse> result = substanceService.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(substanceRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Search returns empty page when no matches found")
    void search_returnsEmptyPage_when_noMatchesFound() {
        // Given
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.of("nonexistent"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        Pageable pageable = PageRequest.of(0, 20);
        Page<Substance> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(substanceRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

        // When
        Page<SubstanceResponse> result = substanceService.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        verify(substanceRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("findAll should transform euName sort field to euName.name")
    void findAll_transformsSortFields_euName() {
        // Given
        Pageable pageable = PageRequest.of(0, 20, Sort.by("euName").ascending());
        Page<Substance> mockPage = new PageImpl<>(Collections.emptyList());

        when(substanceRepository.findAll(any(Pageable.class))).thenReturn(mockPage);
        lenient().when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        substanceService.findAll(pageable);

        // Then
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(substanceRepository).findAll(pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getSort().getOrderFor("euName.name")).isNotNull()
                .extracting(Sort.Order::getDirection).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    @DisplayName("findAll should transform usName sort field to usName.name descending")
    void findAll_transformsSortFields_usName() {
        // Given
        Pageable pageable = PageRequest.of(0, 20, Sort.by("usName").descending());
        Page<Substance> mockPage = new PageImpl<>(Collections.emptyList());

        when(substanceRepository.findAll(any(Pageable.class))).thenReturn(mockPage);
        lenient().when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        substanceService.findAll(pageable);

        // Then
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(substanceRepository).findAll(pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getSort().getOrderFor("usName.name")).isNotNull()
                .extracting(Sort.Order::getDirection).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    @DisplayName("search should transform sort fields before querying")
    void search_transformsSortFields() {
        // Given
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        Pageable pageable = PageRequest.of(0, 20, Sort.by("usName").descending());
        Page<Substance> mockPage = new PageImpl<>(Collections.emptyList());

        when(substanceRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(mockPage);
        lenient().when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        substanceService.search(criteria, pageable);

        // Then
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(substanceRepository).findAll(any(Specification.class), pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getSort().getOrderFor("usName.name")).isNotNull()
                .extracting(Sort.Order::getDirection).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    @DisplayName("findAll should preserve pagination when transforming sort fields")
    void findAll_preservesPagination() {
        // Given
        Pageable pageable = PageRequest.of(2, 50, Sort.by("euName"));
        Page<Substance> mockPage = new PageImpl<>(Collections.emptyList());

        when(substanceRepository.findAll(any(Pageable.class))).thenReturn(mockPage);
        lenient().when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        substanceService.findAll(pageable);

        // Then
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(substanceRepository).findAll(pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getPageNumber()).isEqualTo(2);
        assertThat(capturedPageable.getPageSize()).isEqualTo(50);
    }

    @Test
    @DisplayName("findAll should not transform unmapped sort fields")
    void findAll_doesNotTransformUnmappedFields() {
        // Given
        Pageable pageable = PageRequest.of(0, 20, Sort.by("createdDate").descending());
        Page<Substance> mockPage = new PageImpl<>(Collections.emptyList());

        when(substanceRepository.findAll(any(Pageable.class))).thenReturn(mockPage);
        lenient().when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        substanceService.findAll(pageable);

        // Then
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(substanceRepository).findAll(pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getSort().getOrderFor("createdDate")).isNotNull()
                .extracting(Sort.Order::getDirection).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    @DisplayName("search should handle multiple sort fields")
    void search_transformsMultipleSortFields() {
        // Given
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        Pageable pageable = PageRequest.of(0, 20, Sort.by("euName").ascending().and(Sort.by("usName").ascending()));
        Page<Substance> mockPage = new PageImpl<>(Collections.emptyList());

        when(substanceRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(mockPage);
        lenient().when(classRepository.findBySubstanceIdInWithSubstanceClass(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(familyRepository.findBySubstanceIdInWithSubstanceFamily(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(allergenGroupRepository.findBySubstanceIdInWithSubstanceAllergenGroup(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionRepository.findBySubstanceIdInWithSubstanceFunction(any(List.class)))
                .thenReturn(Collections.emptyList());
        lenient().when(functionInventoryRepository.findBySubstanceIdInWithSubstanceFunctionInventory(any(List.class)))
                .thenReturn(Collections.emptyList());

        // When
        substanceService.search(criteria, pageable);

        // Then
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(substanceRepository).findAll(any(Specification.class), pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getSort().getOrderFor("euName.name")).isNotNull();
        assertThat(capturedPageable.getSort().getOrderFor("usName.name")).isNotNull();
    }

    @Test
    @DisplayName("Delete refuses with a readable in-use conflict when a Multisourcing group identity still "
            + "references the substance")
    void delete_throwsResourceInUse_when_aMultisourcingGroupIdentityReferencesTheSubstance() {
        // Given - fk_multisourcing_group_composition_substance is ON DELETE RESTRICT, so without this pre-check the
        // refusal would reach the user as an opaque integrity error (MP-701).
        UUID id = UUID.randomUUID();
        when(substanceRepository.existsById(id)).thenReturn(true);
        when(multisourcingGroupCompositionRepository.existsBySubstanceId(id)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> substanceService.delete(id)).isInstanceOfSatisfying(ResourceInUseException.class,
                ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.substance.in.use.multisourcing.group");
                    assertThat(ex.getParameters()).containsExactly(id);
                });
        verify(substanceRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("Delete removes the substance when no Multisourcing group identity references it")
    void delete_removesTheSubstance_when_noMultisourcingGroupReferencesIt() {
        // Given
        UUID id = UUID.randomUUID();
        when(substanceRepository.existsById(id)).thenReturn(true);
        when(multisourcingGroupCompositionRepository.existsBySubstanceId(id)).thenReturn(false);

        // When
        substanceService.delete(id);

        // Then
        verify(substanceRepository).deleteById(id);
    }

    @Test
    @DisplayName("Delete answers 404 and never probes Multisourcing when the substance does not exist")
    void delete_throwsResourceNotFound_when_theSubstanceDoesNotExist() {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(substanceRepository.existsById(id)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> substanceService.delete(id)).isInstanceOfSatisfying(ResourceNotFoundException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.substance.not.found.by.id"));
        verify(multisourcingGroupCompositionRepository, never()).existsBySubstanceId(any(UUID.class));
    }
}
