package com.genericsoftware.regplatform.core.service.inventory;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.genericsoftware.regplatform.core.domain.inventory.*;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CopySubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CopySubstanceRestrictionsRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CreateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionSearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.UpdateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.ValidateDuplicateSubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.exception.DuplicateSubstanceRestrictionException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceRestrictionService;

import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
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

@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceRestrictionService Unit Tests")
class SubstanceRestrictionServiceTest {

    @Mock
    private SubstanceRestrictionRepository substanceRestrictionRepository;

    @Mock
    private SubstanceRepository substanceRepository;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private SubstanceApplicationAndUseRepository substanceApplicationAndUseRepository;

    @InjectMocks
    private SubstanceRestrictionService service;

    private Substance testSubstance;
    private Country testCountry;
    private SubstanceApplicationAndUse testSubstanceApplicationAndUse;
    private SubstanceRestriction testRestriction;
    private CreateSubstanceRestrictionRequest createRequest;
    private UUID substanceId;
    private UUID restrictionId;

    @BeforeEach
    void setUp() {
        substanceId = UUID.randomUUID();
        restrictionId = UUID.randomUUID();

        Inci inci = new Inci();
        inci.setName("PHENOXYETHANOL");

        testSubstance = new Substance();
        testSubstance.setId(substanceId);
        testSubstance.setEuName(inci);

        testCountry = Country.builder().code("EU").name("European Union").region("Europe").build();

        testSubstanceApplicationAndUse = SubstanceApplicationAndUse.builder().id(UUID.randomUUID()).name("Lips")
                .category(SubstanceApplicationAndUseCategory.TARGET_AREA).description("Products applied to lips")
                .build();

        testRestriction = SubstanceRestriction.builder().id(restrictionId).substance(testSubstance).country(testCountry)
                .substanceRestrictionType(SubstanceRestrictionType.REGULATED)
                .maximumPercentage(new BigDecimal("1.000000"))
                .substanceApplicationsAndUses(List.of(testSubstanceApplicationAndUse)).observations("Test observation")
                .build();

        createRequest = new CreateSubstanceRestrictionRequest("EU", SubstanceRestrictionType.REGULATED,
                new BigDecimal("1.000000"), List.of(testSubstanceApplicationAndUse.getId()), null, "Test observation",
                null, null, null, null, null, null, null, null, null);
    }

    @Test
    @DisplayName("Create saves restriction when all validations pass")
    void create_savesRestriction_when_allValidationsPass() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(testSubstance));
        when(countryRepository.findByCode("EU")).thenReturn(Optional.of(testCountry));
        when(substanceApplicationAndUseRepository.findAllById(anyList())).thenReturn(List.of(testSubstanceApplicationAndUse));
        when(substanceRestrictionRepository.findAllPotentialDuplicates(any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(substanceRestrictionRepository.save(any(SubstanceRestriction.class))).thenReturn(testRestriction);

        // When
        SubstanceRestrictionResponse response = service.create(substanceId, createRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(restrictionId);
        assertThat(response.substanceRestrictionType()).isEqualTo(SubstanceRestrictionType.REGULATED);
        verify(substanceRepository).findById(substanceId);
        verify(countryRepository).findByCode("EU");
        verify(substanceApplicationAndUseRepository).findAllById(anyList());
        verify(substanceRestrictionRepository).save(any(SubstanceRestriction.class));
    }

    @Test
    @DisplayName("Create throws ResourceNotFoundException when substance not found")
    void create_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.create(substanceId, createRequest)).isInstanceOf(ResourceNotFoundException.class)
                ;

        verify(substanceRepository).findById(substanceId);
        verify(substanceRestrictionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create throws ResourceNotFoundException when country not found")
    void create_throwsResourceNotFoundException_when_countryNotFound() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(testSubstance));
        when(countryRepository.findByCode("EU")).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.create(substanceId, createRequest)).isInstanceOf(ResourceNotFoundException.class)
                ;

        verify(countryRepository).findByCode("EU");
        verify(substanceRestrictionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create throws DuplicateSubstanceRestrictionException when duplicate exists")
    void create_throwsDuplicateSubstanceRestrictionException_when_duplicateExists() {
        // Given
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(testSubstance));
        when(countryRepository.findByCode("EU")).thenReturn(Optional.of(testCountry));
        when(substanceApplicationAndUseRepository.findAllById(anyList())).thenReturn(List.of(testSubstanceApplicationAndUse));
        when(substanceRestrictionRepository.findAllPotentialDuplicates(any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(List.of(testRestriction));

        // When/Then
        assertThatThrownBy(() -> service.create(substanceId, createRequest))
                .isInstanceOf(DuplicateSubstanceRestrictionException.class)
                .satisfies(ex -> {
                    DuplicateSubstanceRestrictionException duplicateEx = (DuplicateSubstanceRestrictionException) ex;
                    assertThat(duplicateEx.hasDuplicateRestrictions()).isTrue();
                    assertThat(duplicateEx.getDuplicateRestrictions()).hasSize(1);
                    assertThat(duplicateEx.getDuplicateCount()).isEqualTo(1);
                });

        verify(substanceRestrictionRepository, never()).save(any());
    }

    @Test
    @DisplayName("FindById returns restriction when found")
    void findById_returnsRestriction_when_found() {
        // Given
        when(substanceRestrictionRepository.findByIdAndSubstanceId(restrictionId, substanceId))
                .thenReturn(Optional.of(testRestriction));

        // When
        SubstanceRestrictionResponse response = service.findById(substanceId, restrictionId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(restrictionId);
        verify(substanceRestrictionRepository).findByIdAndSubstanceId(restrictionId, substanceId);
    }

    @Test
    @DisplayName("FindById throws ResourceNotFoundException when not found")
    void findById_throwsResourceNotFoundException_when_notFound() {
        // Given
        when(substanceRestrictionRepository.findByIdAndSubstanceId(restrictionId, substanceId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findById(substanceId, restrictionId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(substanceRestrictionRepository).findByIdAndSubstanceId(restrictionId, substanceId);
    }

    @Test
    @DisplayName("FindAllBySubstance returns paginated restrictions")
    void findAllBySubstance_returnsPaginatedRestrictions_when_substanceExists() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<SubstanceRestriction> page = new PageImpl<>(List.of(testRestriction));

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceRestrictionRepository.findBySubstanceId(substanceId, pageable)).thenReturn(page);

        // When
        Page<SubstanceRestrictionResponse> response = service.findAllBySubstance(substanceId, pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).id()).isEqualTo(restrictionId);
        verify(substanceRepository).existsById(substanceId);
        verify(substanceRestrictionRepository).findBySubstanceId(substanceId, pageable);
    }

    @Test
    @DisplayName("FindAllBySubstance throws ResourceNotFoundException when substance not found")
    void findAllBySubstance_throwsResourceNotFoundException_when_substanceNotFound() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.findAllBySubstance(substanceId, pageable))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(substanceRepository).existsById(substanceId);
        verify(substanceRestrictionRepository, never()).findBySubstanceId(any(), any());
    }

    @Test
    @DisplayName("Search returns filtered restrictions")
    void search_returnsFilteredRestrictions_when_criteriaProvided() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        SubstanceRestrictionSearchCriteria criteria = new SubstanceRestrictionSearchCriteria(Optional.of("EU"),
                Optional.of(SubstanceRestrictionType.REGULATED));
        Page<SubstanceRestriction> page = new PageImpl<>(List.of(testRestriction));

        when(substanceRestrictionRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // When
        Page<SubstanceRestrictionResponse> response = service.search(criteria, pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        verify(substanceRestrictionRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Update modifies restriction successfully")
    void update_modifiesRestriction_when_validRequest() {
        // Given
        UpdateSubstanceRestrictionRequest updateRequest = new UpdateSubstanceRestrictionRequest(Optional.empty(),
                Optional.empty(), Optional.of(new BigDecimal("2.000000")), Optional.empty(), Optional.empty(),
                Optional.of("Updated observation"), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty());

        when(substanceRestrictionRepository.findByIdAndSubstanceId(restrictionId, substanceId))
                .thenReturn(Optional.of(testRestriction));
        when(substanceRestrictionRepository.findAllPotentialDuplicates(any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(substanceRestrictionRepository.save(any(SubstanceRestriction.class))).thenReturn(testRestriction);

        // When
        SubstanceRestrictionResponse response = service.update(substanceId, restrictionId, updateRequest);

        // Then
        assertThat(response).isNotNull();
        verify(substanceRestrictionRepository).findByIdAndSubstanceId(restrictionId, substanceId);
        verify(substanceRestrictionRepository).save(any(SubstanceRestriction.class));
    }

    @Test
    @DisplayName("Delete removes restriction when found")
    void delete_removesRestriction_when_found() {
        // Given
        when(substanceRestrictionRepository.existsByIdAndSubstanceId(restrictionId, substanceId)).thenReturn(true);

        // When
        service.delete(substanceId, restrictionId);

        // Then
        verify(substanceRestrictionRepository).existsByIdAndSubstanceId(restrictionId, substanceId);
        verify(substanceRestrictionRepository).deleteById(restrictionId);
    }

    @Test
    @DisplayName("Delete throws ResourceNotFoundException when not found")
    void delete_throwsResourceNotFoundException_when_notFound() {
        // Given
        when(substanceRestrictionRepository.existsByIdAndSubstanceId(restrictionId, substanceId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(substanceId, restrictionId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(substanceRestrictionRepository).existsByIdAndSubstanceId(restrictionId, substanceId);
        verify(substanceRestrictionRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("ValidateDuplicate returns success when no match")
    void validateDuplicate_returnsSuccess_when_noMatch() {
        // Given
        when(substanceApplicationAndUseRepository.findAllById(anyList())).thenReturn(List.of(testSubstanceApplicationAndUse));
        when(substanceRestrictionRepository.findAllPotentialDuplicates(any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());

        // When
        ValidateDuplicateSubstanceRestrictionResponse response = service.validateDuplicate(substanceId, createRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.isDuplicate()).isFalse();
        assertThat(response.duplicateRestrictions()).isEmpty();
        assertThat(response.message()).contains("No duplicate");
    }

    @Test
    @DisplayName("ValidateDuplicate returns duplicates when match found")
    void validateDuplicate_returnsDuplicates_when_matchFound() {
        // Given
        when(substanceApplicationAndUseRepository.findAllById(anyList())).thenReturn(List.of(testSubstanceApplicationAndUse));
        when(substanceRestrictionRepository.findAllPotentialDuplicates(any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(List.of(testRestriction));

        // When
        ValidateDuplicateSubstanceRestrictionResponse response = service.validateDuplicate(substanceId, createRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.isDuplicate()).isTrue();
        assertThat(response.duplicateRestrictions()).hasSize(1);
        assertThat(response.duplicateRestrictions().get(0).id()).isEqualTo(restrictionId);
        assertThat(response.message()).contains("Found 1 duplicate");
    }

    @Test
    @DisplayName("CopyRestrictions succeeds for all targets")
    void copy_succeedsForAllTargets_when_noConflicts() {
        // Given
        UUID targetId1 = UUID.randomUUID();
        UUID targetId2 = UUID.randomUUID();
        UUID createdId1 = UUID.randomUUID();
        UUID createdId2 = UUID.randomUUID();

        Substance target1 = new Substance();
        target1.setId(targetId1);
        target1.setEuName(testSubstance.getEuName());

        Substance target2 = new Substance();
        target2.setId(targetId2);
        target2.setEuName(testSubstance.getEuName());

        SubstanceRestriction saved1 = SubstanceRestriction.builder().id(createdId1).build();
        SubstanceRestriction saved2 = SubstanceRestriction.builder().id(createdId2).build();

        CopySubstanceRestrictionsRequest copyRequest =
                new CopySubstanceRestrictionsRequest(List.of(restrictionId), List.of(targetId1, targetId2));

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceRestrictionRepository.findByIdAndSubstanceId(restrictionId, substanceId))
                .thenReturn(Optional.of(testRestriction));
        when(substanceRepository.findAllById(anyList())).thenReturn(List.of(target1, target2));
        when(substanceRestrictionRepository.findAllPotentialDuplicates(any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(substanceRestrictionRepository.saveAll(anyList())).thenReturn(List.of(saved1, saved2));

        // When
        CopySubstanceRestrictionResponse response = service.copy(substanceId, copyRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.createdRestrictionIds()).hasSize(2);
        assertThat(response.createdRestrictionIds()).containsExactly(createdId1, createdId2);
        verify(substanceRestrictionRepository, times(1)).saveAll(anyList());
    }

    @Test
    @DisplayName("CopyRestrictions throws exception on duplicate")
    void copy_throwsException_when_duplicateDetected() {
        // Given
        UUID targetId1 = UUID.randomUUID();
        UUID targetId2 = UUID.randomUUID();

        Substance target1 = new Substance();
        target1.setId(targetId1);
        target1.setEuName(testSubstance.getEuName());

        Substance target2 = new Substance();
        target2.setId(targetId2);
        target2.setEuName(testSubstance.getEuName());

        CopySubstanceRestrictionsRequest copyRequest =
                new CopySubstanceRestrictionsRequest(List.of(restrictionId), List.of(targetId1, targetId2));

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceRestrictionRepository.findByIdAndSubstanceId(restrictionId, substanceId))
                .thenReturn(Optional.of(testRestriction));
        when(substanceRepository.findAllById(anyList())).thenReturn(List.of(target1, target2));

        // First target succeeds, second target has duplicate
        when(substanceRestrictionRepository.findAllPotentialDuplicates(eq(targetId1), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(substanceRestrictionRepository.findAllPotentialDuplicates(eq(targetId2), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(List.of(testRestriction));

        // When/Then - Should throw DuplicateSubstanceRestrictionException on second target (before save)
        assertThatThrownBy(() -> service.copy(substanceId, copyRequest))
                .isInstanceOf(DuplicateSubstanceRestrictionException.class).satisfies(ex -> {
                    DuplicateSubstanceRestrictionException duplicateEx = (DuplicateSubstanceRestrictionException) ex;
                    assertThat(duplicateEx.hasDuplicateRestrictions()).isTrue();
                    assertThat(duplicateEx.getDuplicateRestrictions()).hasSize(1);
                    assertThat(duplicateEx.getDuplicateCount()).isEqualTo(1);
                });

        // No saves should happen because duplicate check happens before saveAll
        verify(substanceRestrictionRepository, never()).saveAll(anyList());
    }
}
