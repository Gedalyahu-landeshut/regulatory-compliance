package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import com.genericsoftware.regplatform.core.dto.project.ProjectCodeSuggestionResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulationProductTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectCodeService Unit Tests")
class ProjectCodeServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private FormulationProductTypeRepository formulationProductTypeRepository;

    @InjectMocks
    private ProjectCodeService service;

    @Test
    @DisplayName("suggestCode uses the floor of 5235 when no projects exist")
    void suggestCode_usesFloor_when_noProjectsExist() {
        when(projectRepository.findCodesByCodeStartingWithIgnoreCase("PRJ")).thenReturn(List.of());

        ProjectCodeSuggestionResponse result = service.suggestCode(null);

        assertThat(result.code()).isEqualTo("PRJ5235");
    }

    @Test
    @DisplayName("suggestCode increments past the highest existing code number")
    void suggestCode_incrementsPastHighestExisting() {
        when(projectRepository.findCodesByCodeStartingWithIgnoreCase("PRJ"))
                .thenReturn(List.of("PRJ5235MA", "PRJ5240", "PRJ5238LL"));

        ProjectCodeSuggestionResponse result = service.suggestCode(null);

        assertThat(result.code()).isEqualTo("PRJ5241");
    }

    @Test
    @DisplayName("suggestCode does not drop below the floor even if all existing codes are below it")
    void suggestCode_neverBelowFloor_when_existingCodesAreLow() {
        when(projectRepository.findCodesByCodeStartingWithIgnoreCase("PRJ")).thenReturn(List.of("PRJ0001"));

        ProjectCodeSuggestionResponse result = service.suggestCode(null);

        assertThat(result.code()).isEqualTo("PRJ5235");
    }

    @Test
    @DisplayName("suggestCode appends the galenic code suffix when a product type is selected")
    void suggestCode_appendsGalenicCode_when_productTypeSelected() {
        UUID productTypeId = UUID.randomUUID();
        FormulationProductType mascara = FormulationProductType.builder().id(productTypeId).name("Mascara")
                .galenicCode("MA").active(true).build();
        when(projectRepository.findCodesByCodeStartingWithIgnoreCase("PRJ")).thenReturn(List.of());
        when(formulationProductTypeRepository.findById(productTypeId)).thenReturn(Optional.of(mascara));

        ProjectCodeSuggestionResponse result = service.suggestCode(productTypeId);

        assertThat(result.code()).isEqualTo("PRJ5235MA");
    }

    @Test
    @DisplayName("suggestCode omits the suffix when the selected product type has no galenic code")
    void suggestCode_omitsSuffix_when_productTypeHasNoGalenicCode() {
        UUID productTypeId = UUID.randomUUID();
        FormulationProductType noCode = FormulationProductType.builder().id(productTypeId).name("Generic")
                .galenicCode(null).active(true).build();
        when(projectRepository.findCodesByCodeStartingWithIgnoreCase("PRJ")).thenReturn(List.of());
        when(formulationProductTypeRepository.findById(productTypeId)).thenReturn(Optional.of(noCode));

        ProjectCodeSuggestionResponse result = service.suggestCode(productTypeId);

        assertThat(result.code()).isEqualTo("PRJ5235");
    }

    @Test
    @DisplayName("suggestCode throws ResourceNotFoundException when the product type does not exist")
    void suggestCode_throwsNotFound_when_productTypeMissing() {
        UUID productTypeId = UUID.randomUUID();
        when(formulationProductTypeRepository.findById(productTypeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.suggestCode(productTypeId)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("suggestCode ignores malformed existing codes that don't match the PRJ#### pattern")
    void suggestCode_ignoresMalformedCodes() {
        when(projectRepository.findCodesByCodeStartingWithIgnoreCase("PRJ")).thenReturn(List.of("PRJABCD", "PRJ12"));

        ProjectCodeSuggestionResponse result = service.suggestCode(null);

        assertThat(result.code()).isEqualTo("PRJ5235");
    }
}
