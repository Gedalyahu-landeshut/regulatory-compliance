package com.genericsoftware.regplatform.core.service.inventory.substance;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAlias;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceAliasRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasAssignmentRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasTypeWithValuesResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceAliasesRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAliasTypeRepository;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Unit tests for SubstanceAliasService.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceAliasService Unit Tests")
class SubstanceAliasServiceTest {

    @Mock
    private SubstanceAliasRepository substanceAliasRepository;

    @Mock
    private SubstanceRepository substanceRepository;

    @Mock
    private SubstanceAliasTypeRepository aliasTypeRepository;

    @Mock
    private InciRepository inciRepository;

    @InjectMocks
    private SubstanceAliasService service;

    private UUID substanceId;
    private UUID aliasTypeId;
    private UUID inciId;
    private Substance substance;
    private SubstanceAliasType aliasType;
    private Inci inci;
    private SubstanceAlias alias;

    @BeforeEach
    void setUp() {
        substanceId = UUID.randomUUID();
        aliasTypeId = UUID.randomUUID();
        inciId = UUID.randomUUID();

        Inci euInci = Inci.builder().id(UUID.randomUUID()).name("AQUA").build();
        Inci usInci = Inci.builder().id(UUID.randomUUID()).name("WATER").build();
        substance = Substance.builder().id(substanceId).euName(euInci).usName(usInci).build();

        aliasType = SubstanceAliasType.builder().id(aliasTypeId).name("Trade Name").build();

        inci = Inci.builder().id(inciId).name("GLYCERIN").build();

        alias = SubstanceAlias.builder().id(UUID.randomUUID()).substance(substance).aliasType(aliasType).inci(inci)
                .build();
    }

    @Test
    @DisplayName("Should add alias when substance, alias type, and INCI exist")
    void testAddAliasSuccess() {
        // Given
        CreateSubstanceAliasRequest request = new CreateSubstanceAliasRequest(substanceId, aliasTypeId, inciId);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(aliasTypeRepository.findById(aliasTypeId)).thenReturn(Optional.of(aliasType));
        when(inciRepository.findById(inciId)).thenReturn(Optional.of(inci));
        when(substanceAliasRepository.existsBySubstanceIdAndAliasTypeIdAndInciId(substanceId, aliasTypeId, inciId))
                .thenReturn(false);
        when(substanceAliasRepository.save(any(SubstanceAlias.class))).thenReturn(alias);

        // When
        SubstanceAliasResponse response = service.addAlias(substanceId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(alias.getId());
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.aliasTypeId()).isEqualTo(aliasTypeId);
        verify(substanceRepository).findById(substanceId);
        verify(aliasTypeRepository).findById(aliasTypeId);
        verify(inciRepository).findById(inciId);
        verify(substanceAliasRepository).save(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during add")
    void testAddAliasSubstanceNotFound() {
        // Given
        CreateSubstanceAliasRequest request = new CreateSubstanceAliasRequest(substanceId, aliasTypeId, inciId);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.addAlias(substanceId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).save(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when alias type not found during add")
    void testAddAliasAliasTypeNotFound() {
        // Given
        CreateSubstanceAliasRequest request = new CreateSubstanceAliasRequest(substanceId, aliasTypeId, inciId);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(aliasTypeRepository.findById(aliasTypeId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.addAlias(substanceId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).save(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when INCI not found during add")
    void testAddAliasInciNotFound() {
        // Given
        CreateSubstanceAliasRequest request = new CreateSubstanceAliasRequest(substanceId, aliasTypeId, inciId);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(aliasTypeRepository.findById(aliasTypeId)).thenReturn(Optional.of(aliasType));
        when(inciRepository.findById(inciId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.addAlias(substanceId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).save(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when alias already exists")
    void testAddAliasDuplicate() {
        // Given
        CreateSubstanceAliasRequest request = new CreateSubstanceAliasRequest(substanceId, aliasTypeId, inciId);
        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(aliasTypeRepository.findById(aliasTypeId)).thenReturn(Optional.of(aliasType));
        when(inciRepository.findById(inciId)).thenReturn(Optional.of(inci));
        when(substanceAliasRepository.existsBySubstanceIdAndAliasTypeIdAndInciId(substanceId, aliasTypeId, inciId))
                .thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.addAlias(substanceId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(substanceAliasRepository, never()).save(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should return all aliases for substance")
    void testGetAliasesBySubstanceSuccess() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceId(substanceId)).thenReturn(List.of(alias));

        // When
        List<SubstanceAliasResponse> aliases = service.getAliasesBySubstance(substanceId);

        // Then
        assertThat(aliases).hasSize(1);
        assertThat(aliases.get(0).id()).isEqualTo(alias.getId());
        verify(substanceRepository).existsById(substanceId);
        verify(substanceAliasRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during get")
    void testGetAliasesBySubstanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.getAliasesBySubstance(substanceId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).findBySubstanceId(any());
    }

    @Test
    @DisplayName("Should return empty list when substance has no aliases")
    void testGetAliasesBySubstanceEmpty() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceId(substanceId)).thenReturn(List.of());

        // When
        List<SubstanceAliasResponse> aliases = service.getAliasesBySubstance(substanceId);

        // Then
        assertThat(aliases).isEmpty();
        verify(substanceRepository).existsById(substanceId);
        verify(substanceAliasRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should remove alias successfully")
    void testRemoveAliasSuccess() {
        // Given
        UUID aliasId = alias.getId();
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceIdAndId(substanceId, aliasId)).thenReturn(Optional.of(alias));

        // When
        service.removeAlias(substanceId, aliasId);

        // Then
        verify(substanceRepository).existsById(substanceId);
        verify(substanceAliasRepository).findBySubstanceIdAndId(substanceId, aliasId);
        verify(substanceAliasRepository).delete(alias);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found during remove")
    void testRemoveAliasSubstanceNotFound() {
        // Given
        UUID aliasId = alias.getId();
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.removeAlias(substanceId, aliasId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).delete(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when alias not found during remove")
    void testRemoveAliasAliasNotFound() {
        // Given
        UUID aliasId = UUID.randomUUID();
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceIdAndId(substanceId, aliasId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.removeAlias(substanceId, aliasId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).delete(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should return all alias types with multiple INCI values for one type")
    void testGetAllAliasTypesWithSubstanceValuesMultipleInciPerType() {
        // Given
        SubstanceAliasType aliasType1 = SubstanceAliasType.builder().id(aliasTypeId).name("Trade Name").build();
        SubstanceAliasType aliasType2 = SubstanceAliasType.builder().id(UUID.randomUUID()).name("ECHA Name").build();

        Inci inci1 = Inci.builder().id(UUID.randomUUID()).name("GLYCERIN").build();
        Inci inci2 = Inci.builder().id(UUID.randomUUID()).name("PROPYLENE GLYCOL").build();

        SubstanceAlias alias1 = SubstanceAlias.builder().id(UUID.randomUUID()).substance(substance)
                .aliasType(aliasType1).inci(inci1).build();
        SubstanceAlias alias2 = SubstanceAlias.builder().id(UUID.randomUUID()).substance(substance)
                .aliasType(aliasType1).inci(inci2).build();

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceId(substanceId)).thenReturn(List.of(alias1, alias2));
        when(aliasTypeRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(aliasType1, aliasType2)));

        // When
        Page<SubstanceAliasTypeWithValuesResponse> result =
                service.getAllAliasTypesWithSubstanceValues(substanceId, PageRequest.of(0, 20));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.getContent().get(0).aliasType().name()).isEqualTo("Trade Name");
        assertThat(result.getContent().get(0).values()).hasSize(2);
        assertThat(result.getContent().get(1).aliasType().name()).isEqualTo("ECHA Name");
        assertThat(result.getContent().get(1).values()).isEmpty();
        verify(substanceRepository).existsById(substanceId);
        verify(substanceAliasRepository).findBySubstanceId(substanceId);
        verify(aliasTypeRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should return empty values list for alias types without assignments")
    void testGetAllAliasTypesWithSubstanceValuesEmptyValues() {
        // Given
        SubstanceAliasType aliasType1 = SubstanceAliasType.builder().id(aliasTypeId).name("Trade Name").build();
        SubstanceAliasType aliasType2 = SubstanceAliasType.builder().id(UUID.randomUUID()).name("ECHA Name").build();

        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceId(substanceId)).thenReturn(List.of());
        when(aliasTypeRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(aliasType1, aliasType2)));

        // When
        Page<SubstanceAliasTypeWithValuesResponse> result =
                service.getAllAliasTypesWithSubstanceValues(substanceId, PageRequest.of(0, 20));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.getContent().get(0).values()).isEmpty();
        assertThat(result.getContent().get(1).values()).isEmpty();
        verify(substanceRepository).existsById(substanceId);
        verify(substanceAliasRepository).findBySubstanceId(substanceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when substance not found for alias types")
    void testGetAllAliasTypesWithSubstanceValuesSubstanceNotFound() {
        // Given
        when(substanceRepository.existsById(substanceId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.getAllAliasTypesWithSubstanceValues(substanceId, PageRequest.of(0, 20)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).findBySubstanceId(any(UUID.class));
        verify(aliasTypeRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should create new alias assignment when not exists")
    void testUpdateAllAliasesCreateNewAssignment() {
        // Given
        Inci inci2 = Inci.builder().id(UUID.randomUUID()).name("PROPYLENE GLYCOL").build();
        var request = new UpdateSubstanceAliasesRequest(
                List.of(new SubstanceAliasAssignmentRequest(aliasTypeId, inci2.getId())));

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceAliasRepository.findBySubstanceIdAndAliasTypeId(substanceId, aliasTypeId))
                .thenReturn(Optional.empty());
        when(aliasTypeRepository.findById(aliasTypeId)).thenReturn(Optional.of(aliasType));
        when(inciRepository.findById(inci2.getId())).thenReturn(Optional.of(inci2));
        when(substanceAliasRepository.save(any(SubstanceAlias.class))).thenReturn(SubstanceAlias.builder()
                .id(UUID.randomUUID()).substance(substance).aliasType(aliasType).inci(inci2).build());

        // Mock for the final getAllAliasTypesWithSubstanceValues() call
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceId(substanceId)).thenReturn(List.of());
        when(aliasTypeRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(aliasType)));

        // When
        service.updateAllAliases(substanceId, request, PageRequest.of(0, 20));

        // Then
        verify(substanceAliasRepository).save(any(SubstanceAlias.class));
    }

    @Test
    @DisplayName("Should update existing alias assignment with new INCI")
    void testUpdateAllAliasesUpdateExistingAssignment() {
        // Given
        Inci inci2 = Inci.builder().id(UUID.randomUUID()).name("PROPYLENE GLYCOL").build();
        SubstanceAlias existing = SubstanceAlias.builder().id(UUID.randomUUID()).substance(substance)
                .aliasType(aliasType).inci(inci).build();

        var request = new UpdateSubstanceAliasesRequest(
                List.of(new SubstanceAliasAssignmentRequest(aliasTypeId, inci2.getId())));

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceAliasRepository.findBySubstanceIdAndAliasTypeId(substanceId, aliasTypeId))
                .thenReturn(Optional.of(existing));
        when(aliasTypeRepository.findById(aliasTypeId)).thenReturn(Optional.of(aliasType));
        when(inciRepository.findById(inci2.getId())).thenReturn(Optional.of(inci2));
        when(substanceAliasRepository.save(any(SubstanceAlias.class))).thenReturn(existing);

        // Mock for the final getAllAliasTypesWithSubstanceValues() call
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceId(substanceId)).thenReturn(List.of());
        when(aliasTypeRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(aliasType)));

        // When
        service.updateAllAliases(substanceId, request, PageRequest.of(0, 20));

        // Then
        verify(substanceAliasRepository).save(any(SubstanceAlias.class));
        assertThat(existing.getInci()).isEqualTo(inci2);
    }

    @Test
    @DisplayName("Should remove alias assignment when inciId is null")
    void testUpdateAllAliasesRemoveAssignment() {
        // Given
        SubstanceAlias existing = SubstanceAlias.builder().id(UUID.randomUUID()).substance(substance)
                .aliasType(aliasType).inci(inci).build();

        var request =
                new UpdateSubstanceAliasesRequest(List.of(new SubstanceAliasAssignmentRequest(aliasTypeId, null)));

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceAliasRepository.findBySubstanceIdAndAliasTypeId(substanceId, aliasTypeId))
                .thenReturn(Optional.of(existing));

        // Mock for the final getAllAliasTypesWithSubstanceValues() call
        when(substanceRepository.existsById(substanceId)).thenReturn(true);
        when(substanceAliasRepository.findBySubstanceId(substanceId)).thenReturn(List.of());
        when(aliasTypeRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(aliasType)));

        // When
        service.updateAllAliases(substanceId, request, PageRequest.of(0, 20));

        // Then
        verify(substanceAliasRepository).delete(existing);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when INCI not found during update")
    void testUpdateAllAliasesInciNotFound() {
        // Given
        UUID nonExistentInciId = UUID.randomUUID();
        var request = new UpdateSubstanceAliasesRequest(
                List.of(new SubstanceAliasAssignmentRequest(aliasTypeId, nonExistentInciId)));

        when(substanceRepository.findById(substanceId)).thenReturn(Optional.of(substance));
        when(substanceAliasRepository.findBySubstanceIdAndAliasTypeId(substanceId, aliasTypeId))
                .thenReturn(Optional.empty());
        when(aliasTypeRepository.findById(aliasTypeId)).thenReturn(Optional.of(aliasType));
        when(inciRepository.findById(nonExistentInciId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.updateAllAliases(substanceId, request, PageRequest.of(0, 20)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(substanceAliasRepository, never()).save(any(SubstanceAlias.class));
    }
}
