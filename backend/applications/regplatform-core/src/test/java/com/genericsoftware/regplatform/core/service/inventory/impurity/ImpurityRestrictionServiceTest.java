package com.genericsoftware.regplatform.core.service.inventory.impurity;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ConcentrationValueDto;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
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
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImpurityRestrictionService Unit Tests")
class ImpurityRestrictionServiceTest {

    @Mock
    private ImpurityRestrictionRepository restrictionRepository;

    @Mock
    private ImpurityRepository impurityRepository;

    @Mock
    private RestrictionListRepository restrictionListRepository;

    @Mock
    private SubstanceApplicationAndUseRepository applicationRepository;

    @InjectMocks
    private ImpurityRestrictionService impurityRestrictionService;

    private Impurity createImpurityWithCasNumber(UUID id, String name, String casNumberValue) {
        Impurity impurity = Impurity.builder().id(id).name(name).casNumbers(new ArrayList<>()).build();
        if (casNumberValue != null) {
            com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber casNumber =
                    com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber.builder()
                            .value(casNumberValue).build();
            ImpurityCasNumber casNum = ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
            impurity.getCasNumbers().add(casNum);
        }
        return impurity;
    }

    @Test
    @DisplayName("Should create restriction successfully in simplified mode")
    void create_returnsRestrictionResponse_when_simplifiedMode() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionListId = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", "7439-92-1");

        RestrictionList restrictionList = RestrictionList.builder().id(restrictionListId).name("IFRA 50th Amendment")
                .description("IFRA Standards 50th Amendment").build();

        CreateImpurityRestrictionRequest request = new CreateImpurityRestrictionRequest(restrictionListId, null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        ImpurityRestriction restriction = ImpurityRestriction.builder().id(UUID.randomUUID()).impurity(impurity)
                .restrictionList(restrictionList).maxConcentrationValue(new BigDecimal("100.00"))
                .maxConcentrationUnit(ConcentrationUnit.PPM).build();

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(impurity));
        when(restrictionListRepository.findById(restrictionListId)).thenReturn(Optional.of(restrictionList));
        when(restrictionRepository.existsByImpurityIdAndRestrictionListId(impurityId, restrictionListId))
                .thenReturn(false);
        when(restrictionRepository.save(any(ImpurityRestriction.class))).thenReturn(restriction);

        // When
        ImpurityRestrictionResponse response = impurityRestrictionService.create(impurityId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.impurityId()).isEqualTo(impurityId);
        assertThat(response.restrictionList().id()).isEqualTo(restrictionListId);
        verify(impurityRepository).findById(impurityId);
        verify(restrictionListRepository).findById(restrictionListId);
        verify(restrictionRepository).existsByImpurityIdAndRestrictionListId(impurityId, restrictionListId);
        verify(restrictionRepository).save(any(ImpurityRestriction.class));
    }

    @Test
    @DisplayName("Should create restriction successfully in advanced mode with applicationsAndUses")
    void create_returnsRestrictionResponse_when_advancedModeWithApplications() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionListId = UUID.randomUUID();
        UUID appId1 = UUID.randomUUID();
        UUID appId2 = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", "7439-92-1");

        RestrictionList restrictionList =
                RestrictionList.builder().id(restrictionListId).name("IFRA 50th Amendment").build();

        SubstanceApplicationAndUse app1 = SubstanceApplicationAndUse.builder().id(appId1).name("Fine Fragrance")
                .description("Fine Fragrance").build();

        SubstanceApplicationAndUse app2 = SubstanceApplicationAndUse.builder().id(appId2).name("Cosmetic Fragrance")
                .description("Cosmetic Fragrance").build();

        CreateImpurityRestrictionRequest request =
                new CreateImpurityRestrictionRequest(restrictionListId, List.of(appId1, appId2),
                        new ConcentrationValueDto(new BigDecimal("50.00"), ConcentrationUnit.PPM), null);

        ImpurityRestriction restriction = ImpurityRestriction.builder().id(UUID.randomUUID()).impurity(impurity)
                .restrictionList(restrictionList).maxConcentrationValue(new BigDecimal("50.00"))
                .maxConcentrationUnit(ConcentrationUnit.PPM).applications(List.of(app1, app2)).build();

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(impurity));
        when(restrictionListRepository.findById(restrictionListId)).thenReturn(Optional.of(restrictionList));
        when(restrictionRepository.existsByImpurityIdAndRestrictionListId(impurityId, restrictionListId))
                .thenReturn(false);
        when(applicationRepository.findAllById(List.of(appId1, appId2))).thenReturn(List.of(app1, app2));
        when(restrictionRepository.save(any(ImpurityRestriction.class))).thenReturn(restriction);

        // When
        ImpurityRestrictionResponse response = impurityRestrictionService.create(impurityId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.applicationsAndUses()).hasSize(2);
        verify(applicationRepository).findAllById(List.of(appId1, appId2));
        verify(restrictionRepository).save(any(ImpurityRestriction.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when impurity not found")
    void create_throwsResourceNotFoundException_when_impurityNotFound() {
        // Given
        UUID impurityId = UUID.randomUUID();
        CreateImpurityRestrictionRequest request = new CreateImpurityRestrictionRequest(UUID.randomUUID(), null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.create(impurityId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.impurity.not.found.by.id");

        verify(impurityRepository).findById(impurityId);
        verify(restrictionListRepository, never()).findById(any());
        verify(restrictionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restriction list not found")
    void create_throwsResourceNotFoundException_when_restrictionListNotFound() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionListId = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", null);

        CreateImpurityRestrictionRequest request = new CreateImpurityRestrictionRequest(restrictionListId, null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(impurity));
        when(restrictionListRepository.findById(restrictionListId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.create(impurityId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.restriction.list.not.found.by.id");

        verify(restrictionListRepository).findById(restrictionListId);
        verify(restrictionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when restriction already exists")
    void create_throwsDuplicateResourceException_when_restrictionExists() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionListId = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", null);

        RestrictionList restrictionList =
                RestrictionList.builder().id(restrictionListId).name("IFRA 50th Amendment").build();

        CreateImpurityRestrictionRequest request = new CreateImpurityRestrictionRequest(restrictionListId, null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(impurity));
        when(restrictionListRepository.findById(restrictionListId)).thenReturn(Optional.of(restrictionList));
        when(restrictionRepository.existsByImpurityIdAndRestrictionListId(impurityId, restrictionListId))
                .thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.create(impurityId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("exception.duplicate.impurity.restriction");

        verify(restrictionRepository).existsByImpurityIdAndRestrictionListId(impurityId, restrictionListId);
        verify(restrictionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when application not found")
    void create_throwsResourceNotFoundException_when_applicationNotFound() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionListId = UUID.randomUUID();
        UUID appId1 = UUID.randomUUID();
        UUID appId2 = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", null);

        RestrictionList restrictionList =
                RestrictionList.builder().id(restrictionListId).name("IFRA 50th Amendment").build();

        SubstanceApplicationAndUse app1 =
                SubstanceApplicationAndUse.builder().id(appId1).name("Fine Fragrance").build();

        CreateImpurityRestrictionRequest request =
                new CreateImpurityRestrictionRequest(restrictionListId, List.of(appId1, appId2),
                        new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(impurity));
        when(restrictionListRepository.findById(restrictionListId)).thenReturn(Optional.of(restrictionList));
        when(restrictionRepository.existsByImpurityIdAndRestrictionListId(impurityId, restrictionListId))
                .thenReturn(false);
        when(applicationRepository.findAllById(List.of(appId1, appId2))).thenReturn(List.of(app1)); // Only 1 found

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.create(impurityId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.application.not.found.by.id");

        verify(applicationRepository).findAllById(List.of(appId1, appId2));
        verify(restrictionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should find all restrictions for impurity with pagination")
    void findAllByImpurityId_returnsRestrictionPage_when_restrictionsExist() {
        // Given
        UUID impurityId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 20);

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", null);

        RestrictionList list1 = RestrictionList.builder().id(UUID.randomUUID()).name("IFRA 50th").build();

        RestrictionList list2 = RestrictionList.builder().id(UUID.randomUUID()).name("CMR Category 1B").build();

        List<ImpurityRestriction> restrictions = List.of(
                ImpurityRestriction.builder().id(UUID.randomUUID()).impurity(impurity).restrictionList(list1)
                        .maxConcentrationValue(new BigDecimal("100.00")).maxConcentrationUnit(ConcentrationUnit.PPM)
                        .build(),
                ImpurityRestriction.builder().id(UUID.randomUUID()).impurity(impurity).restrictionList(list2)
                        .maxConcentrationValue(BigDecimal.ZERO).maxConcentrationUnit(ConcentrationUnit.PPM).build());

        Page<ImpurityRestriction> restrictionsPage = new PageImpl<>(restrictions, pageable, restrictions.size());

        when(restrictionRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(restrictionsPage);

        // When
        Page<ImpurityRestrictionResponse> response = impurityRestrictionService.findAllByImpurityId(impurityId,
                Optional.empty(), Optional.empty(), pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(2);
        assertThat(response.getTotalElements()).isEqualTo(2);
        assertThat(response.getContent().get(0).restrictionList().name()).isEqualTo("IFRA 50th");
        assertThat(response.getContent().get(1).restrictionList().name()).isEqualTo("CMR Category 1B");
        verify(restrictionRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should find restriction by ID successfully")
    void findById_returnsRestrictionResponse_when_restrictionExists() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", null);

        RestrictionList restrictionList = RestrictionList.builder().id(UUID.randomUUID()).name("IFRA 50th").build();

        ImpurityRestriction restriction = ImpurityRestriction.builder().id(restrictionId).impurity(impurity)
                .restrictionList(restrictionList).maxConcentrationValue(new BigDecimal("100.00"))
                .maxConcentrationUnit(ConcentrationUnit.PPM).build();

        when(restrictionRepository.findById(restrictionId)).thenReturn(Optional.of(restriction));

        // When
        ImpurityRestrictionResponse response = impurityRestrictionService.findById(impurityId, restrictionId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(restrictionId);
        assertThat(response.impurityId()).isEqualTo(impurityId);
        verify(restrictionRepository).findById(restrictionId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restriction not found by ID")
    void findById_throwsResourceNotFoundException_when_restrictionNotFound() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        when(restrictionRepository.findById(restrictionId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.findById(impurityId, restrictionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.impurity.restriction.not.found.by.id");

        verify(restrictionRepository).findById(restrictionId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restriction belongs to different impurity")
    void findById_throwsResourceNotFoundException_when_restrictionBelongsToDifferentImpurity() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID differentImpurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        Impurity differentImpurity = createImpurityWithCasNumber(differentImpurityId, "Mercury", null);

        RestrictionList restrictionList = RestrictionList.builder().id(UUID.randomUUID()).name("IFRA 50th").build();

        ImpurityRestriction restriction = ImpurityRestriction.builder().id(restrictionId).impurity(differentImpurity)
                .restrictionList(restrictionList).build();

        when(restrictionRepository.findById(restrictionId)).thenReturn(Optional.of(restriction));

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.findById(impurityId, restrictionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.impurity.restriction.not.found.by.id");

        verify(restrictionRepository).findById(restrictionId);
    }

    @Test
    @DisplayName("Should update restriction successfully")
    void update_returnsUpdatedRestrictionResponse_when_validRequest() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", null);

        RestrictionList restrictionList = RestrictionList.builder().id(UUID.randomUUID()).name("IFRA 50th").build();

        ImpurityRestriction existingRestriction = ImpurityRestriction.builder().id(restrictionId).impurity(impurity)
                .restrictionList(restrictionList).maxConcentrationValue(new BigDecimal("100.00"))
                .maxConcentrationUnit(ConcentrationUnit.PPM).build();

        UpdateImpurityRestrictionRequest request = new UpdateImpurityRestrictionRequest(Optional.empty(),
                Optional.of(new ConcentrationValueDto(new BigDecimal("50.00"), ConcentrationUnit.PPB)),
                Optional.empty());

        when(restrictionRepository.findById(restrictionId)).thenReturn(Optional.of(existingRestriction));
        when(restrictionRepository.save(any(ImpurityRestriction.class))).thenReturn(existingRestriction);

        // When
        ImpurityRestrictionResponse response = impurityRestrictionService.update(impurityId, restrictionId, request);

        // Then
        assertThat(response).isNotNull();
        verify(restrictionRepository).findById(restrictionId);
        verify(restrictionRepository).save(any(ImpurityRestriction.class));
    }

    @Test
    @DisplayName("Should delete restriction successfully")
    void delete_deletesRestriction_when_restrictionExists() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        Impurity impurity = createImpurityWithCasNumber(impurityId, "Lead", null);

        RestrictionList restrictionList = RestrictionList.builder().id(UUID.randomUUID()).name("IFRA 50th").build();

        ImpurityRestriction restriction = ImpurityRestriction.builder().id(restrictionId).impurity(impurity)
                .restrictionList(restrictionList).build();

        when(restrictionRepository.findById(restrictionId)).thenReturn(Optional.of(restriction));

        // When
        impurityRestrictionService.delete(impurityId, restrictionId);

        // Then
        verify(restrictionRepository).findById(restrictionId);
        verify(restrictionRepository).deleteById(restrictionId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent restriction")
    void delete_throwsResourceNotFoundException_when_restrictionNotFound() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        when(restrictionRepository.findById(restrictionId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.delete(impurityId, restrictionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.impurity.restriction.not.found.by.id");

        verify(restrictionRepository).findById(restrictionId);
        verify(restrictionRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting restriction belonging to different impurity")
    void delete_throwsResourceNotFoundException_when_restrictionBelongsToDifferentImpurity() {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID differentImpurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        Impurity differentImpurity = createImpurityWithCasNumber(differentImpurityId, "Mercury", null);

        RestrictionList restrictionList = RestrictionList.builder().id(UUID.randomUUID()).name("IFRA 50th").build();

        ImpurityRestriction restriction = ImpurityRestriction.builder().id(restrictionId).impurity(differentImpurity)
                .restrictionList(restrictionList).build();

        when(restrictionRepository.findById(restrictionId)).thenReturn(Optional.of(restriction));

        // When & Then
        assertThatThrownBy(() -> impurityRestrictionService.delete(impurityId, restrictionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.impurity.restriction.not.found.by.id");

        verify(restrictionRepository).findById(restrictionId);
        verify(restrictionRepository, never()).deleteById(any());
    }
}
