package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpecRowControlledValue;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.CreateSpecRowRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.CreateSpecVersionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecRowResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.SpecVersionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.spec.UpdateSpecRowRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationRowRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationVersionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialSpecificationService Unit Tests")
class RawMaterialSpecificationServiceTest {

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private RawMaterialSpecificationVersionRepository versionRepository;

    @Mock
    private RawMaterialSpecificationRowRepository rowRepository;

    @Mock
    private AnalysisDefinitionRepository analysisDefinitionRepository;

    @Mock
    private UnitRepository unitRepository;

    @InjectMocks
    private RawMaterialSpecificationService service;

    private UUID rawMaterialId;
    private UUID versionId;
    private UUID rowId;
    private UUID definitionId;
    private UUID unitId;
    private RawMaterialSpecificationVersion version;

    @BeforeEach
    void setUp() {
        rawMaterialId = UUID.randomUUID();
        versionId = UUID.randomUUID();
        rowId = UUID.randomUUID();
        definitionId = UUID.randomUUID();
        unitId = UUID.randomUUID();

        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).build();
        version = RawMaterialSpecificationVersion.builder().id(versionId).rawMaterial(rawMaterial).versionNumber(1)
                .build();
    }

    private AnalysisDefinition numericDefinition(boolean hasUnit) {
        return AnalysisDefinition.builder().id(definitionId).name("pH").resultType(AnalysisResultType.NUMERIC)
                .hasUnit(hasUnit).active(true).build();
    }

    private AnalysisDefinition textControlledDefinition() {
        return AnalysisDefinition.builder().id(definitionId).name("Appearance")
                .resultType(AnalysisResultType.TEXT_CONTROLLED).hasUnit(false).active(true).build();
    }

    // =========================================================================
    // addRow - unit validation
    // =========================================================================

    @Test
    @DisplayName("addRow requires a unit when the definition has hasUnit = true")
    void addRow_throwsBusinessRuleException_whenUnitRequiredButMissing() {
        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(numericDefinition(true)));

        CreateSpecRowRequest request =
                new CreateSpecRowRequest(definitionId, null, java.math.BigDecimal.ONE, null, null, null, null, null,
                        null, null);

        assertThatThrownBy(() -> service.addRow(rawMaterialId, versionId, request))
                .isInstanceOf(BusinessRuleException.class);
        verify(rowRepository, never()).save(any());
    }

    @Test
    @DisplayName("addRow rejects a unit when the definition has hasUnit = false")
    void addRow_throwsBusinessRuleException_whenUnitSubmittedButNotAllowed() {
        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(numericDefinition(false)));

        CreateSpecRowRequest request =
                new CreateSpecRowRequest(definitionId, null, java.math.BigDecimal.ONE, null, null, null, null, null,
                        unitId, null);

        assertThatThrownBy(() -> service.addRow(rawMaterialId, versionId, request))
                .isInstanceOf(BusinessRuleException.class);
        verify(rowRepository, never()).save(any());
    }

    @Test
    @DisplayName("addRow resolves and saves the unit when the definition requires one")
    void addRow_savesUnit_whenDefinitionRequiresOne() {
        AnalysisDefinition definition = numericDefinition(true);
        Unit unit = Unit.builder().id(unitId).code("PH_UNIT").build();

        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(definition));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit));
        when(rowRepository.save(any(RawMaterialSpecificationRow.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateSpecRowRequest request = new CreateSpecRowRequest(definitionId, null, java.math.BigDecimal.ONE, null,
                null, null, null, null, unitId, null);

        SpecRowResponse response = service.addRow(rawMaterialId, versionId, request);

        assertThat(response.unitId()).isEqualTo(unitId);
        assertThat(response.unitCode()).isEqualTo("PH_UNIT");
    }

    @Test
    @DisplayName("addRow throws when the submitted unit does not exist")
    void addRow_throwsResourceNotFoundException_whenUnitMissing() {
        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(numericDefinition(true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.empty());

        CreateSpecRowRequest request =
                new CreateSpecRowRequest(definitionId, null, java.math.BigDecimal.ONE, null, null, null, null, null,
                        unitId, null);

        assertThatThrownBy(() -> service.addRow(rawMaterialId, versionId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(rowRepository, never()).save(any());
    }

    // =========================================================================
    // addRow - one analysis definition per version
    // =========================================================================

    @Test
    @DisplayName("addRow rejects a second row for an analysis definition already in the version")
    void addRow_throwsDuplicateResourceException_whenDefinitionAlreadyInVersion() {
        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(numericDefinition(false)));
        when(rowRepository.existsByVersionIdAndAnalysisDefinitionId(versionId, definitionId)).thenReturn(true);

        CreateSpecRowRequest request = new CreateSpecRowRequest(definitionId, null, java.math.BigDecimal.ONE, null,
                null, null, null, null, null, null);

        assertThatThrownBy(() -> service.addRow(rawMaterialId, versionId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasFieldOrPropertyWithValue("messageKey", "exception.spec.row.analysis.definition.duplicate");
        verify(rowRepository, never()).save(any());
    }

    @Test
    @DisplayName("addRow accepts a different analysis definition in the same version")
    void addRow_savesRow_whenDifferentDefinitionInSameVersion() {
        UUID otherDefinitionId = UUID.randomUUID();
        AnalysisDefinition otherDefinition = AnalysisDefinition.builder().id(otherDefinitionId).name("Density")
                .resultType(AnalysisResultType.NUMERIC).hasUnit(false).active(true).build();

        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(otherDefinitionId)).thenReturn(Optional.of(otherDefinition));
        when(rowRepository.existsByVersionIdAndAnalysisDefinitionId(versionId, otherDefinitionId)).thenReturn(false);
        when(rowRepository.save(any(RawMaterialSpecificationRow.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateSpecRowRequest request = new CreateSpecRowRequest(otherDefinitionId, null, java.math.BigDecimal.ONE, null,
                null, null, null, null, null, null);

        SpecRowResponse response = service.addRow(rawMaterialId, versionId, request);

        assertThat(response.analysisDefinitionId()).isEqualTo(otherDefinitionId);
        verify(rowRepository).save(any(RawMaterialSpecificationRow.class));
    }

    @Test
    @DisplayName("addRow accepts the same analysis definition in a different version")
    void addRow_savesRow_whenSameDefinitionInDifferentVersion() {
        UUID otherVersionId = UUID.randomUUID();
        RawMaterialSpecificationVersion otherVersion = RawMaterialSpecificationVersion.builder().id(otherVersionId)
                .rawMaterial(RawMaterial.builder().id(rawMaterialId).build()).versionNumber(2).build();

        when(versionRepository.existsByIdAndRawMaterialId(otherVersionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(otherVersionId)).thenReturn(Optional.of(otherVersion));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(numericDefinition(false)));
        // The definition is present in `version` but not in `otherVersion` — uniqueness is scoped per version.
        when(rowRepository.existsByVersionIdAndAnalysisDefinitionId(otherVersionId, definitionId)).thenReturn(false);
        when(rowRepository.save(any(RawMaterialSpecificationRow.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateSpecRowRequest request = new CreateSpecRowRequest(definitionId, null, java.math.BigDecimal.ONE, null,
                null, null, null, null, null, null);

        SpecRowResponse response = service.addRow(rawMaterialId, otherVersionId, request);

        assertThat(response.analysisDefinitionId()).isEqualTo(definitionId);
        verify(rowRepository).save(any(RawMaterialSpecificationRow.class));
    }

    // =========================================================================
    // addRow - controlled values validation
    // =========================================================================

    @Test
    @DisplayName("addRow requires at least one controlled value for a TEXT_CONTROLLED definition")
    void addRow_throwsBusinessRuleException_whenControlledValuesMissing() {
        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(textControlledDefinition()));

        CreateSpecRowRequest request = new CreateSpecRowRequest(definitionId, "Clear", null, null, null, null, null,
                null, null, List.of());

        assertThatThrownBy(() -> service.addRow(rawMaterialId, versionId, request))
                .isInstanceOf(BusinessRuleException.class);
        verify(rowRepository, never()).save(any());
    }

    @Test
    @DisplayName("addRow saves controlled values when at least one is submitted")
    void addRow_savesControlledValues_whenAtLeastOneSubmitted() {
        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(analysisDefinitionRepository.findById(definitionId)).thenReturn(Optional.of(textControlledDefinition()));
        when(rowRepository.save(any(RawMaterialSpecificationRow.class))).thenAnswer(invocation -> invocation
                .getArgument(0));

        CreateSpecRowRequest request = new CreateSpecRowRequest(definitionId, "Clear", null, null, null, null, null,
                null, null, List.of("Clear", "Cloudy"));

        SpecRowResponse response = service.addRow(rawMaterialId, versionId, request);

        assertThat(response.controlledValues()).containsExactlyInAnyOrder("Clear", "Cloudy");
    }

    // =========================================================================
    // updateRow - add-only vocabulary enforcement
    // =========================================================================

    @Test
    @DisplayName("updateRow appends new controlled values without touching existing ones")
    void updateRow_appendsNewControlledValues_withoutTouchingExisting() {
        AnalysisDefinition definition = textControlledDefinition();
        RawMaterialSpecificationRow row = RawMaterialSpecificationRow.builder().id(rowId).version(version)
                .analysisDefinition(definition).type("TEXT_CONTROLLED").build();
        SpecRowControlledValue existing =
                SpecRowControlledValue.builder().id(UUID.randomUUID()).specificationRow(row).value("Clear").build();
        row.getControlledValues().add(existing);

        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(rowRepository.existsByIdAndVersionId(rowId, versionId)).thenReturn(true);
        when(rowRepository.findById(rowId)).thenReturn(Optional.of(row));
        when(rowRepository.save(any(RawMaterialSpecificationRow.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateSpecRowRequest request =
                new UpdateSpecRowRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), List.of("Cloudy"));

        SpecRowResponse response = service.updateRow(rawMaterialId, versionId, rowId, request);

        assertThat(response.controlledValues()).containsExactlyInAnyOrder("Clear", "Cloudy");
    }

    @Test
    @DisplayName("updateRow never duplicates an already-existing controlled value")
    void updateRow_doesNotDuplicate_whenValueAlreadyExists() {
        AnalysisDefinition definition = textControlledDefinition();
        RawMaterialSpecificationRow row = RawMaterialSpecificationRow.builder().id(rowId).version(version)
                .analysisDefinition(definition).type("TEXT_CONTROLLED").build();
        SpecRowControlledValue existing =
                SpecRowControlledValue.builder().id(UUID.randomUUID()).specificationRow(row).value("Clear").build();
        row.getControlledValues().add(existing);

        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(rowRepository.existsByIdAndVersionId(rowId, versionId)).thenReturn(true);
        when(rowRepository.findById(rowId)).thenReturn(Optional.of(row));
        when(rowRepository.save(any(RawMaterialSpecificationRow.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateSpecRowRequest request =
                new UpdateSpecRowRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), List.of("Clear"));

        SpecRowResponse response = service.updateRow(rawMaterialId, versionId, rowId, request);

        assertThat(response.controlledValues()).containsExactly("Clear");
    }

    @Test
    @DisplayName("updateRow rejects a submitted unit when the definition does not require one")
    void updateRow_throwsBusinessRuleException_whenUnitSubmittedButNotAllowed() {
        AnalysisDefinition definition = numericDefinition(false);
        RawMaterialSpecificationRow row = RawMaterialSpecificationRow.builder().id(rowId).version(version)
                .analysisDefinition(definition).type("NUMERIC").build();

        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(rowRepository.existsByIdAndVersionId(rowId, versionId)).thenReturn(true);
        when(rowRepository.findById(rowId)).thenReturn(Optional.of(row));

        UpdateSpecRowRequest request = new UpdateSpecRowRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(unitId), List.of());

        assertThatThrownBy(() -> service.updateRow(rawMaterialId, versionId, rowId, request))
                .isInstanceOf(BusinessRuleException.class);
        verify(rowRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateRow does not re-touch the unit when unitId is omitted from the request")
    void updateRow_doesNotTouchUnit_whenUnitIdOmitted() {
        AnalysisDefinition definition = numericDefinition(true);
        Unit existingUnit = Unit.builder().id(unitId).code("PH_UNIT").build();
        RawMaterialSpecificationRow row = RawMaterialSpecificationRow.builder().id(rowId).version(version)
                .analysisDefinition(definition).type("NUMERIC").unit(existingUnit).build();

        when(versionRepository.existsByIdAndRawMaterialId(versionId, rawMaterialId)).thenReturn(true);
        when(versionRepository.findById(versionId)).thenReturn(Optional.of(version));
        when(rowRepository.existsByIdAndVersionId(rowId, versionId)).thenReturn(true);
        when(rowRepository.findById(rowId)).thenReturn(Optional.of(row));
        when(rowRepository.save(any(RawMaterialSpecificationRow.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateSpecRowRequest request = new UpdateSpecRowRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of("comment updated only"),
                Optional.empty(), List.of());

        SpecRowResponse response = service.updateRow(rawMaterialId, versionId, rowId, request);

        assertThat(response.unitId()).isEqualTo(unitId);
        verify(unitRepository, never()).findById(any());
    }

    // =========================================================================
    // createVersion - copy bug fix (unit + vocabulary deep-copy)
    // =========================================================================

    @Test
    @DisplayName("createVersion copies unitId and deep-copies vocabulary from the source version's rows")
    void createVersion_copiesUnitAndVocabulary_fromSourceRows() {
        UUID sourceVersionId = UUID.randomUUID();
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).build();
        RawMaterialSpecificationVersion sourceVersion = RawMaterialSpecificationVersion.builder().id(sourceVersionId)
                .rawMaterial(rawMaterial).versionNumber(1).build();

        AnalysisDefinition definition = textControlledDefinition();
        Unit unit = Unit.builder().id(unitId).code("PH_UNIT").build();

        RawMaterialSpecificationRow sourceRow = RawMaterialSpecificationRow.builder().id(rowId).version(sourceVersion)
                .analysisDefinition(definition).type("TEXT_CONTROLLED").unit(unit).build();
        SpecRowControlledValue sourceValue = SpecRowControlledValue.builder().id(UUID.randomUUID())
                .specificationRow(sourceRow).value("Clear").build();
        sourceRow.getControlledValues().add(sourceValue);
        sourceVersion.getRows().add(sourceRow);

        when(rawMaterialRepository.findById(rawMaterialId)).thenReturn(Optional.of(rawMaterial));
        when(versionRepository.findMaxVersionNumberByRawMaterialId(rawMaterialId)).thenReturn(Optional.of(1));
        when(versionRepository.findById(sourceVersionId)).thenReturn(Optional.of(sourceVersion));
        when(versionRepository.save(any(RawMaterialSpecificationVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SpecVersionResponse response =
                service.createVersion(rawMaterialId, new CreateSpecVersionRequest(sourceVersionId));

        assertThat(response.rows()).hasSize(1);
        SpecRowResponse copiedRow = response.rows().get(0);
        assertThat(copiedRow.unitId()).isEqualTo(unitId);
        assertThat(copiedRow.controlledValues()).containsExactly("Clear");
    }

    @Test
    @DisplayName("createVersion starts empty when no source version is given")
    void createVersion_startsEmpty_whenNoSourceVersionGiven() {
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).build();
        when(rawMaterialRepository.findById(rawMaterialId)).thenReturn(Optional.of(rawMaterial));
        when(versionRepository.findMaxVersionNumberByRawMaterialId(rawMaterialId)).thenReturn(Optional.empty());
        when(versionRepository.save(any(RawMaterialSpecificationVersion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SpecVersionResponse response = service.createVersion(rawMaterialId, null);

        assertThat(response.rows()).isEmpty();
        assertThat(response.versionNumber()).isEqualTo(1);
    }
}
