package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisManualVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisRowVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisVerdict;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysis;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysisRow;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAuditEntry;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpecRowControlledValue;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisRowRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.BatchAnalysisRowResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CancelBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.CreateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.analysis.UpdateBatchAnalysisRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationVersionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAuditEntryRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAnalysisTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link BatchAnalysisService} and the QC rules it delegates to.
 *
 * <p>
 * The nested {@code VerdictRules} block is the named requirement from the approved design (§13): the frontend's
 * {@code lib/batch-analysis-verdict.ts} is a ten-branch rules engine that <em>nothing executes</em> — the frontend has
 * no test harness by design — so these are the first executable checks of those rules anywhere. One named case per
 * branch, deliberately not one table-driven case whose failure would name no rule.
 *
 * @since 4.5
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BatchAnalysisService Unit Tests")
class BatchAnalysisServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Mock
    private RawmaterialBatchAnalysisRepository repository;

    @Mock
    private RawmaterialBatchRepository batchRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private RawMaterialSpecificationVersionRepository specVersionRepository;

    @Mock
    private BatchAnalysisTypeRepository analysisTypeRepository;

    @Mock
    private AnalysisDefinitionRepository analysisDefinitionRepository;

    @Mock
    private RawmaterialBatchAuditEntryRepository auditRepository;

    @Mock
    private BatchAuditEventTypeRepository eventTypeRepository;

    @InjectMocks
    private BatchAnalysisService service;

    private UUID batchId;
    private UUID rawMaterialId;
    private UUID specVersionId;
    private UUID phDefinitionId;
    private RawmaterialBatch batch;
    private BatchAnalysisType incomingControl;
    private AnalysisDefinition phDefinition;

    @BeforeEach
    void setUp() {
        batchId = UUID.randomUUID();
        rawMaterialId = UUID.randomUUID();
        specVersionId = UUID.randomUUID();
        phDefinitionId = UUID.randomUUID();

        batch = RawmaterialBatch.builder().id(batchId).rawmaterialId(rawMaterialId).build();
        incomingControl = BatchAnalysisType.builder().id(UUID.randomUUID()).code("INCOMING_CONTROL")
                .label("Incoming control").active(true).build();
        phDefinition = AnalysisDefinition.builder().id(phDefinitionId).name("pH").resultType(AnalysisResultType.NUMERIC)
                .build();
    }

    // =====================================================================
    // Verdict rules (approved design §6, one named case per branch of §13)
    // =====================================================================

    @Nested
    @DisplayName("Verdict rules — one named case per branch of the approved table (§6/§13)")
    class VerdictRules {

        @Test
        @DisplayName("An analysis with no specified rows at all is Incomplete, never Conforming")
        void computeAnalysisVerdict_returnsIncomplete_when_specifiedSetIsEmpty() {
            // Given - the state every V1 specification starts in: a version with zero rows
            List<RawmaterialBatchAnalysisRow> rows = List.of();

            // When & Then - an analysis that measured nothing is not a positive claim of conformity
            assertThat(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(rows))
                    .isEqualTo(BatchAnalysisVerdict.INCOMPLETE);
        }

        @Test
        @DisplayName("An analysis whose every specified row is Not applicable is Incomplete")
        void computeAnalysisVerdict_returnsIncomplete_when_everySpecifiedRowIsNotApplicable() {
            // Given - specified rows carrying no comparable criterion judge nothing
            List<RawmaterialBatchAnalysisRow> rows = List.of(numericRow(true, null, null, null, new BigDecimal("7.0")),
                    numericRow(true, null, null, null, new BigDecimal("3.0")));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(rows))
                    .isEqualTo(BatchAnalysisVerdict.INCOMPLETE);
        }

        @Test
        @DisplayName("A numeric row with no exact value, no minimum and no maximum is Not applicable")
        void computeRowVerdict_returnsNotApplicable_when_numericRowHasNoCriterion() {
            // Given
            RawmaterialBatchAnalysisRow row = numericRow(true, null, null, null, new BigDecimal("42"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row))
                    .isEqualTo(BatchAnalysisRowVerdict.NOT_APPLICABLE);
        }

        @Test
        @DisplayName("A numeric row equal to its exact specification value passes")
        void computeRowVerdict_returnsPass_when_numericMatchesExactSpecValue() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, new BigDecimal("7.0"), null, null, new BigDecimal("7.0"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("A numeric row different from its exact specification value fails")
        void computeRowVerdict_returnsFail_when_numericDiffersFromExactSpecValue() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, new BigDecimal("7.0"), null, null, new BigDecimal("7.1"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("A numeric row inside its minimum-maximum range passes")
        void computeRowVerdict_returnsPass_when_numericInsideMinMaxRange() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, null, new BigDecimal("2400"), new BigDecimal("3200"), new BigDecimal("2800"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("A numeric row outside its minimum-maximum range fails")
        void computeRowVerdict_returnsFail_when_numericOutsideMinMaxRange() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, null, new BigDecimal("2400"), new BigDecimal("3200"), new BigDecimal("3500"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("A numeric row at or above an open-ended minimum passes")
        void computeRowVerdict_returnsPass_when_numericAboveOpenEndedMinimum() {
            // Given - the boundary itself, since the rule is v >= min
            RawmaterialBatchAnalysisRow row = numericRow(true, null, new BigDecimal("95"), null, new BigDecimal("95"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("A numeric row below an open-ended minimum fails")
        void computeRowVerdict_returnsFail_when_numericBelowOpenEndedMinimum() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, null, new BigDecimal("95"), null, new BigDecimal("94.9"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("A numeric row at or below an open-ended maximum passes")
        void computeRowVerdict_returnsPass_when_numericBelowOpenEndedMaximum() {
            // Given - the boundary itself, since the rule is v <= max
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, null, null, new BigDecimal("0.5"), new BigDecimal("0.5"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("A numeric row above an open-ended maximum fails")
        void computeRowVerdict_returnsFail_when_numericAboveOpenEndedMaximum() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, null, null, new BigDecimal("0.5"), new BigDecimal("0.6"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("A numeric row awaiting its result has no verdict yet")
        void computeRowVerdict_returnsNull_when_numericRowHasNoResult() {
            // Given
            RawmaterialBatchAnalysisRow row = numericRow(true, null, new BigDecimal("1"), new BigDecimal("2"), null);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isNull();
        }

        @Test
        @DisplayName("A controlled-text row whose pinned expected value is null is Not applicable")
        void computeRowVerdict_returnsNotApplicable_when_textControlledHasNullExpectedValue() {
            // Given
            RawmaterialBatchAnalysisRow row = textRow(AnalysisResultType.TEXT_CONTROLLED, true, null, "Clear", null);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row))
                    .isEqualTo(BatchAnalysisRowVerdict.NOT_APPLICABLE);
        }

        @Test
        @DisplayName("A controlled-text row equal to its pinned expected value passes")
        void computeRowVerdict_returnsPass_when_textControlledEqualsExpectedValue() {
            // Given
            RawmaterialBatchAnalysisRow row = textRow(AnalysisResultType.TEXT_CONTROLLED, true, "Clear", "Clear", null);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("A controlled-text row different from its pinned expected value fails")
        void computeRowVerdict_returnsFail_when_textControlledDiffersFromExpectedValue() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    textRow(AnalysisResultType.TEXT_CONTROLLED, true, "Clear", "Cloudy", null);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("A free-text row with a manual verdict but a blank result is still awaiting a result")
        void computeRowVerdict_returnsNull_when_textFreeManualVerdictHasBlankResultText() {
            // Given - a Pass on an empty cell is not evidence
            RawmaterialBatchAnalysisRow row =
                    textRow(AnalysisResultType.TEXT_FREE, true, "Conforms", "   ", BatchAnalysisManualVerdict.PASS);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isNull();
        }

        @Test
        @DisplayName("An analysis is never Conforming on a free-text manual Pass with a blank result")
        void computeAnalysisVerdict_neverReturnsConforming_when_textFreeManualPassHasBlankResultText() {
            // Given
            List<RawmaterialBatchAnalysisRow> rows = List
                    .of(textRow(AnalysisResultType.TEXT_FREE, true, "Conforms", "", BatchAnalysisManualVerdict.PASS));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(rows))
                    .isEqualTo(BatchAnalysisVerdict.INCOMPLETE);
        }

        @Test
        @DisplayName("A free-text row with a result and a manual Pass passes")
        void computeRowVerdict_returnsManualPass_when_textFreeHasTextAndManualPass() {
            // Given
            RawmaterialBatchAnalysisRow row = textRow(AnalysisResultType.TEXT_FREE, true, "Conforms",
                    "Slight sediment, acceptable", BatchAnalysisManualVerdict.PASS);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("A free-text row with a result and a manual Fail fails")
        void computeRowVerdict_returnsManualFail_when_textFreeHasTextAndManualFail() {
            // Given
            RawmaterialBatchAnalysisRow row = textRow(AnalysisResultType.TEXT_FREE, true, "Conforms", "Heavy sediment",
                    BatchAnalysisManualVerdict.FAIL);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("A free-text row is judged by its manual verdict alone, never by comparing it to the expected text")
        void computeRowVerdict_ignoresSpecTextValue_when_textFreeManualVerdictDisagreesWithIt() {
            // Given - the result text is character-for-character the expected text, yet the user judged it a failure
            RawmaterialBatchAnalysisRow row = textRow(AnalysisResultType.TEXT_FREE, true, "Conforms", "Conforms",
                    BatchAnalysisManualVerdict.FAIL);

            // When & Then - a string comparison would return PASS here; AC4 says the human decides
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("A free-text row with a result but no manual verdict is still awaiting a verdict")
        void computeRowVerdict_returnsNull_when_textFreeHasTextButNoManualVerdict() {
            // Given
            RawmaterialBatchAnalysisRow row =
                    textRow(AnalysisResultType.TEXT_FREE, true, "Conforms", "Slight sediment", null);

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isNull();
        }

        @Test
        @DisplayName("An unspecified row is Not applicable whatever value it carries")
        void computeRowVerdict_returnsNotApplicable_when_rowIsUnspecified() {
            // Given - a hand-added parameter, absent from the pinned version (AC6)
            RawmaterialBatchAnalysisRow row = numericRow(false, null, null, null, new BigDecimal("99999"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row))
                    .isEqualTo(BatchAnalysisRowVerdict.NOT_APPLICABLE);
        }

        @Test
        @DisplayName("An unspecified row never moves the analysis verdict")
        void computeAnalysisVerdict_ignoresUnspecifiedRows_when_theyWouldOtherwiseFail() {
            // Given - one passing specified row, plus an unspecified row whose value is wildly out of any range
            RawmaterialBatchAnalysisRow passing =
                    numericRow(true, null, new BigDecimal("2400"), new BigDecimal("3200"), new BigDecimal("2500"));
            RawmaterialBatchAnalysisRow unspecified = numericRow(false, null, null, null, new BigDecimal("99999"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(List.of(passing, unspecified)))
                    .isEqualTo(BatchAnalysisVerdict.CONFORMING);
        }

        @Test
        @DisplayName("Incomplete outranks Non-conforming: one failure plus one unresolved row is Incomplete")
        void computeAnalysisVerdict_returnsIncomplete_when_oneRowFailsAndAnotherIsUnresolved() {
            // Given
            RawmaterialBatchAnalysisRow failing =
                    numericRow(true, null, new BigDecimal("2400"), new BigDecimal("3200"), new BigDecimal("100"));
            RawmaterialBatchAnalysisRow unresolved =
                    numericRow(true, null, new BigDecimal("1"), new BigDecimal("2"), null);

            // When & Then - not finished, so it stays editable rather than freezing on a partial picture
            assertThat(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(List.of(failing, unresolved)))
                    .isEqualTo(BatchAnalysisVerdict.INCOMPLETE);
        }

        @Test
        @DisplayName("A single failing specified row makes the analysis Non-conforming")
        void computeAnalysisVerdict_returnsNonConforming_when_oneRowFailsAndTheRestPass() {
            // Given
            RawmaterialBatchAnalysisRow failing =
                    numericRow(true, null, new BigDecimal("2400"), new BigDecimal("3200"), new BigDecimal("100"));
            RawmaterialBatchAnalysisRow passing =
                    numericRow(true, null, new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("1.5"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeAnalysisVerdict(List.of(failing, passing)))
                    .isEqualTo(BatchAnalysisVerdict.NON_CONFORMING);
        }

        @Test
        @DisplayName("AC3: 2305 against bounds 2400-3200 fails")
        void computeRowVerdict_returnsFail_when_ac3ValueIs2305AgainstBounds2400To3200() {
            // Given - the ticket's own worked example, scale 6 on the pinned bounds as numeric(20,6) delivers them
            RawmaterialBatchAnalysisRow row = numericRow(true, null, new BigDecimal("2400.000000"),
                    new BigDecimal("3200.000000"), new BigDecimal("2305"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.FAIL);
        }

        @Test
        @DisplayName("AC3: 2500 against bounds 2400-3200 passes")
        void computeRowVerdict_returnsPass_when_ac3ValueIs2500AgainstBounds2400To3200() {
            // Given
            RawmaterialBatchAnalysisRow row = numericRow(true, null, new BigDecimal("2400.000000"),
                    new BigDecimal("3200.000000"), new BigDecimal("2500"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("An exact numeric match is judged by value, not by scale")
        void computeRowVerdict_returnsPass_when_scaleDiffersButValueMatches() {
            // Given - the pinned value arrives from numeric(20,6) at scale 6, the request value parses at scale 0.
            // BigDecimal.equals compares scale too, so it would return FAIL here; compareTo is the only correct test.
            RawmaterialBatchAnalysisRow row =
                    numericRow(true, new BigDecimal("2500.000000"), null, null, new BigDecimal("2500"));

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.computeRowVerdict(row)).isEqualTo(BatchAnalysisRowVerdict.PASS);
        }

        @Test
        @DisplayName("A cancelled analysis is not frozen, so it can never be treated as settled evidence")
        void isFrozen_returnsFalse_when_analysisIsCancelled() {
            // Given
            RawmaterialBatchAnalysis analysis =
                    RawmaterialBatchAnalysis.builder().cancelled(true).verdict(BatchAnalysisVerdict.CONFORMING).build();

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.isFrozen(analysis)).isFalse();
        }

        @Test
        @DisplayName("An Incomplete analysis is not frozen, so it stays editable")
        void isFrozen_returnsFalse_when_analysisIsIncomplete() {
            // Given
            RawmaterialBatchAnalysis analysis = RawmaterialBatchAnalysis.builder().cancelled(false)
                    .verdict(BatchAnalysisVerdict.INCOMPLETE).build();

            // When & Then
            assertThat(BatchAnalysisVerdictCalculator.isFrozen(analysis)).isFalse();
        }
    }

    // =====================================================================
    // Reads
    // =====================================================================

    @Test
    @DisplayName("Listing analyses for an unknown raw material is a 404")
    void listForRawMaterial_throwsResourceNotFound_when_rawMaterialDoesNotExist() {
        // Given
        when(rawMaterialRepository.existsById(MISSING_ID)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.listForRawMaterial(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).findByRawMaterialId(any(UUID.class));
    }

    // =====================================================================
    // Create — reference resolution and its refusals
    // =====================================================================

    @Test
    @DisplayName("Recording an analysis on an unknown batch is a 404")
    void create_throwsResourceNotFound_when_batchDoesNotExist() {
        // Given
        when(batchRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(MISSING_ID, createRequest("INCOMING_CONTROL", List.of())))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("An unknown analysis type code is a 404")
    void create_throwsResourceNotFound_when_analysisTypeCodeIsUnknown() {
        // Given
        when(batchRepository.findById(batchId)).thenReturn(Optional.of(batch));
        when(analysisTypeRepository.findByCode("STABILITY")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, createRequest("STABILITY", List.of())))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("An inactive analysis type is refused by the reference-data guard")
    void create_throwsBusinessRule_when_analysisTypeIsInactive() {
        // Given
        incomingControl.setActive(false);
        when(batchRepository.findById(batchId)).thenReturn(Optional.of(batch));
        when(analysisTypeRepository.findByCode("INCOMING_CONTROL")).thenReturn(Optional.of(incomingControl));

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, createRequest("INCOMING_CONTROL", List.of())))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any(RawmaterialBatchAnalysis.class));
    }

    @Test
    @DisplayName("An unknown specification version is a 404")
    void create_throwsResourceNotFound_when_specVersionDoesNotExist() {
        // Given
        when(batchRepository.findById(batchId)).thenReturn(Optional.of(batch));
        when(analysisTypeRepository.findByCode("INCOMING_CONTROL")).thenReturn(Optional.of(incomingControl));
        when(specVersionRepository.findById(specVersionId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, createRequest("INCOMING_CONTROL", List.of())))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("A specification version belonging to another raw material is refused")
    void create_throwsBusinessRule_when_specVersionBelongsToAnotherRawMaterial() {
        // Given
        when(batchRepository.findById(batchId)).thenReturn(Optional.of(batch));
        when(analysisTypeRepository.findByCode("INCOMING_CONTROL")).thenReturn(Optional.of(incomingControl));
        when(specVersionRepository.findById(specVersionId))
                .thenReturn(Optional.of(specVersion(UUID.randomUUID(), List.of())));

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, createRequest("INCOMING_CONTROL", List.of())))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    @DisplayName("A foreign specification version is refused before any row is seeded")
    void create_doesNotSeedRows_when_specVersionBelongsToAnotherRawMaterial() {
        // Given - seeding would stamp those foreign criteria onto the analysis permanently, so the ownership check
        // has to happen first
        when(batchRepository.findById(batchId)).thenReturn(Optional.of(batch));
        when(analysisTypeRepository.findByCode("INCOMING_CONTROL")).thenReturn(Optional.of(incomingControl));
        when(specVersionRepository.findById(specVersionId))
                .thenReturn(Optional.of(specVersion(UUID.randomUUID(), List.of(numericSpecRow()))));

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, createRequest("INCOMING_CONTROL", List.of())))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any(RawmaterialBatchAnalysis.class));
    }

    @Test
    @DisplayName("A request reporting the same parameter twice is a 409")
    void create_throwsDuplicateResource_when_twoRowsShareAnAnalysisDefinition() {
        // Given
        when(batchRepository.findById(batchId)).thenReturn(Optional.of(batch));
        when(analysisTypeRepository.findByCode("INCOMING_CONTROL")).thenReturn(Optional.of(incomingControl));
        when(specVersionRepository.findById(specVersionId))
                .thenReturn(Optional.of(specVersion(rawMaterialId, List.of(numericSpecRow()))));

        List<BatchAnalysisRowRequest> rows =
                List.of(new BatchAnalysisRowRequest(phDefinitionId, new BigDecimal("7"), null, null, null),
                        new BatchAnalysisRowRequest(phDefinitionId, new BigDecimal("8"), null, null, null));

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, createRequest("INCOMING_CONTROL", rows)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any(RawmaterialBatchAnalysis.class));
    }

    // =====================================================================
    // Create — seeding and the specification snapshot
    // =====================================================================

    @Test
    @DisplayName("Every row of the pinned version is seeded even when the request reports none of them")
    void create_seedsOneRowPerSpecificationRow_when_requestOmitsThem() {
        // Given
        givenCreatableAnalysis(List.of(numericSpecRow()));

        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest("INCOMING_CONTROL", List.of()));

        // Then - the parameter is present, awaiting its result, and the analysis is Incomplete
        assertThat(response.rows()).hasSize(1);
        assertThat(response.rows().getFirst().specified()).isTrue();
        assertThat(response.rows().getFirst().verdict()).isNull();
        assertThat(response.verdict()).isEqualTo(BatchAnalysisVerdict.INCOMPLETE);
    }

    @Test
    @DisplayName("The pinned criterion is stamped from the specification version, never from the request")
    void create_stampsSpecSnapshotFromPinnedVersion_when_requestSuppliesItsOwnLimits() {
        // Given - the request carries only a measured value; the limits can only come from the version
        givenCreatableAnalysis(List.of(numericSpecRow()));
        List<BatchAnalysisRowRequest> rows =
                List.of(new BatchAnalysisRowRequest(phDefinitionId, new BigDecimal("2500"), null, null, null));

        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest("INCOMING_CONTROL", rows));

        // Then
        BatchAnalysisRowResponse row = response.rows().getFirst();
        assertThat(row.specMinValue()).isEqualByComparingTo("2400");
        assertThat(row.specMaxValue()).isEqualByComparingTo("3200");
        assertThat(row.unitCode()).isEqualTo("kg");
        assertThat(row.specControlledValues()).containsExactly("Clear");
        assertThat(row.verdict()).isEqualTo(BatchAnalysisRowVerdict.PASS);
        assertThat(response.verdict()).isEqualTo(BatchAnalysisVerdict.CONFORMING);
        assertThat(response.specVersionNumber()).isEqualTo(2);
    }

    @Test
    @DisplayName("A text result submitted for a numeric parameter is dropped rather than sent to the CHECK")
    void create_nullsTextValue_when_stampedTypeIsNumeric() {
        // Given - ordinary use: switching versions carries entered values across while the stamped type differs
        givenCreatableAnalysis(List.of(numericSpecRow()));
        List<BatchAnalysisRowRequest> rows = List.of(new BatchAnalysisRowRequest(phDefinitionId, new BigDecimal("2500"),
                "Clear", BatchAnalysisManualVerdict.PASS, "carried over"));

        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest("INCOMING_CONTROL", rows));

        // Then
        BatchAnalysisRowResponse row = response.rows().getFirst();
        assertThat(row.textValue()).isNull();
        assertThat(row.numericValue()).isEqualByComparingTo("2500");
        assertThat(row.comment()).isEqualTo("carried over");
    }

    @Test
    @DisplayName("A manual verdict submitted for a non-free-text parameter is dropped")
    void create_nullsManualVerdict_when_stampedTypeIsNotTextFree() {
        // Given - AC4: TEXT_FREE is the only manually judged type, and TEXT_CONTROLLED is not it
        givenCreatableAnalysis(List.of(controlledTextSpecRow()));
        List<BatchAnalysisRowRequest> rows = List
                .of(new BatchAnalysisRowRequest(phDefinitionId, null, "Clear", BatchAnalysisManualVerdict.PASS, null));

        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest("INCOMING_CONTROL", rows));

        // Then
        BatchAnalysisRowResponse row = response.rows().getFirst();
        assertThat(row.manualVerdict()).isNull();
        assertThat(row.textValue()).isEqualTo("Clear");
        assertThat(row.verdict()).isEqualTo(BatchAnalysisRowVerdict.PASS);
    }

    @Test
    @DisplayName("A parameter absent from the pinned version becomes an unspecified, Not applicable row")
    void create_addsUnspecifiedRow_when_parameterIsAbsentFromPinnedVersion() {
        // Given
        givenCreatableAnalysis(List.of());
        when(analysisDefinitionRepository.findById(phDefinitionId)).thenReturn(Optional.of(phDefinition));
        List<BatchAnalysisRowRequest> rows =
                List.of(new BatchAnalysisRowRequest(phDefinitionId, new BigDecimal("7"), null, null, null));

        // When
        BatchAnalysisResponse response = service.create(batchId, createRequest("INCOMING_CONTROL", rows));

        // Then
        BatchAnalysisRowResponse row = response.rows().getFirst();
        assertThat(row.specified()).isFalse();
        assertThat(row.specMinValue()).isNull();
        assertThat(row.verdict()).isEqualTo(BatchAnalysisRowVerdict.NOT_APPLICABLE);
        // and it cannot make the analysis Conforming on its own
        assertThat(response.verdict()).isEqualTo(BatchAnalysisVerdict.INCOMPLETE);
    }

    @Test
    @DisplayName("An unknown hand-added parameter is a 404")
    void create_throwsResourceNotFound_when_addedParameterDoesNotExist() {
        // Given
        givenCreatableAnalysisWithoutSave(List.of());
        when(analysisDefinitionRepository.findById(MISSING_ID)).thenReturn(Optional.empty());
        List<BatchAnalysisRowRequest> rows =
                List.of(new BatchAnalysisRowRequest(MISSING_ID, new BigDecimal("7"), null, null, null));

        // When & Then
        assertThatThrownBy(() -> service.create(batchId, createRequest("INCOMING_CONTROL", rows)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Recording an analysis writes an ANALYSIS_RECORDED audit entry naming the verdict")
    void create_writesAnalysisRecordedAuditEntry_when_analysisIsCreated() {
        // Given
        givenCreatableAnalysis(List.of(numericSpecRow()));
        givenAuditEventType("ANALYSIS_RECORDED");
        List<BatchAnalysisRowRequest> rows =
                List.of(new BatchAnalysisRowRequest(phDefinitionId, new BigDecimal("2500"), null, null, null));

        // When
        service.create(batchId, createRequest("INCOMING_CONTROL", rows));

        // Then
        ArgumentCaptor<RawmaterialBatchAuditEntry> captor = ArgumentCaptor.forClass(RawmaterialBatchAuditEntry.class);
        verify(auditRepository).save(captor.capture());
        assertThat(captor.getValue().getDescription())
                .isEqualTo("Analysis recorded — 2026-09-04, Incoming control, specification V2, verdict Conforming.");
    }

    // =====================================================================
    // Update — the three refusals
    // =====================================================================

    @Test
    @DisplayName("A frozen analysis is read-only")
    void update_throwsResourceInUse_when_analysisIsFrozen() {
        // Given - AC5: a settled Conforming verdict freezes the evidence
        RawmaterialBatchAnalysis analysis = storedAnalysis(BatchAnalysisVerdict.CONFORMING, false, true);
        when(repository.findById(analysis.getId())).thenReturn(Optional.of(analysis));

        // When & Then
        assertThatThrownBy(() -> service.update(analysis.getId(), updateRequest()))
                .isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).save(any(RawmaterialBatchAnalysis.class));
    }

    @Test
    @DisplayName("An analysis whose pinned specification version was deleted is read-only")
    void update_throwsResourceInUse_when_specVersionPinIsNull() {
        // Given - re-deriving the snapshot would re-stamp criteria this analysis was never judged against
        RawmaterialBatchAnalysis analysis = storedAnalysis(BatchAnalysisVerdict.INCOMPLETE, false, false);
        when(repository.findById(analysis.getId())).thenReturn(Optional.of(analysis));

        // When & Then
        assertThatThrownBy(() -> service.update(analysis.getId(), updateRequest()))
                .isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).save(any(RawmaterialBatchAnalysis.class));
    }

    @Test
    @DisplayName("A cancelled analysis is read-only")
    void update_throwsResourceInUse_when_analysisIsCancelled() {
        // Given
        RawmaterialBatchAnalysis analysis = storedAnalysis(BatchAnalysisVerdict.INCOMPLETE, true, true);
        when(repository.findById(analysis.getId())).thenReturn(Optional.of(analysis));

        // When & Then
        assertThatThrownBy(() -> service.update(analysis.getId(), updateRequest()))
                .isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).save(any(RawmaterialBatchAnalysis.class));
    }

    @Test
    @DisplayName("Updating an unknown analysis is a 404")
    void update_throwsResourceNotFound_when_analysisDoesNotExist() {
        // Given
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(MISSING_ID, updateRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // =====================================================================
    // Cancellation
    // =====================================================================

    @Test
    @DisplayName("Cancelling an already-cancelled analysis is refused")
    void cancel_throwsBusinessRule_when_analysisIsAlreadyCancelled() {
        // Given
        RawmaterialBatchAnalysis analysis = storedAnalysis(BatchAnalysisVerdict.CONFORMING, true, true);
        when(repository.findById(analysis.getId())).thenReturn(Optional.of(analysis));

        // When & Then
        assertThatThrownBy(
                () -> service.cancel(analysis.getId(), new CancelBatchAnalysisRequest("Wrong specification")))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any(RawmaterialBatchAnalysis.class));
    }

    @Test
    @DisplayName("Cancelling stores the trimmed reason and writes an ANALYSIS_CANCELLED audit entry carrying it")
    void cancel_writesAnalysisCancelledAuditEntry_when_analysisIsCancelled() {
        // Given
        RawmaterialBatchAnalysis analysis = storedAnalysis(BatchAnalysisVerdict.CONFORMING, false, true);
        when(repository.findById(analysis.getId())).thenReturn(Optional.of(analysis));
        when(repository.save(any(RawmaterialBatchAnalysis.class))).thenAnswer(call -> call.getArgument(0));
        givenAuditEventType("ANALYSIS_CANCELLED");

        // When
        BatchAnalysisResponse response =
                service.cancel(analysis.getId(), new CancelBatchAnalysisRequest("  Wrong specification pinned  "));

        // Then
        assertThat(response.cancelled()).isTrue();
        assertThat(response.cancellationReason()).isEqualTo("Wrong specification pinned");

        ArgumentCaptor<RawmaterialBatchAuditEntry> captor = ArgumentCaptor.forClass(RawmaterialBatchAuditEntry.class);
        verify(auditRepository).save(captor.capture());
        assertThat(captor.getValue().getDescription())
                .isEqualTo("Analysis of 2026-09-04 cancelled — Wrong specification pinned.");
    }

    // =====================================================================
    // Fixtures
    // =====================================================================

    private void givenCreatableAnalysis(List<RawMaterialSpecificationRow> specRows) {
        givenCreatableAnalysisWithoutSave(specRows);
        when(repository.save(any(RawmaterialBatchAnalysis.class))).thenAnswer(call -> call.getArgument(0));
        givenAuditEventType("ANALYSIS_RECORDED");
    }

    private void givenCreatableAnalysisWithoutSave(List<RawMaterialSpecificationRow> specRows) {
        when(batchRepository.findById(batchId)).thenReturn(Optional.of(batch));
        when(analysisTypeRepository.findByCode("INCOMING_CONTROL")).thenReturn(Optional.of(incomingControl));
        when(specVersionRepository.findById(specVersionId))
                .thenReturn(Optional.of(specVersion(rawMaterialId, specRows)));
    }

    private void givenAuditEventType(String code) {
        when(eventTypeRepository.findByCode(code)).thenReturn(
                Optional.of(BatchAuditEventType.builder().id(UUID.randomUUID()).code(code).label(code).build()));
    }

    private CreateBatchAnalysisRequest createRequest(String typeCode, List<BatchAnalysisRowRequest> rows) {
        return new CreateBatchAnalysisRequest(LocalDate.of(2026, 9, 4), "J. Dupont", typeCode, specVersionId, rows);
    }

    private UpdateBatchAnalysisRequest updateRequest() {
        return new UpdateBatchAnalysisRequest(LocalDate.of(2026, 9, 4), "J. Dupont", "INCOMING_CONTROL", specVersionId,
                List.of());
    }

    private RawMaterialSpecificationVersion specVersion(UUID ownerRawMaterialId,
            List<RawMaterialSpecificationRow> rows) {
        return RawMaterialSpecificationVersion.builder().id(specVersionId)
                .rawMaterial(RawMaterial.builder().id(ownerRawMaterialId).build()).versionNumber(2)
                .rows(new ArrayList<>(rows)).build();
    }

    private RawMaterialSpecificationRow numericSpecRow() {
        return RawMaterialSpecificationRow.builder().id(UUID.randomUUID()).analysisDefinition(phDefinition)
                .type(AnalysisResultType.NUMERIC.name()).minValue(new BigDecimal("2400.000000"))
                .maxValue(new BigDecimal("3200.000000"))
                .unit(Unit.builder().id(UUID.randomUUID()).code("kg").name("Kilogram").build())
                .controlledValues(new ArrayList<>(
                        List.of(SpecRowControlledValue.builder().id(UUID.randomUUID()).value("Clear").build())))
                .build();
    }

    private RawMaterialSpecificationRow controlledTextSpecRow() {
        return RawMaterialSpecificationRow.builder().id(UUID.randomUUID()).analysisDefinition(phDefinition)
                .type(AnalysisResultType.TEXT_CONTROLLED.name()).textValue("Clear")
                .controlledValues(new ArrayList<>(
                        List.of(SpecRowControlledValue.builder().id(UUID.randomUUID()).value("Clear").build(),
                                SpecRowControlledValue.builder().id(UUID.randomUUID()).value("Cloudy").build())))
                .build();
    }

    private RawmaterialBatchAnalysis storedAnalysis(BatchAnalysisVerdict verdict, boolean cancelled,
            boolean pinPresent) {
        return RawmaterialBatchAnalysis.builder().id(UUID.randomUUID()).batch(batch)
                .analysisDate(LocalDate.of(2026, 9, 4)).performedBy("J. Dupont").analysisType(incomingControl)
                .specVersion(pinPresent ? specVersion(rawMaterialId, List.of()) : null).specVersionNumber(2)
                .verdict(verdict).cancelled(cancelled).cancellationReason(cancelled ? "Superseded" : null).build();
    }

    private static RawmaterialBatchAnalysisRow numericRow(boolean specified, BigDecimal specValue, BigDecimal min,
            BigDecimal max, BigDecimal measured) {
        return RawmaterialBatchAnalysisRow.builder().resultType(AnalysisResultType.NUMERIC).specified(specified)
                .specNumericValue(specValue).specMinValue(min).specMaxValue(max).numericValue(measured).build();
    }

    private static RawmaterialBatchAnalysisRow textRow(AnalysisResultType resultType, boolean specified,
            String specTextValue, String measured, BatchAnalysisManualVerdict manualVerdict) {
        return RawmaterialBatchAnalysisRow.builder().resultType(resultType).specified(specified)
                .specTextValue(specTextValue).textValue(measured).manualVerdict(manualVerdict).build();
    }
}
