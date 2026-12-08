package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.ImpurityComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.CreateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.ImpurityCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateImpurityCompositionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.ImpurityCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImpurityCompositionService Unit Tests")
class ImpurityCompositionServiceTest {

    @Mock
    private ImpurityCompositionRepository impurityCompositionRepository;

    @Mock
    private RawMaterialCompositionRepository compositionRepository;

    @Mock
    private ImpurityRepository impurityRepository;

    @InjectMocks
    private ImpurityCompositionService impurityCompositionService;

    private static final UUID COMPOSITION_ID = UUID.randomUUID();
    private static final UUID IMPURITY_ID = UUID.randomUUID();
    private static final UUID IMPURITY_COMPOSITION_ID = UUID.randomUUID();
    private static final String CREATED_BY = "testuser";

    private RawMaterialComposition createComposition() {
        return RawMaterialComposition.builder().id(COMPOSITION_ID).versionNumber(1)
                .impurityCompositions(new ArrayList<>()).build();
    }

    private Impurity createImpurity() {
        Impurity impurity = Impurity.builder().id(IMPURITY_ID).name("Lead").comment("Heavy metal")
                .casNumbers(new ArrayList<>()).restrictions(new ArrayList<>()).build();

        CasNumber casNumber = CasNumber.builder().value("7439-92-1").build();
        ImpurityCasNumber impCasNumber = ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
        impurity.getCasNumbers().add(impCasNumber);

        return impurity;
    }

    private ImpurityComposition createImpurityComposition() {
        RawMaterialComposition composition = createComposition();
        Impurity impurity = createImpurity();

        ImpurityComposition entity = ImpurityComposition.builder().id(IMPURITY_COMPOSITION_ID).composition(composition)
                .impurity(impurity).minConcentration(new BigDecimal("10.5")).maxConcentration(new BigDecimal("50.75"))
                .concentrationUnit(ConcentrationUnit.PPM).comment("Test impurity").build();

        // Set audit fields manually (not part of builder)
        entity.setCreatedBy(CREATED_BY);

        return entity;
    }

    @Test
    @DisplayName("Should add impurity to composition successfully")
    void addImpurityToComposition_returnsResponse_when_validRequest() {
        // Given
        CreateImpurityCompositionRequest request = new CreateImpurityCompositionRequest(IMPURITY_ID,
                new BigDecimal("10.5"), new BigDecimal("50.75"), ConcentrationUnit.PPM, "Test impurity");

        RawMaterialComposition composition = createComposition();
        Impurity impurity = createImpurity();
        ImpurityComposition saved = createImpurityComposition();

        when(compositionRepository.findById(COMPOSITION_ID)).thenReturn(Optional.of(composition));
        when(impurityRepository.findById(IMPURITY_ID)).thenReturn(Optional.of(impurity));
        when(impurityCompositionRepository.existsByCompositionIdAndImpurityId(COMPOSITION_ID, IMPURITY_ID))
                .thenReturn(false);
        when(impurityCompositionRepository.save(any(ImpurityComposition.class))).thenReturn(saved);

        // When
        ImpurityCompositionResponse response =
                impurityCompositionService.addImpurityToComposition(COMPOSITION_ID, request, CREATED_BY);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(IMPURITY_COMPOSITION_ID);
        assertThat(response.impurityId()).isEqualTo(IMPURITY_ID);
        assertThat(response.impurityName()).isEqualTo("Lead");
        assertThat(response.minConcentration()).isEqualTo(new BigDecimal("10.5"));
        assertThat(response.maxConcentration()).isEqualTo(new BigDecimal("50.75"));
        assertThat(response.concentrationUnit()).isEqualTo(ConcentrationUnit.PPM);
        assertThat(response.casNumbers()).containsExactly("7439-92-1");

        verify(compositionRepository).findById(COMPOSITION_ID);
        verify(impurityRepository).findById(IMPURITY_ID);
        verify(impurityCompositionRepository).existsByCompositionIdAndImpurityId(COMPOSITION_ID, IMPURITY_ID);
        verify(impurityCompositionRepository).save(any(ImpurityComposition.class));
    }

    @Test
    @DisplayName("Should throw exception when composition not found")
    void addImpurityToComposition_throwsResourceNotFoundException_when_compositionNotFound() {
        // Given
        CreateImpurityCompositionRequest request = new CreateImpurityCompositionRequest(IMPURITY_ID,
                new BigDecimal("10.5"), new BigDecimal("50.75"), ConcentrationUnit.PPM, null);

        when(compositionRepository.findById(COMPOSITION_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(
                () -> impurityCompositionService.addImpurityToComposition(COMPOSITION_ID, request, CREATED_BY))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(compositionRepository).findById(COMPOSITION_ID);
        verify(impurityRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Should throw exception when impurity not found")
    void addImpurityToComposition_throwsResourceNotFoundException_when_impurityNotFound() {
        // Given
        CreateImpurityCompositionRequest request = new CreateImpurityCompositionRequest(IMPURITY_ID,
                new BigDecimal("10.5"), new BigDecimal("50.75"), ConcentrationUnit.PPM, null);

        RawMaterialComposition composition = createComposition();
        when(compositionRepository.findById(COMPOSITION_ID)).thenReturn(Optional.of(composition));
        when(impurityRepository.findById(IMPURITY_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(
                () -> impurityCompositionService.addImpurityToComposition(COMPOSITION_ID, request, CREATED_BY))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(compositionRepository).findById(COMPOSITION_ID);
        verify(impurityRepository).findById(IMPURITY_ID);
        verify(impurityCompositionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when impurity already exists in composition")
    void addImpurityToComposition_throwsDuplicateResourceException_when_alreadyExists() {
        // Given
        CreateImpurityCompositionRequest request = new CreateImpurityCompositionRequest(IMPURITY_ID,
                new BigDecimal("10.5"), new BigDecimal("50.75"), ConcentrationUnit.PPM, null);

        RawMaterialComposition composition = createComposition();
        Impurity impurity = createImpurity();

        when(compositionRepository.findById(COMPOSITION_ID)).thenReturn(Optional.of(composition));
        when(impurityRepository.findById(IMPURITY_ID)).thenReturn(Optional.of(impurity));
        when(impurityCompositionRepository.existsByCompositionIdAndImpurityId(COMPOSITION_ID, IMPURITY_ID))
                .thenReturn(true);

        // When & Then
        assertThatThrownBy(
                () -> impurityCompositionService.addImpurityToComposition(COMPOSITION_ID, request, CREATED_BY))
                .isInstanceOf(DuplicateResourceException.class);

        verify(compositionRepository).findById(COMPOSITION_ID);
        verify(impurityRepository).findById(IMPURITY_ID);
        verify(impurityCompositionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should get impurity composition by ID successfully")
    void getImpurityCompositionById_returnsResponse_when_found() {
        // Given
        ImpurityComposition entity = createImpurityComposition();
        when(impurityCompositionRepository.findById(IMPURITY_COMPOSITION_ID)).thenReturn(Optional.of(entity));

        // When
        ImpurityCompositionResponse response =
                impurityCompositionService.getImpurityCompositionById(IMPURITY_COMPOSITION_ID);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(IMPURITY_COMPOSITION_ID);
        assertThat(response.impurityName()).isEqualTo("Lead");

        verify(impurityCompositionRepository).findById(IMPURITY_COMPOSITION_ID);
    }

    @Test
    @DisplayName("Should throw exception when impurity composition not found")
    void getImpurityCompositionById_throwsResourceNotFoundException_when_notFound() {
        // Given
        when(impurityCompositionRepository.findById(IMPURITY_COMPOSITION_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityCompositionService.getImpurityCompositionById(IMPURITY_COMPOSITION_ID))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(impurityCompositionRepository).findById(IMPURITY_COMPOSITION_ID);
    }

    @Test
    @DisplayName("Should delete impurity composition successfully")
    void deleteImpurityComposition_deletesSuccessfully_when_found() {
        // Given
        when(impurityCompositionRepository.existsById(IMPURITY_COMPOSITION_ID)).thenReturn(true);

        // When
        impurityCompositionService.deleteImpurityComposition(IMPURITY_COMPOSITION_ID);

        // Then
        verify(impurityCompositionRepository).existsById(IMPURITY_COMPOSITION_ID);
        verify(impurityCompositionRepository).deleteById(IMPURITY_COMPOSITION_ID);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent impurity composition")
    void deleteImpurityComposition_throwsResourceNotFoundException_when_notFound() {
        // Given
        when(impurityCompositionRepository.existsById(IMPURITY_COMPOSITION_ID)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> impurityCompositionService.deleteImpurityComposition(IMPURITY_COMPOSITION_ID))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(impurityCompositionRepository).existsById(IMPURITY_COMPOSITION_ID);
        verify(impurityCompositionRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should update impurity composition successfully")
    void updateImpurityComposition_returnsUpdated_when_validRequest() {
        // Given
        ImpurityComposition entity = createImpurityComposition();
        UpdateImpurityCompositionRequest request = new UpdateImpurityCompositionRequest(
                Optional.of(new BigDecimal("20.0")), Optional.of(new BigDecimal("60.0")),
                Optional.of(ConcentrationUnit.PPB), Optional.of("Updated comment"));

        when(impurityCompositionRepository.findById(IMPURITY_COMPOSITION_ID)).thenReturn(Optional.of(entity));
        when(impurityCompositionRepository.save(any(ImpurityComposition.class))).thenReturn(entity);

        // When
        ImpurityCompositionResponse response =
                impurityCompositionService.updateImpurityComposition(IMPURITY_COMPOSITION_ID, request, CREATED_BY);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(IMPURITY_COMPOSITION_ID);
        verify(impurityCompositionRepository).findById(IMPURITY_COMPOSITION_ID);
        verify(impurityCompositionRepository).save(any(ImpurityComposition.class));
    }

    @Test
    @DisplayName("Should get impurities by composition with pagination")
    void getImpuritiesByComposition_returnsPaginated_when_found() {
        // Given
        RawMaterialComposition composition = createComposition();
        ImpurityComposition impurityComposition = createImpurityComposition();
        List<ImpurityComposition> allImpurities = List.of(impurityComposition);
        Pageable pageable = PageRequest.of(0, 20);

        when(compositionRepository.existsById(COMPOSITION_ID)).thenReturn(true);
        when(impurityCompositionRepository.findByCompositionId(COMPOSITION_ID)).thenReturn(allImpurities);

        // When
        Page<ImpurityCompositionResponse> response =
                impurityCompositionService.getImpuritiesByComposition(COMPOSITION_ID, pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).impurityName()).isEqualTo("Lead");

        verify(compositionRepository).existsById(COMPOSITION_ID);
        verify(impurityCompositionRepository).findByCompositionId(COMPOSITION_ID);
    }

    @Test
    @DisplayName("Should throw exception when composition not found during get impurities")
    void getImpuritiesByComposition_throwsResourceNotFoundException_when_compositionNotFound() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        when(compositionRepository.existsById(COMPOSITION_ID)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> impurityCompositionService.getImpuritiesByComposition(COMPOSITION_ID, pageable))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(compositionRepository).existsById(COMPOSITION_ID);
        verify(impurityCompositionRepository, never()).findByCompositionId(any());
    }
}
