package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import com.genericsoftware.regplatform.core.domain.warning.Pictogram;
import com.genericsoftware.regplatform.core.domain.warning.RawMaterialWarning;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCompositionResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaProceduresResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaScreeningResponse;
import com.genericsoftware.regplatform.core.dto.formula.MoveFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.PremixTreeNodeResponse;
import com.genericsoftware.regplatform.core.dto.formula.PremixTreeResponse;
import com.genericsoftware.regplatform.core.dto.formula.RenameFormulaPhaseRequest;
import com.genericsoftware.regplatform.core.dto.formula.ReorderFormulaLinesRequest;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningAlertLabelResponse;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningRawMaterialRowResponse;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningWarningResponse;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateProcedureTextRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateReferenceWeightRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.InciEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.exception.BaseException;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPremixUseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.formula.PremixLineShareRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.InternalStatusFormulaUseRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialInternalStatusRepository;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSiteDataService;
import com.genericsoftware.regplatform.core.service.warning.RawMaterialWarningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FormulaCompositionService Unit Tests")
class FormulaCompositionServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final String TOO_LONG = "x".repeat(FormulaPhase.MAX_LABEL_LENGTH + 1);

    /** Repeats of a short step used to build AC13's "no length limit" procedure, far past every VARCHAR bound. */
    private static final int LONG_PROCEDURE_REPEATS = 20_000;

    /** MP-723 audit field keys, asserted as literals so a renamed constant cannot silently pass the test. */
    private static final String ATTRIBUTE_OPERATING_PROCEDURE = "operatingProcedure";
    private static final String ATTRIBUTE_PHASE_PROCEDURE = "phaseProcedure";
    private static final String ATTRIBUTE_LINE_INSTRUCTION = "lineInstruction";
    private static final String ATTRIBUTE_PHASE_LABEL = "phaseLabel";

    @Mock
    private FormulaRepository formulaRepository;

    @Mock
    private FormulaPhaseRepository phaseRepository;

    @Mock
    private FormulaPhaseLineRepository lineRepository;

    @Mock
    private FormulaPremixUseRepository premixUseRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private RawmaterialInternalStatusRepository internalStatusRepository;

    @Mock
    private RawmaterialBatchRepository batchRepository;

    @Mock
    private FormulaAuditService auditService;

    @Mock
    private RawMaterialSiteDataService siteDataService;

    @Mock
    private RawMaterialWarningService warningService;

    @InjectMocks
    private FormulaCompositionService service;

    private UUID formulaId;
    private UUID siteId;
    private Formula formula;
    private FormulaPhase phaseA;
    private FormulaPhase phaseB;
    private FormulaPhaseLine a1;
    private FormulaPhaseLine a2;
    private FormulaPhaseLine b1;
    private RawMaterial water;
    private RawMaterial glycerin;

    @BeforeEach
    void setUp() {
        formulaId = UUID.randomUUID();
        siteId = UUID.randomUUID();
        formula = Formula.builder().id(formulaId).code("PRJ1-1.01").site(Site.builder().id(siteId).build())
                .status(status(false)).referenceWeightG(new BigDecimal("100.000")).build();
        phaseA = phase("A", 0);
        phaseB = phase("B", 1);
        water = material("Aqua pura");
        glycerin = material("Glycerin 99");
        a1 = line(phaseA, 0, water);
        a2 = line(phaseA, 1, null);
        b1 = line(phaseB, 0, glycerin);
    }

    private static FormulaStatus status(boolean locks) {
        return FormulaStatus.builder().id(UUID.randomUUID()).code(locks ? "VALIDATED" : "DEVELOPMENT")
                .label(locks ? "Validated" : "Development").locksComposition(locks).build();
    }

    private FormulaPhase phase(String label, int sortOrder) {
        return FormulaPhase.builder().id(UUID.randomUUID()).formulaId(formulaId).label(label).sortOrder(sortOrder)
                .build();
    }

    private FormulaPhaseLine line(FormulaPhase phase, int sortOrder, RawMaterial material) {
        return FormulaPhaseLine.builder().id(UUID.randomUUID()).formulaId(formulaId).phase(phase).sortOrder(sortOrder)
                .rawMaterial(material).isQsp(false).build();
    }

    private static RawMaterial material(String name) {
        return RawMaterial.builder().id(UUID.randomUUID()).commercialName(name).build();
    }

    private RawmaterialBatch batch(RawMaterial material, UUID batchSiteId) {
        BatchStatus released =
                BatchStatus.builder().id(UUID.randomUUID()).code("RELEASED").label("Released").color("#22C55E").build();
        return RawmaterialBatch.builder().id(UUID.randomUUID()).rawmaterialId(material.getId()).siteId(batchSiteId)
                .supplierLotNo("SUP-77").internalLotNo("INT-77").batchStatusId(released.getId()).batchStatus(released)
                .build();
    }

    private void givenUnlockedFormula() {
        when(formulaRepository.findWithStatusById(formulaId)).thenReturn(Optional.of(formula));
    }

    private void givenComposition() {
        givenUnlockedFormula();
        when(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId))
                .thenReturn(new ArrayList<>(List.of(phaseA, phaseB)));
        when(lineRepository.findCompositionByFormulaId(formulaId)).thenReturn(new ArrayList<>(List.of(a1, a2, b1)));
    }

    private void givenLocked() {
        formula.setStatus(status(true));
        when(formulaRepository.findWithStatusById(formulaId)).thenReturn(Optional.of(formula));
    }

    private void givenNewPhasesAreSaved() {
        when(phaseRepository.save(any(FormulaPhase.class))).thenAnswer(invocation -> {
            FormulaPhase created = invocation.getArgument(0);
            created.setId(UUID.randomUUID());
            return created;
        });
    }

    private UpdateFormulaLineRequest edit(String phase, RawMaterial material, String percentage, boolean qsp,
            String lot, RawmaterialBatch batch) {
        return new UpdateFormulaLineRequest(phase, material == null ? null : material.getId(), null,
                percentage == null ? null : new BigDecimal(percentage), qsp, lot, batch == null ? null : batch.getId(),
                false, null);
    }

    /** An edit pointing the line at a pre-mix, with no raw material and no batch - the AC7 swap. */
    private UpdateFormulaLineRequest editPremix(Formula premix, String percentage) {
        return new UpdateFormulaLineRequest("A", null, premix == null ? null : premix.getId(),
                percentage == null ? null : new BigDecimal(percentage), false, null, null, false, null);
    }

    /** An edit naming BOTH references, which rule S1 refuses. */
    private UpdateFormulaLineRequest editBothReferences(RawMaterial material, Formula premix) {
        return new UpdateFormulaLineRequest("A", material.getId(), premix.getId(), new BigDecimal("5"), false, null,
                null, false, null);
    }

    /** An edit of the "Not included" pair on a raw-material line. */
    private UpdateFormulaLineRequest editNotIncluded(RawMaterial material, boolean notIncluded, String level) {
        return new UpdateFormulaLineRequest("A", material == null ? null : material.getId(), null, new BigDecimal("5"),
                false, null, null, notIncluded, level);
    }

    private static AddFormulaLineRequest add(UUID afterLineId, String phase) {
        return new AddFormulaLineRequest(afterLineId, phase);
    }

    /** A pre-mix formula whose own composition is irrelevant to the test. */
    private static Formula premix(String code) {
        return Formula.builder().id(UUID.randomUUID()).code(code).name(code + " base").isPremix(true).build();
    }

    private static UpdateProcedureTextRequest text(String value) {
        return new UpdateProcedureTextRequest(value);
    }

    private static RenameFormulaPhaseRequest rename(String label) {
        return new RenameFormulaPhaseRequest(label);
    }

    private void givenPhasesAndLinesAreRead() {
        when(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId)).thenReturn(List.of(phaseA, phaseB));
        when(lineRepository.findCompositionByFormulaId(formulaId)).thenReturn(List.of(a1, a2, b1));
    }

    private static void assertRefused(Executable call, String messageKey) {
        assertThatThrownBy(call::execute).isInstanceOf(BusinessRuleException.class)
                .extracting(ex -> ((BaseException) ex).getMessageKey()).isEqualTo(messageKey);
    }

    private static List<String> positions(FormulaCompositionResponse response) {
        return response.lines().stream().map(l -> l.phase() + ":" + l.phaseSortOrder() + ":" + l.sortOrder()).toList();
    }

    private static List<UUID> ids(FormulaCompositionResponse response) {
        return response.lines().stream().map(FormulaLineResponse::id).toList();
    }

    @Nested
    @DisplayName("composition lock")
    class CompositionLock {

        @Test
        @DisplayName("addLine is refused and writes nothing while the status locks the composition")
        void addLine_throwsBusinessRule_when_compositionLocked() {
            givenLocked();

            assertRefused(() -> service.addLine(formulaId, add(null, "A")), "exception.formula.composition.locked");
            verifyNoInteractions(lineRepository, phaseRepository);
        }

        @Test
        @DisplayName("updateLine is refused while the status locks the composition")
        void updateLine_throwsBusinessRule_when_compositionLocked() {
            givenLocked();

            assertRefused(() -> service.updateLine(formulaId, a1.getId(), edit("A", water, "10", false, null, null)),
                    "exception.formula.composition.locked");
            verifyNoInteractions(lineRepository);
        }

        @Test
        @DisplayName("moveLine, reorderLines, deleteLine and updateReferenceWeight are refused while locked")
        void otherWrites_throwBusinessRule_when_compositionLocked() {
            givenLocked();

            assertRefused(() -> service.moveLine(formulaId, a1.getId(), new MoveFormulaLineRequest("B", null)),
                    "exception.formula.composition.locked");
            assertRefused(() -> service.reorderLines(formulaId, new ReorderFormulaLinesRequest(List.of(a1.getId()))),
                    "exception.formula.composition.locked");
            assertRefused(() -> service.deleteLine(formulaId, a1.getId()), "exception.formula.composition.locked");
            assertRefused(
                    () -> service.updateReferenceWeight(formulaId,
                            new UpdateReferenceWeightRequest(new BigDecimal("250"))),
                    "exception.formula.composition.locked");
            assertThat(formula.getReferenceWeightG()).isEqualByComparingTo("100");
            verifyNoInteractions(lineRepository, auditService);
        }

        @Test
        @DisplayName("a write on an unknown formula is a 404")
        void addLine_throwsResourceNotFound_when_formulaMissing() {
            when(formulaRepository.findWithStatusById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.addLine(MISSING_ID, add(null, "A")))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("the three procedure writes and the phase rename are refused while locked and write nothing (AC9)")
        void procedureWrites_throwBusinessRule_when_compositionLocked() {
            // Given - all three texts already carry a value, so a write that slipped through would be visible
            formula.setOperatingProcedure("General, kept");
            phaseA.setOperatingProcedure("Phase, kept");
            a1.setInstruction("Line, kept");
            givenLocked();

            // When & Then - each refused with the SAME key composition writes already use, not a new one
            assertRefused(() -> service.updateGeneralProcedure(formulaId, text("Overwritten")),
                    "exception.formula.composition.locked");
            assertRefused(() -> service.updatePhaseProcedure(formulaId, phaseA.getId(), text("Overwritten")),
                    "exception.formula.composition.locked");
            assertRefused(() -> service.updateLineInstruction(formulaId, a1.getId(), text("Overwritten")),
                    "exception.formula.composition.locked");
            assertRefused(() -> service.renamePhase(formulaId, phaseA.getId(), rename("Renamed")),
                    "exception.formula.composition.locked");

            assertThat(formula.getOperatingProcedure()).isEqualTo("General, kept");
            assertThat(phaseA.getOperatingProcedure()).isEqualTo("Phase, kept");
            assertThat(a1.getInstruction()).isEqualTo("Line, kept");
            assertThat(phaseA.getLabel()).isEqualTo("A");
            verifyNoInteractions(phaseRepository, lineRepository, auditService);
        }

        @Test
        @DisplayName("the procedures read still answers while the status locks the composition (AC9)")
        void getProcedures_answers_when_compositionLocked() {
            // Given - locked, so no write would be accepted; the read is not a write
            formula.setStatus(status(true));
            formula.setOperatingProcedure("Heat phase A to 75 °C.");
            when(formulaRepository.findById(formulaId)).thenReturn(Optional.of(formula));
            givenPhasesAndLinesAreRead();

            // When
            FormulaProceduresResponse response = service.getProcedures(formulaId);

            // Then
            assertThat(response.general()).isEqualTo("Heat phase A to 75 °C.");
            verifyNoInteractions(auditService);
        }
    }

    @Nested
    @DisplayName("getComposition")
    class GetComposition {

        @Test
        @DisplayName("getComposition maps every line flat, with an empty name on an empty line and the picked batch")
        void getComposition_mapsLinesInDisplayOrder_when_formulaExists() {
            RawmaterialBatch picked = batch(water, siteId);
            a1.setBatch(picked);
            when(formulaRepository.findById(formulaId)).thenReturn(Optional.of(formula));
            when(lineRepository.findCompositionByFormulaId(formulaId)).thenReturn(List.of(a1, a2, b1));

            FormulaCompositionResponse response = service.getComposition(formulaId);

            assertThat(response.formulaId()).isEqualTo(formulaId);
            assertThat(response.referenceWeightG()).isEqualByComparingTo("100");
            assertThat(ids(response)).containsExactly(a1.getId(), a2.getId(), b1.getId());
            FormulaLineResponse first = response.lines().get(0);
            assertThat(first.commercialName()).isEqualTo("Aqua pura");
            assertThat(first.phase()).isEqualTo("A");
            assertThat(first.batch().internalLotNo()).isEqualTo("INT-77");
            assertThat(first.batch().statusCode()).isEqualTo("RELEASED");
            assertThat(first.batch().siteId()).isEqualTo(siteId);
            assertThat(response.lines().get(1).commercialName()).isEmpty();
            assertThat(response.lines().get(1).rawMaterialId()).isNull();
            // Reading applies no eligibility rule, so unticking a status never hides an existing line (MP-706 AC2)
            verifyNoInteractions(internalStatusRepository);
        }

        @Test
        @DisplayName("getComposition of an unknown formula is a 404")
        void getComposition_throwsResourceNotFound_when_formulaMissing() {
            when(formulaRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getComposition(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("addLine")
    class AddLine {

        private void givenLineSaveAssignsId() {
            when(lineRepository.save(any(FormulaPhaseLine.class))).thenAnswer(invocation -> {
                FormulaPhaseLine created = invocation.getArgument(0);
                created.setId(UUID.randomUUID());
                return created;
            });
        }

        @Test
        @DisplayName("addLine inserts right after the anchor and renumbers the rest of the phase")
        void addLine_insertsAfterAnchor_when_anchorInSamePhase() {
            givenComposition();
            givenLineSaveAssignsId();

            AddFormulaLineResponse response = service.addLine(formulaId, add(a1.getId(), " A "));

            assertThat(ids(response.composition())).containsExactly(a1.getId(), response.createdLineId(), a2.getId(),
                    b1.getId());
            assertThat(positions(response.composition())).containsExactly("A:0:0", "A:0:1", "A:0:2", "B:1:0");
            assertThat(a2.getSortOrder()).isEqualTo(2);
            verify(phaseRepository, never()).save(any(FormulaPhase.class));
        }

        @Test
        @DisplayName("addLine appends to the named phase when the anchor sits in another phase")
        void addLine_appendsToPhase_when_anchorInOtherPhase() {
            givenComposition();
            givenLineSaveAssignsId();

            AddFormulaLineResponse response = service.addLine(formulaId, add(a1.getId(), "B"));

            assertThat(ids(response.composition())).containsExactly(a1.getId(), a2.getId(), b1.getId(),
                    response.createdLineId());
            assertThat(response.composition().lines().get(3).phase()).isEqualTo("B");
            assertThat(response.composition().lines().get(3).sortOrder()).isEqualTo(1);
        }

        @Test
        @DisplayName("addLine creates a trimmed phase at the end of the formula when the label is unknown")
        void addLine_createsPhaseAtEnd_when_labelUnknown() {
            givenComposition();
            givenNewPhasesAreSaved();
            givenLineSaveAssignsId();

            AddFormulaLineResponse response = service.addLine(formulaId, add(null, "  C  "));

            FormulaLineResponse created = response.composition().lines().get(3);
            assertThat(created.id()).isEqualTo(response.createdLineId());
            assertThat(created.phase()).isEqualTo("C");
            assertThat(created.phaseSortOrder()).isEqualTo(2);
            assertThat(created.sortOrder()).isZero();
            assertThat(created.isQsp()).isFalse();
        }

        @Test
        @DisplayName("addLine is a 404 when the anchor line is not a line of the formula")
        void addLine_throwsResourceNotFound_when_anchorMissing() {
            givenComposition();

            assertThatThrownBy(() -> service.addLine(formulaId, add(MISSING_ID, "A")))
                    .isInstanceOf(ResourceNotFoundException.class);
            verify(lineRepository, never()).save(any(FormulaPhaseLine.class));
        }

        @Test
        @DisplayName("addLine refuses a phase label longer than 255 characters")
        void addLine_throwsBusinessRule_when_phaseTooLong() {
            givenUnlockedFormula();

            assertRefused(() -> service.addLine(formulaId, add(null, TOO_LONG)),
                    "exception.formula.line.text.too.long");
        }

        @Test
        @DisplayName("the new line is EMPTY and reconciles nothing: it names no pre-mix, so the record cannot change")
        void addLine_createsAnEmptyLineAndTouchesNoRecord_when_aLineIsAdded() {
            givenComposition();
            givenLineSaveAssignsId();

            AddFormulaLineResponse response = service.addLine(formulaId, add(null, "A"));

            FormulaLineResponse created = response.composition().lines().stream()
                    .filter(line -> line.id().equals(response.createdLineId())).findFirst().orElseThrow();
            assertThat(created.rawMaterialId()).isNull();
            assertThat(created.premixFormulaId()).isNull();
            assertThat(created.notIncluded()).isFalse();
            assertThat(created.notIncludedLevel()).isNull();
            verifyNoInteractions(premixUseRepository, auditService);
            verify(lineRepository, never()).findDistinctPremixFormulaIdsByFormulaId(any(UUID.class));
        }
    }

    @Nested
    @DisplayName("updateLine - refusals")
    class UpdateLineRefusals {

        @Test
        @DisplayName("updateLine refuses a second QSP line with the AC5 key")
        void updateLine_throwsBusinessRule_when_secondQspLine() {
            b1.setIsQsp(true);
            givenComposition();

            assertRefused(() -> service.updateLine(formulaId, a1.getId(), edit("A", water, null, true, null, null)),
                    "exception.formula.line.single.qsp");
            assertThat(a1.getIsQsp()).isFalse();
            verifyNoInteractions(auditService);
        }

        @Test
        @DisplayName("updateLine refuses a percentage above 100 or below 0")
        void updateLine_throwsBusinessRule_when_percentageOutOfRange() {
            givenUnlockedFormula();

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(), edit("A", water, "100.00001", false, null, null)),
                    "exception.formula.line.percentage.out.of.range");
            assertRefused(() -> service.updateLine(formulaId, a1.getId(), edit("A", water, "-0.1", false, null, null)),
                    "exception.formula.line.percentage.out.of.range");
        }

        @Test
        @DisplayName("updateLine refuses a phase label or a lot longer than 255 characters")
        void updateLine_throwsBusinessRule_when_textTooLong() {
            givenUnlockedFormula();

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(), edit(TOO_LONG, water, "10", false, null, null)),
                    "exception.formula.line.text.too.long");
            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(), edit("A", water, "10", false, TOO_LONG, null)),
                    "exception.formula.line.text.too.long");
        }

        @Test
        @DisplayName("updateLine refuses a typed lot and a picked batch together")
        void updateLine_throwsBusinessRule_when_lotAndBatchBothSet() {
            givenUnlockedFormula();
            RawmaterialBatch picked = batch(water, siteId);

            assertRefused(() -> service.updateLine(formulaId, a1.getId(), edit("A", water, "10", false, "L1", picked)),
                    "exception.formula.line.lot.and.batch.both.set");
        }

        @Test
        @DisplayName("updateLine refuses a batch on a line without a raw material")
        void updateLine_throwsBusinessRule_when_batchWithoutRawMaterial() {
            givenUnlockedFormula();
            RawmaterialBatch picked = batch(water, siteId);

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), edit("A", null, null, false, null, picked)),
                    "exception.formula.line.batch.requires.raw.material");
        }

        @Test
        @DisplayName("updateLine refuses a newly assigned raw material whose status is not usable in formulas")
        void updateLine_throwsBusinessRule_when_rawMaterialStatusNotUsableInFormula() {
            givenComposition();
            RawMaterial discontinued = material("Old oil");
            when(rawMaterialRepository.findById(discontinued.getId())).thenReturn(Optional.of(discontinued));
            when(internalStatusRepository.findFormulaUseByRawmaterialId(discontinued.getId()))
                    .thenReturn(Optional.of(new InternalStatusFormulaUseRow("Discontinued", false)));

            assertThatThrownBy(
                    () -> service.updateLine(formulaId, a2.getId(), edit("A", discontinued, null, false, null, null)))
                    .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo("exception.formula.line.raw.material.not.eligible");
                        assertThat(ex.getParameters()).containsExactly("Old oil", "Discontinued");
                    });
            assertThat(a2.getRawMaterial()).isNull();
        }

        @Test
        @DisplayName("updateLine refuses a material whose status is named Active but is unticked - the name decides nothing")
        void updateLine_throwsBusinessRule_when_statusNamedActiveIsUnticked() {
            givenComposition();
            RawMaterial oil = material("Jojoba oil");
            when(rawMaterialRepository.findById(oil.getId())).thenReturn(Optional.of(oil));
            when(internalStatusRepository.findFormulaUseByRawmaterialId(oil.getId()))
                    .thenReturn(Optional.of(new InternalStatusFormulaUseRow("ACTIVE", false)));

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), edit("A", oil, null, false, null, null)),
                    "exception.formula.line.raw.material.not.eligible");
            assertThat(a2.getRawMaterial()).isNull();
        }

        @Test
        @DisplayName("updateLine refuses a newly assigned raw material that has no internal status")
        void updateLine_throwsBusinessRule_when_rawMaterialHasNoStatus() {
            givenComposition();
            RawMaterial unrated = material("Unrated");
            when(rawMaterialRepository.findById(unrated.getId())).thenReturn(Optional.of(unrated));
            when(internalStatusRepository.findFormulaUseByRawmaterialId(unrated.getId())).thenReturn(Optional.empty());

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), edit("A", unrated, null, false, null, null)),
                    "exception.formula.line.raw.material.no.status");
        }

        @Test
        @DisplayName("updateLine is a 404 for an unknown raw material")
        void updateLine_throwsResourceNotFound_when_rawMaterialMissing() {
            givenComposition();
            when(rawMaterialRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.updateLine(formulaId, a2.getId(),
                    new UpdateFormulaLineRequest("A", MISSING_ID, null, null, false, null, null, false, null)))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("updateLine refuses picking a batch that belongs to another raw material")
        void updateLine_throwsBusinessRule_when_batchOfOtherRawMaterial() {
            givenComposition();
            RawmaterialBatch glycerinBatch = batch(glycerin, siteId);
            when(batchRepository.findWithStatusById(glycerinBatch.getId())).thenReturn(Optional.of(glycerinBatch));

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(), edit("A", water, "10", false, null, glycerinBatch)),
                    "exception.formula.line.batch.not.of.raw.material");
            assertThat(a1.getBatch()).isNull();
        }

        @Test
        @DisplayName("updateLine refuses picking a batch held at another site than the formula's (AC20)")
        void updateLine_throwsBusinessRule_when_pickedBatchAtOtherSite() {
            givenComposition();
            RawmaterialBatch elsewhere = batch(water, UUID.randomUUID());
            when(batchRepository.findWithStatusById(elsewhere.getId())).thenReturn(Optional.of(elsewhere));

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(), edit("A", water, "10", false, null, elsewhere)),
                    "exception.formula.line.batch.other.site");
        }

        @Test
        @DisplayName("updateLine refuses a material change that still carries the previous material's lot")
        void updateLine_throwsBusinessRule_when_materialChangesButLotIsKept() {
            a1.setLot("LOT-WATER-1");
            givenComposition();

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(),
                            edit("A", glycerin, "10", false, "LOT-WATER-1", null)),
                    "exception.formula.line.lot.of.previous.raw.material");
            assertThat(a1.getRawMaterial()).isSameAs(water);
        }

        @Test
        @DisplayName("updateLine refuses a material change that still carries the previous material's batch")
        void updateLine_throwsBusinessRule_when_materialChangesButBatchIsKept() {
            RawmaterialBatch waterBatch = batch(water, siteId);
            a1.setBatch(waterBatch);
            givenComposition();

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(), edit("A", glycerin, "10", false, null, waterBatch)),
                    "exception.formula.line.lot.of.previous.raw.material");
        }

        @Test
        @DisplayName("updateLine is a 404 for a line that is not a line of the formula")
        void updateLine_throwsResourceNotFound_when_lineMissing() {
            givenComposition();

            assertThatThrownBy(
                    () -> service.updateLine(formulaId, MISSING_ID, edit("A", water, "10", false, null, null)))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateLine - applied edits")
    class UpdateLineApplied {

        @Test
        @DisplayName("updateLine assigns a material whose renamed status is ticked usable, and audits the swap")
        void updateLine_assignsMaterialAndAudits_when_materialSwapped() {
            givenComposition();
            when(rawMaterialRepository.findById(glycerin.getId())).thenReturn(Optional.of(glycerin));
            // A code the old name-based rule did not know: only the flag decides (MP-706 AC4)
            when(internalStatusRepository.findFormulaUseByRawmaterialId(glycerin.getId()))
                    .thenReturn(Optional.of(new InternalStatusFormulaUseRow("Approved for trials", true)));

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), edit("A", glycerin, "12.5", false, "   ", null));

            FormulaLineResponse updated = response.lines().get(0);
            assertThat(updated.rawMaterialId()).isEqualTo(glycerin.getId());
            assertThat(updated.commercialName()).isEqualTo("Glycerin 99");
            assertThat(updated.percentage()).isEqualByComparingTo("12.5");
            assertThat(updated.lot()).isNull();
            verify(auditService).recordLineMaterialRemoved(formula, "Aqua pura");
            verify(auditService).recordLineMaterialAdded(formula, "Glycerin 99");
        }

        @Test
        @DisplayName("updateLine on an unchanged material does not re-check eligibility nor audit (MP-706 AC2)")
        void updateLine_keepsMaterialWithoutLookup_when_materialUnchanged() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), edit("A", water, "30", true, "LOT-9", null));

            assertThat(response.lines().get(0).isQsp()).isTrue();
            assertThat(response.lines().get(0).lot()).isEqualTo("LOT-9");
            verifyNoInteractions(rawMaterialRepository, internalStatusRepository, auditService);
        }

        @Test
        @DisplayName("updateLine keeps an existing link to another site's batch on an unrelated edit (AC23)")
        void updateLine_keepsOtherSiteBatch_when_unrelatedEdit() {
            RawmaterialBatch elsewhere = batch(water, UUID.randomUUID());
            a1.setBatch(elsewhere);
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), edit("A", water, "45", false, null, elsewhere));

            assertThat(response.lines().get(0).batch().id()).isEqualTo(elsewhere.getId());
            assertThat(response.lines().get(0).percentage()).isEqualByComparingTo("45");
            verifyNoInteractions(batchRepository);
        }

        @Test
        @DisplayName("updateLine links a newly picked batch of the line's material held at the formula's site")
        void updateLine_linksBatch_when_batchValid() {
            givenComposition();
            RawmaterialBatch here = batch(water, siteId);
            when(batchRepository.findWithStatusById(here.getId())).thenReturn(Optional.of(here));

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), edit("A", water, "10", false, null, here));

            assertThat(response.lines().get(0).batch().supplierLotNo()).isEqualTo("SUP-77");
            assertThat(a1.getLot()).isNull();
        }

        @Test
        @DisplayName("updateLine clears the material and audits its removal when the request sends null")
        void updateLine_clearsMaterial_when_requestSendsNull() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), edit("A", null, null, false, null, null));

            assertThat(response.lines().get(0).rawMaterialId()).isNull();
            assertThat(response.lines().get(0).percentage()).isNull();
            verify(auditService).recordLineMaterialRemoved(formula, "Aqua pura");
            verify(auditService, never()).recordLineMaterialAdded(any(Formula.class), anyString());
        }

        @Test
        @DisplayName("updateLine moves the line to the end of the target phase and deletes the emptied source phase")
        void updateLine_movesLineAndDeletesEmptiedPhase_when_phaseChanged() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, b1.getId(), edit(" A ", glycerin, "5", false, null, null));

            assertThat(ids(response)).containsExactly(a1.getId(), a2.getId(), b1.getId());
            assertThat(positions(response)).containsExactly("A:0:0", "A:0:1", "A:0:2");
            assertThat(b1.getPhase()).isSameAs(phaseA);
            verify(phaseRepository).deleteAll(List.of(phaseB));
        }

        @Test
        @DisplayName("updateLine creates the target phase when the new label does not exist")
        void updateLine_createsPhase_when_newLabel() {
            givenComposition();
            givenNewPhasesAreSaved();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a2.getId(), edit("Cool-down", null, null, false, null, null));

            assertThat(positions(response)).containsExactly("A:0:0", "B:1:0", "Cool-down:2:0");
            verify(phaseRepository, never()).deleteAll(any(List.class));
        }
    }

    @Nested
    @DisplayName("moveLine")
    class MoveLine {

        @Test
        @DisplayName("moveLine places the line after the anchor in its phase and deletes the emptied phase")
        void moveLine_placesAfterAnchor_when_anchorInTargetPhase() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.moveLine(formulaId, b1.getId(), new MoveFormulaLineRequest("A", a1.getId()));

            assertThat(ids(response)).containsExactly(a1.getId(), b1.getId(), a2.getId());
            assertThat(positions(response)).containsExactly("A:0:0", "A:0:1", "A:0:2");
            verify(phaseRepository).deleteAll(List.of(phaseB));
        }

        @Test
        @DisplayName("moveLine places the line first in the phase when there is no anchor")
        void moveLine_placesFirst_when_noAnchor() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.moveLine(formulaId, a2.getId(), new MoveFormulaLineRequest("B", null));

            assertThat(ids(response)).containsExactly(a1.getId(), a2.getId(), b1.getId());
            assertThat(positions(response)).containsExactly("A:0:0", "B:1:0", "B:1:1");
        }

        @Test
        @DisplayName("moveLine creates the target phase when it does not exist")
        void moveLine_createsPhase_when_targetMissing() {
            givenComposition();
            givenNewPhasesAreSaved();

            FormulaCompositionResponse response =
                    service.moveLine(formulaId, a1.getId(), new MoveFormulaLineRequest("Perfume", null));

            assertThat(positions(response)).containsExactly("A:0:0", "B:1:0", "Perfume:2:0");
        }

        @Test
        @DisplayName("moveLine refuses an anchor that sits in another phase than the target")
        void moveLine_throwsBusinessRule_when_anchorInOtherPhase() {
            givenComposition();

            assertRefused(() -> service.moveLine(formulaId, a1.getId(), new MoveFormulaLineRequest("A", b1.getId())),
                    "exception.formula.line.anchor.not.in.phase");
            verify(phaseRepository, never()).deleteAll(any(List.class));
        }
    }

    @Nested
    @DisplayName("reorderLines")
    class ReorderLines {

        @Test
        @DisplayName("reorderLines orders phases by first appearance, lines by list order, unlisted lines last")
        void reorderLines_renumbersByFirstAppearance_when_orderSubmitted() {
            givenComposition();

            FormulaCompositionResponse response = service.reorderLines(formulaId,
                    new ReorderFormulaLinesRequest(Arrays.asList(b1.getId(), a2.getId(), MISSING_ID, b1.getId())));

            assertThat(ids(response)).containsExactly(b1.getId(), a2.getId(), a1.getId());
            assertThat(positions(response)).containsExactly("B:0:0", "A:1:0", "A:1:1");
            assertThat(phaseB.getSortOrder()).isZero();
            assertThat(phaseA.getSortOrder()).isEqualTo(1);
            assertThat(a1.getSortOrder()).isEqualTo(1);
        }

        @Test
        @DisplayName("reorderLines keeps the current order when the list is empty")
        void reorderLines_keepsOrder_when_listEmpty() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.reorderLines(formulaId, new ReorderFormulaLinesRequest(List.of()));

            assertThat(ids(response)).containsExactly(a1.getId(), a2.getId(), b1.getId());
        }
    }

    @Nested
    @DisplayName("deleteLine")
    class DeleteLine {

        @Test
        @DisplayName("deleteLine removes the line, audits the material and deletes the emptied phase")
        void deleteLine_deletesLineAndEmptiedPhase_when_lastLineOfPhase() {
            givenComposition();

            service.deleteLine(formulaId, b1.getId());

            verify(lineRepository).delete(b1);
            verify(phaseRepository).deleteAll(List.of(phaseB));
            verify(auditService).recordLineMaterialRemoved(formula, "Glycerin 99");
        }

        @Test
        @DisplayName("deleteLine renumbers the remaining lines and writes no audit for an empty line")
        void deleteLine_renumbersWithoutAudit_when_lineEmpty() {
            FormulaPhaseLine a3 = line(phaseA, 2, null);
            givenUnlockedFormula();
            when(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId)).thenReturn(List.of(phaseA, phaseB));
            when(lineRepository.findCompositionByFormulaId(formulaId)).thenReturn(List.of(a1, a2, a3, b1));

            service.deleteLine(formulaId, a2.getId());

            verify(lineRepository).delete(a2);
            assertThat(a3.getSortOrder()).isEqualTo(1);
            verifyNoInteractions(auditService);
            verify(phaseRepository, never()).deleteAll(any(List.class));
        }

        @Test
        @DisplayName("deleteLine is a 404 for a line that is not a line of the formula")
        void deleteLine_throwsResourceNotFound_when_lineMissing() {
            givenComposition();

            assertThatThrownBy(() -> service.deleteLine(formulaId, MISSING_ID))
                    .isInstanceOf(ResourceNotFoundException.class);
            verify(lineRepository, never()).delete(any(FormulaPhaseLine.class));
        }
    }

    @Nested
    @DisplayName("updateReferenceWeight")
    class UpdateReferenceWeight {

        @Test
        @DisplayName("updateReferenceWeight refuses a missing, zero, negative or over-bound weight")
        void updateReferenceWeight_throwsBusinessRule_when_outOfBounds() {
            givenUnlockedFormula();

            for (String weight : new String[] {"0", "-5", "1000000.001"}) {
                assertRefused(
                        () -> service.updateReferenceWeight(formulaId,
                                new UpdateReferenceWeightRequest(new BigDecimal(weight))),
                        "exception.formula.reference.weight.out.of.range");
            }
            assertRefused(() -> service.updateReferenceWeight(formulaId, new UpdateReferenceWeightRequest(null)),
                    "exception.formula.reference.weight.out.of.range");
            assertThat(formula.getReferenceWeightG()).isEqualByComparingTo("100");
        }

        @Test
        @DisplayName("updateReferenceWeight accepts the upper bound and answers with the composition")
        void updateReferenceWeight_setsWeight_when_atUpperBound() {
            givenUnlockedFormula();
            when(lineRepository.findCompositionByFormulaId(formulaId)).thenReturn(List.of(a1));

            FormulaCompositionResponse response = service.updateReferenceWeight(formulaId,
                    new UpdateReferenceWeightRequest(FormulaCompositionService.MAX_REFERENCE_WEIGHT_G));

            assertThat(formula.getReferenceWeightG()).isEqualByComparingTo("1000000");
            assertThat(response.referenceWeightG()).isEqualByComparingTo("1000000");
            assertThat(response.lines()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("operating procedures (MP-723)")
    class Procedures {

        @Test
        @DisplayName("getProcedures serves an empty general text and omits a phase or line whose text is blank")
        void getProcedures_omitsBlankTexts_when_textsUnsetOrBlank() {
            // Given - the general text is NULL, phase B and line b1 are blank, so only the real texts are served
            phaseA.setOperatingProcedure("Weigh the aqueous ingredients, then heat to 75 °C.");
            phaseB.setOperatingProcedure("   ");
            a1.setInstruction("Add below 35 °C.");
            b1.setInstruction("");
            when(formulaRepository.findById(formulaId)).thenReturn(Optional.of(formula));
            givenPhasesAndLinesAreRead();

            // When
            FormulaProceduresResponse response = service.getProcedures(formulaId);

            // Then
            assertThat(response.formulaId()).isEqualTo(formulaId);
            assertThat(response.general()).isEmpty();
            assertThat(response.byPhaseId()).containsOnlyKeys(phaseA.getId()).containsEntry(phaseA.getId(),
                    "Weigh the aqueous ingredients, then heat to 75 °C.");
            assertThat(response.byLineId()).containsOnlyKeys(a1.getId()).containsEntry(a1.getId(), "Add below 35 °C.");
        }

        @Test
        @DisplayName("getProcedures of an unknown formula is a 404")
        void getProcedures_throwsResourceNotFound_when_formulaMissing() {
            when(formulaRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getProcedures(MISSING_ID)).isInstanceOfSatisfying(
                    ResourceNotFoundException.class,
                    ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.formula.not.found.by.id"));
        }

        @Test
        @DisplayName("updateGeneralProcedure writes the formula's text, audits it once and answers with every procedure")
        void updateGeneralProcedure_writesAndAudits_when_textChanged() {
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response =
                    service.updateGeneralProcedure(formulaId, text("Heat phase A to 75 °C, then disperse phase B."));

            assertThat(formula.getOperatingProcedure()).isEqualTo("Heat phase A to 75 °C, then disperse phase B.");
            assertThat(response.general()).isEqualTo("Heat phase A to 75 °C, then disperse phase B.");
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_OPERATING_PROCEDURE, null,
                    "Heat phase A to 75 °C, then disperse phase B.");
        }

        @Test
        @DisplayName("a blank general procedure is stored as NULL, read back as an empty string and audited")
        void updateGeneralProcedure_storesNull_when_textBlank() {
            formula.setOperatingProcedure("Heat phase A to 75 °C.");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response = service.updateGeneralProcedure(formulaId, text("   \n  "));

            assertThat(formula.getOperatingProcedure()).isNull();
            assertThat(response.general()).isEmpty();
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_OPERATING_PROCEDURE,
                    "Heat phase A to 75 °C.", null);
        }

        @Test
        @DisplayName("a general procedure sent unchanged writes no history entry")
        void updateGeneralProcedure_writesNoAuditEntry_when_textUnchanged() {
            formula.setOperatingProcedure("Heat phase A to 75 °C.");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            service.updateGeneralProcedure(formulaId, text("Heat phase A to 75 °C."));

            assertThat(formula.getOperatingProcedure()).isEqualTo("Heat phase A to 75 °C.");
            verifyNoInteractions(auditService);
        }

        @Test
        @DisplayName("a very long procedure is stored and read back unchanged - no length limit anywhere (AC13)")
        void updateGeneralProcedure_keepsTextVerbatim_when_textVeryLong() {
            String longProcedure = "Step. ".repeat(LONG_PROCEDURE_REPEATS);
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response = service.updateGeneralProcedure(formulaId, text(longProcedure));

            assertThat(response.general()).isEqualTo(longProcedure);
            assertThat(formula.getOperatingProcedure()).isEqualTo(longProcedure);
        }

        @Test
        @DisplayName("updatePhaseProcedure writes that phase alone and names the phase in the history entry")
        void updatePhaseProcedure_writesOnePhaseAndAudits_when_textChanged() {
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response =
                    service.updatePhaseProcedure(formulaId, phaseA.getId(), text("Hold until the gum is hydrated."));

            assertThat(phaseA.getOperatingProcedure()).isEqualTo("Hold until the gum is hydrated.");
            assertThat(phaseB.getOperatingProcedure()).isNull();
            assertThat(response.byPhaseId()).containsOnlyKeys(phaseA.getId());
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_PHASE_PROCEDURE, null,
                    "Hold until the gum is hydrated.", "A");
        }

        @Test
        @DisplayName("a blank phase procedure is stored as NULL and leaves the phase out of the answer")
        void updatePhaseProcedure_storesNull_when_textBlank() {
            // Given - the three writes each carry their OWN copy of the normalise-and-guard pair, so the phase copy
            // needs its own cover: asserting the MAP alone would pass on a stored " ", which the mapper filters out
            phaseA.setOperatingProcedure("Hold until the gum is hydrated.");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response =
                    service.updatePhaseProcedure(formulaId, phaseA.getId(), text("   \n  "));

            assertThat(phaseA.getOperatingProcedure()).isNull();
            assertThat(response.byPhaseId()).isEmpty();
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_PHASE_PROCEDURE,
                    "Hold until the gum is hydrated.", null, "A");
        }

        @Test
        @DisplayName("a phase procedure sent unchanged writes no history entry")
        void updatePhaseProcedure_writesNoAuditEntry_when_textUnchanged() {
            phaseA.setOperatingProcedure("Hold until the gum is hydrated.");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            service.updatePhaseProcedure(formulaId, phaseA.getId(), text("Hold until the gum is hydrated."));

            assertThat(phaseA.getOperatingProcedure()).isEqualTo("Hold until the gum is hydrated.");
            verifyNoInteractions(auditService);
        }

        @Test
        @DisplayName("updatePhaseProcedure is a 404 when the phase is not a phase of the formula")
        void updatePhaseProcedure_throwsResourceNotFound_when_phaseNotOfFormula() {
            givenUnlockedFormula();
            when(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId)).thenReturn(List.of(phaseA, phaseB));

            assertThatThrownBy(() -> service.updatePhaseProcedure(formulaId, MISSING_ID, text("Ignored")))
                    .isInstanceOfSatisfying(ResourceNotFoundException.class,
                            ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.formula.phase.not.found.by.id"));
            assertThat(phaseA.getOperatingProcedure()).isNull();
            verifyNoInteractions(auditService);
        }

        @Test
        @DisplayName("updateLineInstruction names the line's raw material in the history entry")
        void updateLineInstruction_writesAndAuditsMaterialName_when_lineHoldsMaterial() {
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response =
                    service.updateLineInstruction(formulaId, a1.getId(), text("Add slowly."));

            assertThat(a1.getInstruction()).isEqualTo("Add slowly.");
            assertThat(response.byLineId()).containsEntry(a1.getId(), "Add slowly.");
            // The approved design's two-part subject: the readable material name AND the line's own id, because the
            // same material can sit on a line in two different phases
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_LINE_INSTRUCTION, null, "Add slowly.",
                    "Aqua pura (" + a1.getId() + ")");
        }

        @Test
        @DisplayName("updateLineInstruction succeeds on a line holding NO raw material and falls back to its phase (AC3)")
        void updateLineInstruction_writesAndAuditsPhaseLabelAndLineId_when_lineHoldsNoMaterial() {
            // Given - a2 is an empty line: rawmaterial_id is nullable by design, and the instruction is still offered
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response =
                    service.updateLineInstruction(formulaId, a2.getId(), text("Add below 35 °C."));

            assertThat(a2.getInstruction()).isEqualTo("Add below 35 °C.");
            assertThat(response.byLineId()).containsEntry(a2.getId(), "Add below 35 °C.");
            // No material name to resolve, so the readable part is the PHASE's label - still with the id beside it,
            // which is what tells two material-less lines of one phase apart
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_LINE_INSTRUCTION, null, "Add below 35 °C.",
                    "A (" + a2.getId() + ")");
        }

        @Test
        @DisplayName("a material-less line of the UNNAMED group is named by its id alone - there is no readable part")
        void updateLineInstruction_auditsLineIdAlone_when_noMaterialAndNoPhaseLabel() {
            // Given - the group the composition grid shows as "No phase" carries the label ""
            phaseA.setLabel("");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            service.updateLineInstruction(formulaId, a2.getId(), text("Add below 35 °C."));

            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_LINE_INSTRUCTION, null, "Add below 35 °C.",
                    a2.getId().toString());
        }

        @Test
        @DisplayName("a blank line instruction is stored as NULL and leaves the line out of the answer")
        void updateLineInstruction_storesNull_when_textBlank() {
            a1.setInstruction("Add below 35 °C.");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaProceduresResponse response = service.updateLineInstruction(formulaId, a1.getId(), text(" "));

            assertThat(a1.getInstruction()).isNull();
            assertThat(response.byLineId()).isEmpty();
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_LINE_INSTRUCTION, "Add below 35 °C.", null,
                    "Aqua pura (" + a1.getId() + ")");
        }

        @Test
        @DisplayName("a line instruction sent unchanged writes no history entry")
        void updateLineInstruction_writesNoAuditEntry_when_textUnchanged() {
            a1.setInstruction("Add below 35 °C.");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            service.updateLineInstruction(formulaId, a1.getId(), text("Add below 35 °C."));

            assertThat(a1.getInstruction()).isEqualTo("Add below 35 °C.");
            verifyNoInteractions(auditService);
        }

        @Test
        @DisplayName("updateLineInstruction is a 404 when the line is not a line of the formula")
        void updateLineInstruction_throwsResourceNotFound_when_lineNotOfFormula() {
            givenUnlockedFormula();
            when(lineRepository.findCompositionByFormulaId(formulaId)).thenReturn(List.of(a1, a2, b1));

            assertThatThrownBy(() -> service.updateLineInstruction(formulaId, MISSING_ID, text("Ignored")))
                    .isInstanceOfSatisfying(ResourceNotFoundException.class,
                            ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.formula.line.not.found.by.id"));
            assertThat(a1.getInstruction()).isNull();
            verifyNoInteractions(auditService);
        }
    }

    @Nested
    @DisplayName("renamePhase (MP-723 AC6, AC7)")
    class RenamePhase {

        @Test
        @DisplayName("renamePhase keeps the phase's id, position, lines and procedure, and relabels every one of its lines")
        void renamePhase_keepsRowAndRelabelsLines_when_nameAvailable() {
            // Given - the phase carries a procedure, which the rename must not touch (AC6)
            phaseA.setOperatingProcedure("Weigh and heat.");
            UUID phaseAId = phaseA.getId();
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            // When - the label is trimmed, as the phase cell trims it
            FormulaCompositionResponse response = service.renamePhase(formulaId, phaseAId, rename("  Aqueous  "));

            // Then - same row, same position, same procedure, same lines; only the name changed
            assertThat(phaseA.getId()).isEqualTo(phaseAId);
            assertThat(phaseA.getSortOrder()).isZero();
            assertThat(phaseA.getLabel()).isEqualTo("Aqueous");
            assertThat(phaseA.getOperatingProcedure()).isEqualTo("Weigh and heat.");
            assertThat(ids(response)).containsExactly(a1.getId(), a2.getId(), b1.getId());
            assertThat(positions(response)).containsExactly("Aqueous:0:0", "Aqueous:0:1", "B:1:0");
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_PHASE_LABEL, "A", "Aqueous", "Aqueous");
            // The existing row is flushed in place - no second phase is created and none is deleted, which is the
            // whole point of a phase-level rename over a loop of per-line relabels
            verify(phaseRepository).saveAndFlush(phaseA);
            verify(phaseRepository, never()).save(any(FormulaPhase.class));
            verify(phaseRepository, never()).deleteAll(any(List.class));
        }

        @Test
        @DisplayName("the unique-constraint race answers 409 with the pre-check's own message, not an opaque 500 (AC7)")
        void renamePhase_throwsDuplicateResource_when_constraintRejectsTheFlush() {
            // Given - two concurrent renames of two phases of one formula onto the same label both pass the
            // check-then-act pre-check, which holds no lock; the second is stopped by
            // uq_formula_phase_formula_label on the flush
            givenUnlockedFormula();
            when(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId)).thenReturn(List.of(phaseA, phaseB));
            when(phaseRepository.saveAndFlush(phaseA))
                    .thenThrow(new DataIntegrityViolationException("uq_formula_phase_formula_label"));

            // When & Then - the same exception type and message key the pre-check throws, so the route answers 409
            assertThatThrownBy(() -> service.renamePhase(formulaId, phaseA.getId(), rename("Aqueous")))
                    .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo("exception.formula.phase.label.already.exists");
                        assertThat(ex.getParameters()).containsExactly("Aqueous");
                    });

            // The transaction is rolled back by the caller, so nothing is audited and no composition is read
            verifyNoInteractions(lineRepository, auditService);
        }

        @Test
        @DisplayName("renaming the unnamed group gives its lines that phase name (AC6)")
        void renamePhase_namesTheUnnamedGroup_when_phaseLabelEmpty() {
            phaseA.setLabel("");
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaCompositionResponse response = service.renamePhase(formulaId, phaseA.getId(), rename("Phase A"));

            assertThat(positions(response)).containsExactly("Phase A:0:0", "Phase A:0:1", "B:1:0");
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_PHASE_LABEL, "", "Phase A", "Phase A");
        }

        @Test
        @DisplayName("renamePhase refuses a blank name with 400 and writes nothing (AC7)")
        void renamePhase_throwsBusinessRule_when_nameBlank() {
            givenUnlockedFormula();

            assertRefused(() -> service.renamePhase(formulaId, phaseA.getId(), rename("   ")),
                    "validation.formula.phase.label.required");

            assertThat(phaseA.getLabel()).isEqualTo("A");
            verifyNoInteractions(phaseRepository, lineRepository, auditService);
        }

        @Test
        @DisplayName("renamePhase refuses a name another phase of the formula already carries with 409 (AC7)")
        void renamePhase_throwsDuplicateResource_when_nameUsedByAnotherPhase() {
            givenUnlockedFormula();
            when(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId)).thenReturn(List.of(phaseA, phaseB));

            // The comparison is on the TRIMMED label, exactly as the phase cell compares it
            assertThatThrownBy(() -> service.renamePhase(formulaId, phaseA.getId(), rename("  B  ")))
                    .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo("exception.formula.phase.label.already.exists");
                        assertThat(ex.getParameters()).containsExactly("B");
                    });

            assertThat(phaseA.getLabel()).isEqualTo("A");
            assertThat(phaseB.getLabel()).isEqualTo("B");
            verifyNoInteractions(lineRepository, auditService);
        }

        @Test
        @DisplayName("renamePhase accepts a name differing only in case - case is deliberately not folded")
        void renamePhase_renames_when_nameDiffersOnlyInCaseFromAnotherPhase() {
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaCompositionResponse response = service.renamePhase(formulaId, phaseA.getId(), rename("b"));

            assertThat(phaseA.getLabel()).isEqualTo("b");
            assertThat(positions(response)).containsExactly("b:0:0", "b:0:1", "B:1:0");
            verify(auditService).recordAttributeModified(formula, ATTRIBUTE_PHASE_LABEL, "A", "b", "b");
        }

        @Test
        @DisplayName("renaming a phase to the name it already carries is not a duplicate and writes no history entry")
        void renamePhase_writesNoAuditEntry_when_nameUnchanged() {
            givenUnlockedFormula();
            givenPhasesAndLinesAreRead();

            FormulaCompositionResponse response = service.renamePhase(formulaId, phaseA.getId(), rename(" A "));

            assertThat(phaseA.getLabel()).isEqualTo("A");
            assertThat(positions(response)).containsExactly("A:0:0", "A:0:1", "B:1:0");
            verifyNoInteractions(auditService);
        }

        @Test
        @DisplayName("renamePhase refuses a name longer than 255 characters with the existing length refusal")
        void renamePhase_throwsBusinessRule_when_nameTooLong() {
            givenUnlockedFormula();

            assertRefused(() -> service.renamePhase(formulaId, phaseA.getId(), rename(TOO_LONG)),
                    "exception.formula.line.text.too.long");

            assertThat(phaseA.getLabel()).isEqualTo("A");
            verifyNoInteractions(phaseRepository, lineRepository, auditService);
        }

        @Test
        @DisplayName("renamePhase is a 404 when the phase is not a phase of the formula")
        void renamePhase_throwsResourceNotFound_when_phaseNotOfFormula() {
            givenUnlockedFormula();
            when(phaseRepository.findByFormulaIdOrderBySortOrderAsc(formulaId)).thenReturn(List.of(phaseA, phaseB));

            assertThatThrownBy(() -> service.renamePhase(formulaId, MISSING_ID, rename("Aqueous")))
                    .isInstanceOfSatisfying(ResourceNotFoundException.class,
                            ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.formula.phase.not.found.by.id"));
            verifyNoInteractions(lineRepository, auditService);
        }
    }

    @Nested
    @DisplayName("copyComposition")
    class CopyComposition {

        @Test
        @DisplayName("copyComposition copies the phases before the lines, each in one statement")
        void copyComposition_copiesPhasesThenLines_when_duplicating() {
            UUID sourceId = UUID.randomUUID();
            UUID targetId = UUID.randomUUID();

            service.copyComposition(sourceId, targetId);

            InOrder order = inOrder(phaseRepository, lineRepository);
            order.verify(phaseRepository).copyPhases(eq(sourceId), eq(targetId), anyString(), any(ZonedDateTime.class));
            order.verify(lineRepository).copyLines(eq(sourceId), eq(targetId), anyString(), any(ZonedDateTime.class));
        }

        @Test
        @DisplayName("copyComposition gives the duplicate its OWN usage rows for the pre-mix lines it kept (AC10)")
        void copyComposition_reconcilesTheDuplicate_when_sourceHeldPremixLines() {
            UUID sourceId = UUID.randomUUID();
            UUID targetId = UUID.randomUUID();
            Formula base = premix("PMX-BASE-01");
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(targetId)).thenReturn(List.of(base.getId()));

            service.copyComposition(sourceId, targetId);

            assertThat(recordedUses(targetId)).containsExactly(base.getId());
        }
    }

    // ---------------------------------------------------------------------
    // MP-691 - a pre-mix as a composition ingredient
    // ---------------------------------------------------------------------

    /** A pre-mix that nests nothing: both graph walks ask for its children and get none. */
    private void givenPremixNestsNothing(Formula premix) {
        when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(premix.getId())).thenReturn(List.of());
    }

    /**
     * The pre-mix ids the reconciliation recorded for {@code daughterId}, read off the idempotent insert.
     *
     * <p>
     * The insert is a native {@code ON CONFLICT DO NOTHING} statement rather than {@code saveAll}, because two
     * concurrent line writes both read "not recorded yet" and both insert; the capture therefore reads its
     * {@code premixFormulaId} parameter instead of a saved entity.
     */
    private List<UUID> recordedUses(UUID daughterId) {
        ArgumentCaptor<UUID> captor = ArgumentCaptor.forClass(UUID.class);
        verify(premixUseRepository, atLeastOnce()).insertUseIfAbsent(any(UUID.class), eq(daughterId), captor.capture(),
                anyString(), any(ZonedDateTime.class));
        return captor.getAllValues();
    }

    private void verifyNoUseWasInserted() {
        verify(premixUseRepository, never()).insertUseIfAbsent(any(UUID.class), any(UUID.class), any(UUID.class),
                anyString(), any(ZonedDateTime.class));
    }

    private FormulaPhaseLine premixLine(UUID ownerFormulaId, FormulaPhase phase, int sortOrder, RawMaterial material,
            Formula nested, String percentage, boolean qsp) {
        return FormulaPhaseLine.builder().id(UUID.randomUUID()).formulaId(ownerFormulaId).phase(phase)
                .sortOrder(sortOrder).rawMaterial(material).premixFormula(nested)
                .percentage(percentage == null ? null : new BigDecimal(percentage)).isQsp(qsp).notIncluded(false)
                .build();
    }

    private static RawmaterialSiteDataResponse siteData(RawMaterial material, String code, String price,
            String currency, String unit, String... inciNames) {
        List<InciEntryResponse> inci = Arrays.stream(inciNames)
                .map(name -> new InciEntryResponse(UUID.randomUUID(), name, Map.of(), null)).toList();
        return new RawmaterialSiteDataResponse(material.getId(), material.getCommercialName(), code, true, inci, null,
                null, "ACTIVE", "#22C55E", price == null ? null : new BigDecimal(price), currency, unit, null, null,
                List.of(), List.of());
    }

    @Nested
    @DisplayName("line references - rule S1 and the AC7 swap")
    class LineReferences {

        @Test
        @DisplayName("AC7: updateLine refuses a line naming both a raw material and a pre-mix, and writes nothing")
        void updateLine_throwsBusinessRule_when_bothReferencesNamed() {
            givenUnlockedFormula();
            Formula base = premix("PMX-BASE-01");

            assertRefused(() -> service.updateLine(formulaId, a1.getId(), editBothReferences(water, base)),
                    "exception.formula.line.single.reference");
            verify(lineRepository, never()).findCompositionByFormulaId(formulaId);
            verifyNoInteractions(premixUseRepository, auditService);
        }

        @Test
        @DisplayName("AC7: an EMPTY line referencing neither stays legal - MP-690 creates one before a material is picked")
        void updateLine_keepsEmptyLine_when_neitherReferenceNamed() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a2.getId(), edit("A", null, null, false, null, null));

            assertThat(response.lines().get(1).rawMaterialId()).isNull();
            assertThat(response.lines().get(1).premixFormulaId()).isNull();
            assertThat(response.lines().get(1).premixCode()).isEmpty();
            assertThat(response.lines().get(1).premixName()).isEmpty();
        }

        @Test
        @DisplayName("updateLine refuses the Not included flag on a line that references no ingredient at all")
        void updateLine_throwsBusinessRule_when_notIncludedWithoutAnyReference() {
            givenUnlockedFormula();

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), editNotIncluded(null, true, null)),
                    "exception.formula.line.reference.required");
        }

        @Test
        @DisplayName("AC7: naming a pre-mix clears the raw material AND its picked batch, so the CHECK never fires")
        void updateLine_clearsMaterialAndBatch_when_premixAssigned() {
            RawmaterialBatch picked = batch(water, siteId);
            a1.setBatch(picked);
            Formula base = premix("PMX-BASE-01");
            givenComposition();
            when(formulaRepository.findById(base.getId())).thenReturn(Optional.of(base));

            FormulaCompositionResponse response = service.updateLine(formulaId, a1.getId(), editPremix(base, "8"));

            assertThat(a1.getPremixFormula()).isSameAs(base);
            assertThat(a1.getRawMaterial()).isNull();
            assertThat(a1.getBatch()).isNull();
            FormulaLineResponse line = response.lines().get(0);
            assertThat(line.premixFormulaId()).isEqualTo(base.getId());
            assertThat(line.premixCode()).isEqualTo("PMX-BASE-01");
            assertThat(line.premixName()).isEqualTo("PMX-BASE-01 base");
            assertThat(line.rawMaterialId()).isNull();
            assertThat(line.batch()).isNull();
            assertThat(line.percentage()).isEqualByComparingTo("8");
        }

        @Test
        @DisplayName("AC7: naming a raw material on a pre-mix line clears the pre-mix reference")
        void updateLine_clearsPremix_when_rawMaterialAssigned() {
            Formula base = premix("PMX-BASE-01");
            a1.setRawMaterial(null);
            a1.setPremixFormula(base);
            givenComposition();
            when(rawMaterialRepository.findById(glycerin.getId())).thenReturn(Optional.of(glycerin));
            when(internalStatusRepository.findFormulaUseByRawmaterialId(glycerin.getId()))
                    .thenReturn(Optional.of(new InternalStatusFormulaUseRow("ACTIVE", true)));

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), edit("A", glycerin, "3", false, null, null));

            assertThat(a1.getPremixFormula()).isNull();
            assertThat(a1.getRawMaterial()).isSameAs(glycerin);
            assertThat(response.lines().get(0).premixFormulaId()).isNull();
            assertThat(response.lines().get(0).premixCode()).isEmpty();
        }

        @Test
        @DisplayName("a pre-mix line's typed lot may not be carried onto a newly assigned raw material")
        void updateLine_throwsBusinessRule_when_thePremixBecomesARawMaterialButTheLotIsKept() {
            Formula base = premix("PMX-BASE-01");
            a1.setRawMaterial(null);
            a1.setPremixFormula(base);
            a1.setLot("LOT-PREMIX-1");
            givenComposition();

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(),
                            new UpdateFormulaLineRequest("A", glycerin.getId(), null, new BigDecimal("4"), false,
                                    "LOT-PREMIX-1", null, false, null)),
                    "exception.formula.line.lot.of.previous.raw.material");
            assertThat(a1.getPremixFormula()).isSameAs(base);
            assertThat(a1.getRawMaterial()).isNull();
            // Refused before the material is even looked up, so the swap leaves no trace at all.
            verifyNoInteractions(rawMaterialRepository, internalStatusRepository, auditService);
        }

        @Test
        @DisplayName("F5: a pre-mix line's typed lot may not be carried onto ANOTHER pre-mix either")
        void updateLine_throwsBusinessRule_when_thePremixIsSwappedButTheLotIsKept() {
            Formula base = premix("PMX-BASE-01");
            Formula other = premix("PMX-OTHER-02");
            a1.setRawMaterial(null);
            a1.setPremixFormula(base);
            a1.setLot("LOT-PREMIX-1");
            givenComposition();

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(),
                            new UpdateFormulaLineRequest("A", null, other.getId(), new BigDecimal("4"), false,
                                    "LOT-PREMIX-1", null, false, null)),
                    "exception.formula.line.lot.of.previous.raw.material");
            assertThat(a1.getPremixFormula()).isSameAs(base);
            assertThat(a1.getLot()).isEqualTo("LOT-PREMIX-1");
            // Refused before the new pre-mix is even looked up, so neither graph walk nor the usage record runs: a
            // typed lot is a batch number of ONE ingredient, and pre-mix -> pre-mix is the same mistake as the others.
            verify(formulaRepository, never()).findById(any(UUID.class));
            verifyNoInteractions(premixUseRepository, auditService);
        }

        @Test
        @DisplayName("a pre-mix line carries a TYPED lot only, never a picked batch")
        void updateLine_throwsBusinessRule_when_batchOnPremixLine() {
            givenUnlockedFormula();
            Formula base = premix("PMX-BASE-01");
            RawmaterialBatch picked = batch(water, siteId);

            assertRefused(
                    () -> service
                            .updateLine(formulaId, a1.getId(),
                                    new UpdateFormulaLineRequest("A", null, base.getId(), new BigDecimal("8"), false,
                                            null, picked.getId(), false, null)),
                    "exception.formula.line.premix.batch.not.allowed");
        }
    }

    @Nested
    @DisplayName("the referenced formula must be a pre-mix - rule S4")
    class PremixFlagRule {

        @Test
        @DisplayName("updateLine is a 404 when the referenced formula does not exist")
        void updateLine_throwsResourceNotFound_when_premixMissing() {
            givenComposition();
            when(formulaRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.updateLine(formulaId, a2.getId(),
                    new UpdateFormulaLineRequest("A", null, MISSING_ID, null, false, null, null, false, null)))
                    .isInstanceOf(ResourceNotFoundException.class);
            assertThat(a2.getPremixFormula()).isNull();
        }

        @Test
        @DisplayName("updateLine refuses a formula that does not carry the pre-mix flag")
        void updateLine_throwsBusinessRule_when_referencedFormulaIsNotAPremix() {
            Formula ordinary = Formula.builder().id(UUID.randomUUID()).code("PRJ1-2.01").isPremix(false).build();
            givenComposition();
            when(formulaRepository.findById(ordinary.getId())).thenReturn(Optional.of(ordinary));

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), editPremix(ordinary, "4")),
                    "exception.formula.line.premix.not.a.premix");
            assertThat(a2.getPremixFormula()).isNull();
        }

        @Test
        @DisplayName("AC1: a pre-mix still in Development is accepted - the status gates nothing")
        void updateLine_assignsPremix_when_premixIsInDevelopment() {
            Formula development = premix("PMX-DEV-01");
            development.setStatus(status(false));
            givenComposition();
            when(formulaRepository.findById(development.getId())).thenReturn(Optional.of(development));

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a2.getId(), editPremix(development, "2"));

            assertThat(response.lines().get(1).premixFormulaId()).isEqualTo(development.getId());
            verify(auditService).recordLineMaterialAdded(formula, "PMX-DEV-01");
        }

        @Test
        @DisplayName("a pre-mix already on the line is kept without re-checking it, so an unrelated edit still works")
        void updateLine_keepsPremixWithoutLookup_when_premixUnchanged() {
            Formula base = premix("PMX-BASE-01");
            a1.setRawMaterial(null);
            a1.setPremixFormula(base);
            givenComposition();

            FormulaCompositionResponse response = service.updateLine(formulaId, a1.getId(), editPremix(base, "9"));

            assertThat(response.lines().get(0).percentage()).isEqualByComparingTo("9");
            verifyNoInteractions(auditService);
            verify(formulaRepository, never()).findById(base.getId());
        }
    }

    @Nested
    @DisplayName("AC6 - no formula contains itself, and at most five levels of nesting")
    class PremixGraphRules {

        private UpdateFormulaLineRequest reference(Formula premix) {
            return editPremix(premix, "5");
        }

        private void givenPremixIsResolvable(Formula premix) {
            givenComposition();
            when(formulaRepository.findById(premix.getId())).thenReturn(Optional.of(premix));
        }

        @Test
        @DisplayName("AC6: a DIAMOND is allowed - one base reused by two sub-pre-mixes contains nothing twice")
        void updateLine_assignsPremix_when_graphIsADiamond() {
            Formula top = premix("PMX-TOP");
            Formula left = premix("PMX-LEFT");
            Formula right = premix("PMX-RIGHT");
            Formula shared = premix("PMX-SHARED-BASE");
            givenPremixIsResolvable(top);
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(top.getId()))
                    .thenReturn(List.of(left.getId(), right.getId()));
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(left.getId()))
                    .thenReturn(List.of(shared.getId()));
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(right.getId()))
                    .thenReturn(List.of(shared.getId()));
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(shared.getId())).thenReturn(List.of());

            FormulaCompositionResponse response = service.updateLine(formulaId, a2.getId(), reference(top));

            assertThat(response.lines().get(1).premixFormulaId()).isEqualTo(top.getId());
        }

        @Test
        @DisplayName("AC6: two pre-mixes referencing each other are refused")
        void updateLine_throwsBusinessRule_when_twoPremixesReferenceEachOther() {
            Formula first = premix("PMX-A");
            Formula second = premix("PMX-B");
            givenPremixIsResolvable(first);
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(first.getId()))
                    .thenReturn(List.of(second.getId()));
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(second.getId()))
                    .thenReturn(List.of(first.getId()));

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), reference(first)),
                    "exception.formula.line.premix.cycle");
            assertThat(a2.getPremixFormula()).isNull();
        }

        @Test
        @DisplayName("AC6: a walk that reaches the edited formula is refused")
        void updateLine_throwsBusinessRule_when_walkReachesTheEditedFormula() {
            Formula top = premix("PMX-TOP");
            Formula nested = premix("PMX-NESTED");
            givenPremixIsResolvable(top);
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(top.getId()))
                    .thenReturn(List.of(nested.getId()));
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(nested.getId())).thenReturn(List.of(formulaId));

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), reference(top)),
                    "exception.formula.line.premix.cycle");
        }

        @Test
        @DisplayName("AC6: a formula referencing ITSELF is refused without reading a single line")
        void updateLine_throwsBusinessRule_when_formulaReferencesItself() {
            formula.setIsPremix(true);
            givenComposition();
            when(formulaRepository.findById(formulaId)).thenReturn(Optional.of(formula));

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), editPremix(formula, "5")),
                    "exception.formula.line.premix.cycle");
            verify(lineRepository, never()).findDistinctPremixFormulaIdsByFormulaId(formulaId);
        }

        @Test
        @DisplayName("AC6: a chain exactly five pre-mixes deep is accepted")
        void updateLine_assignsPremix_when_chainIsFiveDeep() {
            List<Formula> chain = givenChainOfDepth(FormulaCompositionService.MAX_PREMIX_DEPTH);
            givenPremixIsResolvable(chain.get(0));

            FormulaCompositionResponse response = service.updateLine(formulaId, a2.getId(), reference(chain.get(0)));

            assertThat(response.lines().get(1).premixFormulaId()).isEqualTo(chain.get(0).getId());
        }

        @Test
        @DisplayName("AC6: a chain six pre-mixes deep is refused, naming the five-level maximum")
        void updateLine_throwsBusinessRule_when_chainIsSixDeep() {
            List<Formula> chain = givenChainOfDepth(FormulaCompositionService.MAX_PREMIX_DEPTH + 1);
            givenPremixIsResolvable(chain.get(0));

            assertThatThrownBy(() -> service.updateLine(formulaId, a2.getId(), reference(chain.get(0))))
                    .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo("exception.formula.line.premix.too.deep");
                        assertThat(ex.getParameters()).containsExactly(FormulaCompositionService.MAX_PREMIX_DEPTH);
                    });
            assertThat(a2.getPremixFormula()).isNull();
        }

        @Test
        @DisplayName("AC6: a LEAF pre-mix is accepted on a formula that already sits four levels inside others, the top a final formula - five in all")
        void updateLine_assignsPremix_when_fourLevelsAboveAndALeafBelow() {
            Formula leaf = premix("PMX-LEAF");
            givenPremixIsResolvable(leaf);
            givenPremixNestsNothing(leaf);
            givenAncestorLevels(4, false);

            FormulaCompositionResponse response = service.updateLine(formulaId, a2.getId(), reference(leaf));

            assertThat(response.lines().get(1).premixFormulaId()).isEqualTo(leaf.getId());
        }

        @Test
        @DisplayName("AC6: the same LEAF is refused once the formula sits FIVE levels inside others - the chain measures six")
        void updateLine_throwsBusinessRule_when_theChainAboveTakesTheWholeChainToSix() {
            Formula leaf = premix("PMX-LEAF");
            givenPremixIsResolvable(leaf);
            givenPremixNestsNothing(leaf);
            List<UUID> ancestors = givenAncestorLevels(FormulaCompositionService.MAX_PREMIX_DEPTH, false);

            assertThatThrownBy(() -> service.updateLine(formulaId, a2.getId(), reference(leaf)))
                    .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo("exception.formula.line.premix.too.deep");
                        assertThat(ex.getParameters()).containsExactly(FormulaCompositionService.MAX_PREMIX_DEPTH);
                    });
            assertThat(a2.getPremixFormula()).isNull();
            // The refusal can only come from the UPWARD walk: the requested pre-mix nests nothing below itself.
            verify(premixUseRepository).findConsumingFormulaIdsByPremixFormulaId(formulaId);
            verify(premixUseRepository).findConsumingFormulaIdsByPremixFormulaId(ancestors.getLast());
        }

        @Test
        @DisplayName("AC6: a chain whose top is an unconsumed PRE-MIX counts that top as a level, so the leaf is refused one step earlier")
        void updateLine_throwsBusinessRule_when_theTopOfTheChainAboveIsItselfAPremix() {
            Formula leaf = premix("PMX-LEAF");
            givenPremixIsResolvable(leaf);
            givenPremixNestsNothing(leaf);
            // Four ancestors, but the outermost is a pre-mix nobody consumes: the stored chain would be that pre-mix,
            // the three between, the edited formula and the leaf - SIX pre-mix levels, not five.
            givenAncestorLevels(4, true);

            assertThatThrownBy(() -> service.updateLine(formulaId, a2.getId(), reference(leaf)))
                    .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo("exception.formula.line.premix.too.deep");
                        assertThat(ex.getParameters()).containsExactly(FormulaCompositionService.MAX_PREMIX_DEPTH);
                    });
            assertThat(a2.getPremixFormula()).isNull();
        }

        @Test
        @DisplayName("AC6: the edited formula is itself an unconsumed pre-mix, so a four-deep chain below it is accepted and a five-deep one is refused")
        void updateLine_countsTheEditedPremix_when_nothingConsumesItYet() {
            formula.setIsPremix(true);
            Formula acceptable = givenChainOfDepth(FormulaCompositionService.MAX_PREMIX_DEPTH - 1).get(0);
            givenPremixIsResolvable(acceptable);
            givenNoConsumerButAPremix(formulaId);

            FormulaCompositionResponse response = service.updateLine(formulaId, a2.getId(), reference(acceptable));

            assertThat(response.lines().get(1).premixFormulaId()).isEqualTo(acceptable.getId());
        }

        @Test
        @DisplayName("AC6: a five-deep chain under an unconsumed pre-mix is refused - the stored chain would be six, which no formula could then consume")
        void updateLine_throwsBusinessRule_when_theEditedPremixHasNoConsumerAndTheChainIsFiveDeep() {
            formula.setIsPremix(true);
            Formula tooDeep = givenChainOfDepth(FormulaCompositionService.MAX_PREMIX_DEPTH).get(0);
            givenPremixIsResolvable(tooDeep);
            givenNoConsumerButAPremix(formulaId);

            assertRefused(() -> service.updateLine(formulaId, a2.getId(), reference(tooDeep)),
                    "exception.formula.line.premix.too.deep");
            assertThat(a2.getPremixFormula()).isNull();
        }

        /**
         * Stubs {@code levels} formulas consuming the edited formula, each consumed by the next - the usage record a
         * downward-only walk never reads. Answers the ancestors, outermost last.
         *
         * @param levels how many formulas sit above the edited one
         * @param topIsAPremix whether the OUTERMOST of them carries the pre-mix flag. The common case is {@code false}
         * - a chain of pre-mixes ends in an ordinary final formula, which is not a pre-mix level itself and is what
         * compensates for the edited formula that neither walk counts. {@code true} is the case that used to measure
         * one level short.
         */
        private List<UUID> givenAncestorLevels(int levels, boolean topIsAPremix) {
            List<UUID> ancestors = new ArrayList<>();
            UUID consumed = formulaId;
            for (int level = 0; level < levels; level++) {
                UUID consumer = UUID.randomUUID();
                when(premixUseRepository.findConsumingFormulaIdsByPremixFormulaId(consumed))
                        .thenReturn(List.of(consumer));
                ancestors.add(consumer);
                consumed = consumer;
            }
            if (topIsAPremix) {
                givenNoConsumerButAPremix(consumed);
            }
            return ancestors;
        }

        /** The top of the upward walk: nothing consumes it, and it carries the pre-mix flag. */
        private void givenNoConsumerButAPremix(UUID topFormulaId) {
            when(formulaRepository.findIsPremixById(topFormulaId)).thenReturn(Optional.of(true));
        }

        /** A straight chain of {@code depth} pre-mixes, each referencing the next, with the lookups stubbed. */
        private List<Formula> givenChainOfDepth(int depth) {
            List<Formula> chain = new ArrayList<>();
            for (int level = 0; level < depth; level++) {
                chain.add(premix("PMX-LEVEL-" + level));
            }
            for (int level = 0; level < depth; level++) {
                List<UUID> children = level + 1 < depth ? List.of(chain.get(level + 1).getId()) : List.<UUID>of();
                when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(chain.get(level).getId()))
                        .thenReturn(children);
            }
            return chain;
        }
    }

    @Nested
    @DisplayName("AC11 - Not included and its level, rule S5")
    class NotIncludedRules {

        @Test
        @DisplayName("AC11: on a PRE-MIX formula a ticked line with no level is refused")
        void updateLine_throwsBusinessRule_when_levelMissingOnPremixFormula() {
            formula.setIsPremix(true);
            givenUnlockedFormula();

            assertRefused(() -> service.updateLine(formulaId, a1.getId(), editNotIncluded(water, true, null)),
                    "exception.formula.line.not.included.level.required");
            assertThat(a1.getNotIncluded()).isFalse();
        }

        @Test
        @DisplayName("AC11: on a PRE-MIX formula a ticked line with its level is stored and served as the code")
        void updateLine_storesLevel_when_answeredOnPremixFormula() {
            formula.setIsPremix(true);
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), editNotIncluded(water, true, "THIS_PREMIX"));

            assertThat(a1.getNotIncludedLevel()).isEqualTo(NotIncludedLevel.THIS_PREMIX);
            assertThat(response.lines().get(0).notIncluded()).isTrue();
            assertThat(response.lines().get(0).notIncludedLevel()).isEqualTo("THIS_PREMIX");
        }

        @Test
        @DisplayName("an ordinary UNTICKED line of a pre-mix is (false, null) and is never refused")
        void updateLine_acceptsUntickedLine_when_formulaIsAPremix() {
            formula.setIsPremix(true);
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), editNotIncluded(water, false, null));

            assertThat(response.lines().get(0).notIncluded()).isFalse();
            assertThat(response.lines().get(0).notIncludedLevel()).isNull();
        }

        @Test
        @DisplayName("a level on an UNTICKED line is refused - a level only qualifies an excluded ingredient")
        void updateLine_throwsBusinessRule_when_levelWithoutFlag() {
            formula.setIsPremix(true);
            givenUnlockedFormula();

            assertRefused(
                    () -> service.updateLine(formulaId, a1.getId(), editNotIncluded(water, false, "FINAL_FORMULA")),
                    "exception.formula.line.not.included.level.needs.flag");
        }

        @Test
        @DisplayName("AC11: on a formula that is NOT a pre-mix no question is asked and the level stays null")
        void updateLine_storesNoLevel_when_formulaIsNotAPremix() {
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), editNotIncluded(water, true, null));

            assertThat(a1.getNotIncluded()).isTrue();
            assertThat(a1.getNotIncludedLevel()).isNull();
            assertThat(response.lines().get(0).notIncludedLevel()).isNull();
        }

        @Test
        @DisplayName("a duplicate's copied line is ticked with NO level, so the next PUT on it is accepted")
        void updateLine_acceptsTheCopiedLine_when_theDuplicateCarriesNoLevel() {
            // The shape copyLines produces: FormulaService#create builds every duplicate with isPremix(false), and
            // the copy statement selects NULL for not_included_level, so the copy holds (TRUE, NULL) - the same pair
            // rule S7 leaves behind when a formula stops being a pre-mix.
            a1.setNotIncluded(true);
            a1.setNotIncludedLevel(null);
            givenComposition();

            FormulaCompositionResponse response =
                    service.updateLine(formulaId, a1.getId(), editNotIncluded(water, true, null));

            assertThat(response.lines().get(0).notIncluded()).isTrue();
            assertThat(response.lines().get(0).notIncludedLevel()).isNull();
        }

        @Test
        @DisplayName("had the duplicate inherited a level, the grid's own full-replacement PUT would leave it stuck")
        void updateLine_throwsBusinessRule_when_aCopiedLineInheritedALevel() {
            // Why copyLines must NOT carry not_included_level: the grid resends the line's current values, so a copy
            // born with a level on a formula that is not a pre-mix can never be edited again.
            a1.setNotIncluded(true);
            a1.setNotIncludedLevel(NotIncludedLevel.THIS_PREMIX);
            givenUnlockedFormula();

            assertRefused(() -> service.updateLine(formulaId, a1.getId(), editNotIncluded(water, true, "THIS_PREMIX")),
                    "exception.formula.line.not.included.level.not.premix");
        }

        @Test
        @DisplayName("AC11: a level on a formula that is not a pre-mix is refused")
        void updateLine_throwsBusinessRule_when_levelOnNonPremixFormula() {
            givenUnlockedFormula();

            assertRefused(() -> service.updateLine(formulaId, a1.getId(), editNotIncluded(water, true, "THIS_PREMIX")),
                    "exception.formula.line.not.included.level.not.premix");
        }

        @Test
        @DisplayName("an unknown level code is refused with its own message naming the value, never a 500")
        void updateLine_throwsBusinessRule_when_levelCodeUnknown() {
            formula.setIsPremix(true);
            givenUnlockedFormula();

            assertThatThrownBy(
                    () -> service.updateLine(formulaId, a1.getId(), editNotIncluded(water, true, "this_premix")))
                    .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo("exception.formula.line.not.included.level.unknown");
                        assertThat(ex.getParameters()).containsExactly("this_premix");
                    });
        }

        @Test
        @DisplayName("S7: making a formula a pre-mix is refused while a ticked line has no level")
        void requireEveryNotIncludedLineHasLevel_throwsBusinessRule_when_aTickedLineHasNoLevel() {
            when(lineRepository.countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull(formulaId)).thenReturn(2L);

            assertRefused(() -> service.requireEveryNotIncludedLineHasLevel(formulaId),
                    "exception.formula.premix.not.included.level.missing");
        }

        @Test
        @DisplayName("S7: a formula whose ticked lines all have a level may become a pre-mix")
        void requireEveryNotIncludedLineHasLevel_passes_when_everyTickedLineHasALevel() {
            when(lineRepository.countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull(formulaId)).thenReturn(0L);

            service.requireEveryNotIncludedLineHasLevel(formulaId);

            verify(lineRepository).countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull(formulaId);
        }

        @Test
        @DisplayName("S7: a formula that stops being a pre-mix has its lines' levels cleared in one statement")
        void clearNotIncludedLevels_clearsTheLevels_when_formulaStopsBeingAPremix() {
            when(lineRepository.clearNotIncludedLevels(formulaId)).thenReturn(3);

            service.clearNotIncludedLevels(formulaId);

            verify(lineRepository).clearNotIncludedLevels(formulaId);
        }
    }

    @Nested
    @DisplayName("AC10 - the formula_premix_use record, rule S6")
    class PremixUsageReconciliation {

        @Test
        @DisplayName("AC10: the shipped flow - an empty line, then a PUT naming the pre-mix - records the use")
        void updateLine_recordsTheUse_when_anEmptyLineIsPointedAtAPremix() {
            Formula base = premix("PMX-BASE-01");
            givenComposition();
            when(formulaRepository.findById(base.getId())).thenReturn(Optional.of(base));
            givenPremixNestsNothing(base);
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(base.getId()));

            FormulaCompositionResponse response = service.updateLine(formulaId, a2.getId(), editPremix(base, "5"));

            assertThat(response.lines()).extracting(FormulaLineResponse::premixCode).contains("PMX-BASE-01");
            assertThat(recordedUses(formulaId)).containsExactly(base.getId());
            verify(auditService).recordLineMaterialAdded(formula, "PMX-BASE-01");
        }

        @Test
        @DisplayName("F9: two writes that both read an empty record each insert idempotently rather than throwing")
        void updateLine_insertsIdempotently_when_twoWritesRaceOnTheSamePremix() {
            Formula base = premix("PMX-BASE-01");
            givenComposition();
            when(formulaRepository.findById(base.getId())).thenReturn(Optional.of(base));
            givenPremixNestsNothing(base);
            // Both writes read the record BEFORE either insert lands - the unserialised read-modify-write.
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(base.getId()));
            when(premixUseRepository.findPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of());

            service.updateLine(formulaId, a2.getId(), editPremix(base, "5"));
            service.updateLine(formulaId, a2.getId(), editPremix(base, "6"));

            assertThat(recordedUses(formulaId)).containsExactly(base.getId(), base.getId());
            verify(premixUseRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("AC10: a use already recorded is not inserted twice when a second line names the same pre-mix")
        void updateLine_insertsNothing_when_theUseIsAlreadyRecorded() {
            Formula base = premix("PMX-BASE-01");
            a1.setRawMaterial(null);
            a1.setPremixFormula(base);
            givenComposition();
            when(formulaRepository.findById(base.getId())).thenReturn(Optional.of(base));
            givenPremixNestsNothing(base);
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(base.getId()));
            when(premixUseRepository.findPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(base.getId()));

            service.updateLine(formulaId, a2.getId(), editPremix(base, "3"));

            verifyNoUseWasInserted();
            verify(premixUseRepository, never()).deleteByFormula_IdAndPremixFormula_IdIn(any(UUID.class), anyList());
        }

        @Test
        @DisplayName("AC10: deleting the LAST line referencing a pre-mix deletes the use, taking the count to 1")
        void deleteLine_deletesTheUse_when_theLastReferencingLineGoes() {
            Formula base = premix("PMX-BASE-01");
            b1.setRawMaterial(null);
            b1.setPremixFormula(base);
            givenComposition();
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of());
            when(premixUseRepository.findPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(base.getId()));

            service.deleteLine(formulaId, b1.getId());

            verify(premixUseRepository).deleteByFormula_IdAndPremixFormula_IdIn(formulaId, List.of(base.getId()));
            verify(auditService).recordLineMaterialRemoved(formula, "PMX-BASE-01");
        }

        @Test
        @DisplayName("AC10: deleting one of TWO lines naming the same pre-mix keeps the use")
        void deleteLine_keepsTheUse_when_anotherLineStillReferencesThePremix() {
            Formula base = premix("PMX-BASE-01");
            b1.setRawMaterial(null);
            b1.setPremixFormula(base);
            givenComposition();
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(base.getId()));
            when(premixUseRepository.findPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(base.getId()));

            service.deleteLine(formulaId, b1.getId());

            verify(premixUseRepository, never()).deleteByFormula_IdAndPremixFormula_IdIn(any(UUID.class), anyList());
            verifyNoUseWasInserted();
        }

        @Test
        @DisplayName("swapping a line from one pre-mix to another moves the record and audits both halves")
        void updateLine_movesTheUse_when_premixSwapped() {
            Formula previous = premix("PMX-OLD");
            Formula wanted = premix("PMX-NEW");
            a1.setRawMaterial(null);
            a1.setPremixFormula(previous);
            givenComposition();
            when(formulaRepository.findById(wanted.getId())).thenReturn(Optional.of(wanted));
            givenPremixNestsNothing(wanted);
            when(lineRepository.findDistinctPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(wanted.getId()));
            when(premixUseRepository.findPremixFormulaIdsByFormulaId(formulaId)).thenReturn(List.of(previous.getId()));

            service.updateLine(formulaId, a1.getId(), editPremix(wanted, "6"));

            verify(premixUseRepository).deleteByFormula_IdAndPremixFormula_IdIn(formulaId, List.of(previous.getId()));
            assertThat(recordedUses(formulaId)).containsExactly(wanted.getId());
            verify(auditService).recordLineMaterialRemoved(formula, "PMX-OLD");
            verify(auditService).recordLineMaterialAdded(formula, "PMX-NEW");
        }

        @Test
        @DisplayName("moveLine and reorderLines change no reference, so the record is left alone")
        void moveLine_leavesTheRecordAlone_when_onlyPositionsChange() {
            givenComposition();

            service.moveLine(formulaId, b1.getId(), new MoveFormulaLineRequest("A", a1.getId()));

            verifyNoInteractions(premixUseRepository);
            verify(lineRepository, never()).findDistinctPremixFormulaIdsByFormulaId(any(UUID.class));
        }
    }

    @Nested
    @DisplayName("getPremixTree")
    class GetPremixTree {

        private Formula base;
        private UUID baseId;
        private FormulaPhase basePhase;
        private RawMaterial cheap;
        private RawMaterial dear;

        @BeforeEach
        void setUpPremix() {
            base = premix("PMX-BASE-01");
            baseId = base.getId();
            basePhase = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(baseId).label("A").sortOrder(0).build();
            cheap = material("Cheap oil");
            dear = material("Dear extract");
        }

        private void givenBaseLines(FormulaPhaseLine... lines) {
            when(formulaRepository.findById(baseId)).thenReturn(Optional.of(base));
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(baseId))).thenReturn(List.of(lines));
        }

        @Test
        @DisplayName("AC2: the tree serves each leaf's share and its price at the requested site, and the client's weighted sum is 3.00")
        void getPremixTree_servesSharesAndPrices_when_twoLeavesAtFiftyPercent() {
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "50", false),
                    premixLine(baseId, basePhase, 1, dear, null, "50", false));
            when(siteDataService.findSiteData(anyList(), eq(siteId)))
                    .thenReturn(List.of(siteData(cheap, "RM-1", "2.00", "EUR", "kg", "Olea Europaea Oil"),
                            siteData(dear, "RM-2", "4.00", "EUR", "kg", "Rosa Canina Extract")));

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            assertThat(tree.premixFormulaId()).isEqualTo(baseId);
            assertThat(tree.industrialSiteId()).isEqualTo(siteId);
            assertThat(tree.totalPercent()).isEqualByComparingTo("100");
            assertThat(tree.depth()).isEqualTo(1);
            assertThat(tree.nodes()).hasSize(2);
            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::currencyCode).containsOnly("EUR");
            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::unitCode).containsOnly("kg");
            assertThat(tree.nodes().get(0).inciNames()).containsExactly("Olea Europaea Oil");
            // The verdict stays client-side; this is the arithmetic composition-math.ts performs on what we served.
            assertThat(weightedPricePerKg(tree.nodes())).isEqualByComparingTo("3.00");
        }

        @Test
        @DisplayName("AC3: the same pre-mix read for another site is priced with that other site's figures")
        void getPremixTree_usesTheRequestedSitePrices_when_readForAnotherSite() {
            UUID otherSiteId = UUID.randomUUID();
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "50", false),
                    premixLine(baseId, basePhase, 1, dear, null, "50", false));
            when(siteDataService.findSiteData(anyList(), eq(otherSiteId))).thenReturn(List
                    .of(siteData(cheap, "RM-1", "6.00", "EUR", "kg"), siteData(dear, "RM-2", "10.00", "EUR", "kg")));

            PremixTreeResponse tree = service.getPremixTree(baseId, otherSiteId);

            assertThat(tree.industrialSiteId()).isEqualTo(otherSiteId);
            assertThat(weightedPricePerKg(tree.nodes())).isEqualByComparingTo("8.00");
        }

        @Test
        @DisplayName("AC4: a leaf with no association at the site carries three nulls; one priced in another currency carries that currency")
        void getPremixTree_reportsTheFiguresAsStored_when_aLeafIsUnpricedOrForeign() {
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "50", false),
                    premixLine(baseId, basePhase, 1, dear, null, "50", false));
            when(siteDataService.findSiteData(anyList(), eq(siteId))).thenReturn(
                    List.of(siteData(cheap, null, null, null, null), siteData(dear, "RM-2", "4.00", "USD", "kg")));

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            PremixTreeNodeResponse unpriced = tree.nodes().get(0);
            // All FOUR null is "no rawmaterial_site row at all", which is AC4's "no code for this site"
            assertThat(unpriced.rawMaterialSiteCode()).isNull();
            assertThat(unpriced.pricePerKg()).isNull();
            assertThat(unpriced.currencyCode()).isNull();
            assertThat(unpriced.unitCode()).isNull();
            assertThat(tree.nodes().get(1).rawMaterialSiteCode()).isEqualTo("RM-2");
            assertThat(tree.nodes().get(1).currencyCode()).isEqualTo("USD");
        }

        @Test
        @DisplayName("AC4: a leaf WITH a site code but no price carries the code, which is what separates it from a leaf with no row at all")
        void getPremixTree_servesTheSiteCode_when_theRowExistsButThePriceIsNull() {
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "50", false),
                    premixLine(baseId, basePhase, 1, dear, null, "50", false));
            when(siteDataService.findSiteData(anyList(), eq(siteId))).thenReturn(
                    List.of(siteData(cheap, "RM-1", null, null, null), siteData(dear, null, null, null, null)));

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            PremixTreeNodeResponse referencedButUnpriced = tree.nodes().get(0);
            assertThat(referencedButUnpriced.rawMaterialSiteCode()).isEqualTo("RM-1");
            assertThat(referencedButUnpriced.pricePerKg()).isNull();
            PremixTreeNodeResponse notAtThisSite = tree.nodes().get(1);
            assertThat(notAtThisSite.rawMaterialSiteCode()).isNull();
            assertThat(notAtThisSite.pricePerKg()).isNull();
        }

        @Test
        @DisplayName("AC5: a pre-mix totalling 95 is served as entered, never normalised to 100")
        void getPremixTree_servesTheTotalAsEntered_when_itDoesNotReachOneHundred() {
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "45", false),
                    premixLine(baseId, basePhase, 1, dear, null, "50", false));
            when(siteDataService.findSiteData(anyList(), eq(siteId))).thenReturn(
                    List.of(siteData(cheap, "RM-1", "2.00", "EUR", "kg"), siteData(dear, "RM-2", "4.00", "EUR", "kg")));

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            assertThat(tree.totalPercent()).isEqualByComparingTo("95");
            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::percentInPremix)
                    .containsExactly(new BigDecimal("45"), new BigDecimal("50"));
        }

        @Test
        @DisplayName("a line with no percentage reads 0, an EMPTY line contributes no node, and a filled QSP line takes 100 - S")
        void getPremixTree_appliesTheFourLineStates_when_thePremixHasAllOfThem() {
            FormulaPhaseLine typed = premixLine(baseId, basePhase, 0, cheap, null, "30", false);
            FormulaPhaseLine untyped = premixLine(baseId, basePhase, 1, dear, null, null, false);
            FormulaPhaseLine empty = premixLine(baseId, basePhase, 2, null, null, "99", false);
            FormulaPhaseLine qsp = premixLine(baseId, basePhase, 3, water, null, null, true);
            givenBaseLines(typed, untyped, empty, qsp);
            when(siteDataService.findSiteData(anyList(), eq(siteId)))
                    .thenReturn(List.of(siteData(cheap, "RM-1", "2.00", "EUR", "kg"),
                            siteData(dear, "RM-2", "4.00", "EUR", "kg"), siteData(water, "RM-3", "1.00", "EUR", "kg")));

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::nodeId).containsExactly(typed.getId(),
                    untyped.getId(), qsp.getId());
            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::percentInPremix)
                    .containsExactly(new BigDecimal("30"), BigDecimal.ZERO, new BigDecimal("70"));
            assertThat(tree.totalPercent()).isEqualByComparingTo("100");
        }

        @Test
        @DisplayName("an over-filled pre-mix gives its QSP line a NEGATIVE share, which is not floored")
        void getPremixTree_servesANegativeQspShare_when_thePremixIsOverFilled() {
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "120", false),
                    premixLine(baseId, basePhase, 1, water, null, null, true));
            when(siteDataService.findSiteData(anyList(), eq(siteId))).thenReturn(List
                    .of(siteData(cheap, "RM-1", "2.00", "EUR", "kg"), siteData(water, "RM-3", "1.00", "EUR", "kg")));

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            assertThat(tree.nodes().get(1).percentInPremix()).isEqualByComparingTo("-20");
        }

        @Test
        @DisplayName("AC8, AC9, AC-E1, AC-E2: a nested pre-mix node names its level, lists no INCI, carries no price, and exposes its own exclusion")
        void getPremixTree_expandsANestedPremix_when_aLineReferencesOne() {
            Formula nested = Formula.builder().id(UUID.randomUUID()).code("PMX-NESTED").isPremix(true).build();
            FormulaPhase nestedPhase = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(nested.getId()).label("")
                    .sortOrder(0).build();
            FormulaPhaseLine nestedLeaf = premixLine(nested.getId(), nestedPhase, 0, dear, null, "100", false);
            nestedLeaf.setNotIncluded(true);
            nestedLeaf.setNotIncludedLevel(NotIncludedLevel.FINAL_FORMULA);
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "60", false),
                    premixLine(baseId, basePhase, 1, null, nested, "40", false));
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(nested.getId()))).thenReturn(List.of(nestedLeaf));
            when(siteDataService.findSiteData(anyList(), eq(siteId)))
                    .thenReturn(List.of(siteData(cheap, "RM-1", "2.00", "EUR", "kg"),
                            siteData(dear, "RM-2", "4.00", "EUR", "kg", "Rosa Canina Extract")));

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            PremixTreeNodeResponse nestedNode = tree.nodes().get(1);
            assertThat(nestedNode.premixFormulaId()).isEqualTo(nested.getId());
            assertThat(nestedNode.rawMaterialId()).isNull();
            // A nameless nested pre-mix falls back to its CODE, so the level is always identifiable (AC-E1)
            assertThat(nestedNode.name()).isEqualTo("PMX-NESTED");
            assertThat(nestedNode.inciNames()).isEmpty();
            assertThat(nestedNode.rawMaterialSiteCode()).isNull();
            assertThat(nestedNode.pricePerKg()).isNull();
            assertThat(nestedNode.currencyCode()).isNull();
            assertThat(nestedNode.unitCode()).isNull();
            assertThat(nestedNode.children()).hasSize(1);
            PremixTreeNodeResponse grandChild = nestedNode.children().get(0);
            assertThat(grandChild.depth()).isEqualTo(2);
            assertThat(grandChild.percentInPremix()).isEqualByComparingTo("100");
            assertThat(grandChild.inciNames()).containsExactly("Rosa Canina Extract");
            assertThat(grandChild.notIncluded()).isTrue();
            assertThat(grandChild.notIncludedLevel()).isEqualTo("FINAL_FORMULA");
            assertThat(tree.depth()).isEqualTo(2);
        }

        @Test
        @DisplayName("AC15: a typed 0 % is served as typed, an empty cell as not typed, and the QSP line as such - at every level")
        void getPremixTree_servesThePercentageTypedAndQspFlags_when_linesAreTypedEmptyAndQsp() {
            Formula nested = premix("PMX-NESTED");
            FormulaPhase nestedPhase = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(nested.getId()).label("")
                    .sortOrder(0).build();
            FormulaPhaseLine nestedTypedZero = premixLine(nested.getId(), nestedPhase, 0, dear, null, "0", false);
            FormulaPhaseLine nestedEmpty = premixLine(nested.getId(), nestedPhase, 1, cheap, null, null, false);
            FormulaPhaseLine nestedQsp = premixLine(nested.getId(), nestedPhase, 2, water, null, null, true);
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "60", false),
                    premixLine(baseId, basePhase, 1, null, nested, null, false),
                    premixLine(baseId, basePhase, 2, water, null, null, true));
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(nested.getId())))
                    .thenReturn(List.of(nestedTypedZero, nestedEmpty, nestedQsp));
            when(siteDataService.findSiteData(anyList(), eq(siteId))).thenReturn(List.of());

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::percentageTyped).containsExactly(true, false,
                    true);
            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::qspLine).containsExactly(false, false, true);
            List<PremixTreeNodeResponse> grandChildren = tree.nodes().get(1).children();
            assertThat(grandChildren).extracting(PremixTreeNodeResponse::depth).containsOnly(2);
            assertThat(grandChildren).extracting(PremixTreeNodeResponse::percentageTyped).containsExactly(true, false,
                    true);
            assertThat(grandChildren).extracting(PremixTreeNodeResponse::qspLine).containsExactly(false, false, true);
            // The figures are unchanged: the typed 0 and the empty cell both read 0, the QSP line takes 100 - S
            assertThat(grandChildren).extracting(PremixTreeNodeResponse::percentInPremix)
                    .containsExactly(BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("100"));
            assertThat(tree.nodes()).extracting(PremixTreeNodeResponse::percentInPremix)
                    .containsExactly(new BigDecimal("60"), BigDecimal.ZERO, new BigDecimal("40"));
        }

        @Test
        @DisplayName("every leaf of the whole tree is priced in ONE batched call, whatever the number of levels")
        void getPremixTree_resolvesEveryLeafInOneCall_when_theTreeIsNested() {
            Formula nested = premix("PMX-NESTED");
            FormulaPhase nestedPhase = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(nested.getId()).label("")
                    .sortOrder(0).build();
            givenBaseLines(premixLine(baseId, basePhase, 0, cheap, null, "60", false),
                    premixLine(baseId, basePhase, 1, null, nested, "40", false));
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(nested.getId())))
                    .thenReturn(List.of(premixLine(nested.getId(), nestedPhase, 0, dear, null, "100", false)));
            when(siteDataService.findSiteData(anyList(), eq(siteId))).thenReturn(
                    List.of(siteData(cheap, "RM-1", "2.00", "EUR", "kg"), siteData(dear, "RM-2", "4.00", "EUR", "kg")));

            service.getPremixTree(baseId, siteId);

            verify(siteDataService, times(1)).findSiteData(anyList(), eq(siteId));
        }

        @Test
        @DisplayName("the walk stops at five levels and refuses nothing, so pre-existing data still renders")
        void getPremixTree_stopsAtFiveLevels_when_theDataNestsDeeper() {
            List<Formula> chain = new ArrayList<>();
            for (int level = 0; level <= FormulaCompositionService.MAX_PREMIX_DEPTH; level++) {
                chain.add(premix("PMX-LEVEL-" + level));
            }
            when(formulaRepository.findById(chain.get(0).getId())).thenReturn(Optional.of(chain.get(0)));
            // Only five generations of lines are ever loaded, which is the cap: the sixth formula appears as a node
            // at the last depth and is deliberately never expanded.
            for (int level = 0; level < FormulaCompositionService.MAX_PREMIX_DEPTH; level++) {
                Formula owner = chain.get(level);
                FormulaPhase phase = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(owner.getId()).label("")
                        .sortOrder(0).build();
                when(lineRepository.findCompositionByFormulaIdIn(Set.of(owner.getId()))).thenReturn(
                        List.of(premixLine(owner.getId(), phase, 0, null, chain.get(level + 1), "100", false)));
            }

            PremixTreeResponse tree = service.getPremixTree(chain.get(0).getId(), siteId);

            assertThat(tree.depth()).isEqualTo(FormulaCompositionService.MAX_PREMIX_DEPTH);
            assertThat(deepestNode(tree.nodes()).children()).isEmpty();
            verifyNoInteractions(siteDataService);
        }

        @Test
        @DisplayName("an empty pre-mix reads a total of 0 and no node, rather than failing the client's non-optional number")
        void getPremixTree_servesZeroAndNoNodes_when_thePremixHasNoIngredients() {
            givenBaseLines();

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            assertThat(tree.nodes()).isEmpty();
            assertThat(tree.totalPercent()).isEqualByComparingTo("0");
            assertThat(tree.depth()).isZero();
            assertThat(tree.name()).isEqualTo("PMX-BASE-01 base");
            verifyNoInteractions(siteDataService);
        }

        @Test
        @DisplayName("a pre-mix whose name is null is served as an empty string on the TREE, which renders the code beside it")
        void getPremixTree_servesAnEmptyName_when_theFormulaHasNone() {
            base.setName(null);
            givenBaseLines();

            PremixTreeResponse tree = service.getPremixTree(baseId, siteId);

            assertThat(tree.name()).isEmpty();
            assertThat(tree.code()).isEqualTo("PMX-BASE-01");
        }

        @Test
        @DisplayName("getPremixTree of an unknown formula is a 404")
        void getPremixTree_throwsResourceNotFound_when_formulaMissing() {
            when(formulaRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getPremixTree(MISSING_ID, siteId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        /** What {@code composition-math.ts#priceOfNodes} does with what we serve: the share-weighted sum. */
        private BigDecimal weightedPricePerKg(List<PremixTreeNodeResponse> nodes) {
            return nodes
                    .stream().map(node -> node.pricePerKg().multiply(node.percentInPremix())
                            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        private PremixTreeNodeResponse deepestNode(List<PremixTreeNodeResponse> nodes) {
            PremixTreeNodeResponse node = nodes.get(0);
            return node.children().isEmpty() ? node : deepestNode(node.children());
        }
    }

    @Nested
    @DisplayName("findPremixTreeNodes - the batched trees the variant cost is priced from (MP-729 AC4)")
    class FindPremixTreeNodes {

        private FormulaPhaseLine line(Formula owner, int sortOrder, RawMaterial material, Formula nested,
                String percentage) {
            FormulaPhase phase = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(owner.getId()).label("A")
                    .sortOrder(0).build();
            return premixLine(owner.getId(), phase, sortOrder, material, nested, percentage, false);
        }

        @Test
        @DisplayName("several nested pre-mixes are read with ONE line query per generation and ONE leaf resolution per site")
        void findPremixTreeNodes_readsOneQueryPerGeneration_when_severalPremixesNest() {
            Formula first = premix("PMX-A");
            Formula second = premix("PMX-B");
            Formula firstInner = premix("PMX-A1");
            Formula secondInner = premix("PMX-B1");
            RawMaterial cheap = material("Cheap oil");
            RawMaterial dear = material("Dear extract");
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(first.getId(), second.getId())))
                    .thenReturn(List.of(line(first, 0, cheap, null, "50"), line(first, 1, null, firstInner, "50"),
                            line(second, 0, null, secondInner, "100")));
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(firstInner.getId(), secondInner.getId())))
                    .thenReturn(
                            List.of(line(firstInner, 0, dear, null, "100"), line(secondInner, 0, dear, null, "100")));
            when(siteDataService.findSiteData(anyList(), eq(siteId))).thenReturn(
                    List.of(siteData(cheap, "RM-1", "2.00", "EUR", "kg"), siteData(dear, "RM-2", "4.00", "EUR", "kg")));

            Map<UUID, List<PremixTreeNodeResponse>> nodes =
                    service.findPremixTreeNodes(Map.of(siteId, Set.of(first.getId(), second.getId()))).get(siteId);

            List<PremixTreeNodeResponse> firstNodes = nodes.get(first.getId());
            assertThat(firstNodes).extracting(PremixTreeNodeResponse::rawMaterialId).containsExactly(cheap.getId(),
                    null);
            assertThat(firstNodes.get(0).pricePerKg()).isEqualByComparingTo("2.00");
            assertThat(firstNodes.get(1).children()).singleElement()
                    .satisfies(child -> assertThat(child.pricePerKg()).isEqualByComparingTo("4.00"));
            assertThat(nodes.get(second.getId())).singleElement()
                    .satisfies(node -> assertThat(node.premixFormulaId()).isEqualTo(secondInner.getId()));
            verify(lineRepository, times(2)).findCompositionByFormulaIdIn(any(Set.class));
            verify(siteDataService, times(1)).findSiteData(anyList(), eq(siteId));
            verify(formulaRepository, never()).findById(any(UUID.class));
        }

        @Test
        @DisplayName("the same pre-mix needed at two sites is read once and priced at each site")
        void findPremixTreeNodes_pricesEachSite_when_aPremixIsNeededAtTwoSites() {
            Formula base = premix("PMX-A");
            RawMaterial cheap = material("Cheap oil");
            UUID otherSiteId = UUID.randomUUID();
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(base.getId())))
                    .thenReturn(List.of(line(base, 0, cheap, null, "100")));
            when(siteDataService.findSiteData(anyList(), eq(siteId)))
                    .thenReturn(List.of(siteData(cheap, "RM-1", "2.00", "EUR", "kg")));
            when(siteDataService.findSiteData(anyList(), eq(otherSiteId)))
                    .thenReturn(List.of(siteData(cheap, "RM-9", "3.00", "EUR", "kg")));

            Map<UUID, Map<UUID, List<PremixTreeNodeResponse>>> nodesBySite = service
                    .findPremixTreeNodes(Map.of(siteId, Set.of(base.getId()), otherSiteId, Set.of(base.getId())));

            assertThat(nodesBySite.get(siteId).get(base.getId()).get(0).pricePerKg()).isEqualByComparingTo("2.00");
            assertThat(nodesBySite.get(otherSiteId).get(base.getId()).get(0).pricePerKg()).isEqualByComparingTo("3.00");
            verify(lineRepository, times(1)).findCompositionByFormulaIdIn(any(Set.class));
        }

        @Test
        @DisplayName("an empty request reads nothing")
        void findPremixTreeNodes_queriesNothing_when_noPremixRequested() {
            assertThat(service.findPremixTreeNodes(Map.of())).isEmpty();

            verifyNoInteractions(lineRepository, siteDataService);
        }
    }

    @Nested
    @DisplayName("getScreeningRawMaterials")
    class GetScreeningRawMaterials {

        private static final ZonedDateTime CREATED = ZonedDateTime.parse("2026-10-01T08:00:00Z");
        private static final ZonedDateTime MODIFIED = ZonedDateTime.parse("2026-10-15T14:30:00Z");

        private AlertLabel gmo;
        private AlertLabel palmOil;

        @BeforeEach
        void setUpLabels() {
            gmo = AlertLabel.builder().id(UUID.randomUUID()).name("GMO").build();
            palmOil = AlertLabel.builder().id(UUID.randomUUID()).name("Palm oil").build();
        }

        private void givenWaterAndGlycerin() {
            a1.setPercentage(new BigDecimal("70"));
            b1.setPercentage(new BigDecimal("30"));
            when(formulaRepository.findById(formulaId)).thenReturn(Optional.of(formula));
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(formulaId))).thenReturn(List.of(a1, a2, b1));
        }

        private RawMaterialWarning warning(RawMaterial material, AlertLabel label, Pictogram pictogram, String notes,
                ZonedDateTime modified) {
            RawMaterialWarning warning = RawMaterialWarning.builder().id(UUID.randomUUID()).rawMaterial(material)
                    .alertLabel(label).pictogram(pictogram).notes(notes).build();
            warning.setCreatedDate(CREATED);
            warning.setModifiedDate(modified);
            return warning;
        }

        @Test
        @DisplayName("an unknown formula is a 404, and no line, label or warning is read")
        void getScreeningRawMaterials_throwsResourceNotFound_when_formulaMissing() {
            when(formulaRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getScreeningRawMaterials(MISSING_ID))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .extracting(ex -> ((BaseException) ex).getMessageKey())
                    .isEqualTo("exception.formula.not.found.by.id");
            verifyNoInteractions(lineRepository, warningService);
        }

        @Test
        @DisplayName("serves the rows, the labels in the order read, and each row's own warnings in label order")
        void getScreeningRawMaterials_attachesEachRowsWarnings_when_warningsExist() {
            // Given
            givenWaterAndGlycerin();
            List<UUID> rowIds = List.of(water.getId(), glycerin.getId());
            when(warningService.findActiveAlertLabels()).thenReturn(List.of(gmo, palmOil));
            when(warningService.findActiveWarnings(rowIds))
                    .thenReturn(List.of(warning(water, palmOil, Pictogram.RED, "Contains palm derivatives", MODIFIED),
                            warning(glycerin, gmo, Pictogram.GREEN, null, null),
                            warning(water, gmo, Pictogram.QUESTION, "Supplier to confirm", null)));

            // When
            FormulaScreeningResponse screening = service.getScreeningRawMaterials(formulaId);

            // Then
            assertThat(screening.formulaId()).isEqualTo(formulaId);
            assertThat(screening.isPremix()).isFalse();
            assertThat(screening.alertLabels()).extracting(ScreeningAlertLabelResponse::id).containsExactly(gmo.getId(),
                    palmOil.getId());
            assertThat(screening.alertLabels()).extracting(ScreeningAlertLabelResponse::name).containsExactly("GMO",
                    "Palm oil");

            ScreeningRawMaterialRowResponse waterRow = screening.rows().get(0);
            assertThat(waterRow.rawMaterialId()).isEqualTo(water.getId());
            assertThat(waterRow.totalPercentage()).isEqualByComparingTo("70");
            assertThat(waterRow.phases()).containsExactly("A");
            assertThat(waterRow.warnings()).extracting(ScreeningWarningResponse::alertLabelId)
                    .containsExactly(gmo.getId(), palmOil.getId());
            assertThat(waterRow.warnings().get(1).pictogram()).isEqualTo(Pictogram.RED);
            assertThat(waterRow.warnings().get(1).notes()).isEqualTo("Contains palm derivatives");
            assertThat(waterRow.warnings().get(1).lastUpdatedAt()).isEqualTo(MODIFIED);

            ScreeningRawMaterialRowResponse glycerinRow = screening.rows().get(1);
            assertThat(glycerinRow.rawMaterialId()).isEqualTo(glycerin.getId());
            assertThat(glycerinRow.warnings()).hasSize(1);
            assertThat(glycerinRow.warnings().get(0).notes()).isEmpty();
            assertThat(glycerinRow.warnings().get(0).lastUpdatedAt()).isEqualTo(CREATED);

            verify(warningService, times(1)).findActiveWarnings(rowIds);
        }

        @Test
        @DisplayName("a row with no warning gets an empty list, and a warning whose label is not served is left out")
        void getScreeningRawMaterials_servesAnEmptyList_when_aRowHasNoServedWarning() {
            // Given - the label is not among the served (active) labels
            givenWaterAndGlycerin();
            AlertLabel unserved = AlertLabel.builder().id(UUID.randomUUID()).name("Retired").build();
            when(warningService.findActiveAlertLabels()).thenReturn(List.of(gmo));
            when(warningService.findActiveWarnings(List.of(water.getId(), glycerin.getId())))
                    .thenReturn(List.of(warning(water, unserved, Pictogram.RED, null, null)));

            // When
            FormulaScreeningResponse screening = service.getScreeningRawMaterials(formulaId);

            // Then
            assertThat(screening.rows()).hasSize(2).allSatisfy(row -> assertThat(row.warnings()).isEmpty());
        }

        @Test
        @DisplayName("a formula with no ingredient serves no row, still serves the labels, and asks warnings for no material")
        void getScreeningRawMaterials_servesNoRow_when_theFormulaIsEmpty() {
            // Given - the warnings call answers Mockito's default empty list; the service itself skips the query
            when(formulaRepository.findById(formulaId)).thenReturn(Optional.of(formula));
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(formulaId))).thenReturn(List.of(a2));
            when(warningService.findActiveAlertLabels()).thenReturn(List.of(gmo));

            // When
            FormulaScreeningResponse screening = service.getScreeningRawMaterials(formulaId);

            // Then
            assertThat(screening.rows()).isEmpty();
            assertThat(screening.alertLabels()).hasSize(1);
            verify(warningService, times(1)).findActiveWarnings(List.of());
        }

        @Test
        @DisplayName("a pre-mix formula keeps its FINAL_FORMULA lines and serves isPremix true")
        void getScreeningRawMaterials_keepsFinalFormulaLines_when_theFormulaIsAPremix() {
            // Given
            formula.setIsPremix(true);
            b1.setNotIncluded(true);
            b1.setNotIncludedLevel(NotIncludedLevel.FINAL_FORMULA);
            givenWaterAndGlycerin();

            // When
            FormulaScreeningResponse screening = service.getScreeningRawMaterials(formulaId);

            // Then
            assertThat(screening.isPremix()).isTrue();
            assertThat(screening.rows()).extracting(ScreeningRawMaterialRowResponse::rawMaterialId)
                    .containsExactly(water.getId(), glycerin.getId());
        }

        @Test
        @DisplayName("a chain MAX_PREMIX_DEPTH pre-mixes deep below an ordinary formula is read to its deepest ingredient")
        void getScreeningRawMaterials_readsTheDeepestLevel_when_anOrdinaryFormulaHoldsAFullChain() {
            // Given - formula -> PX-1 -> ... -> PX-5 -> water: six generations of lines, one more than the tree loads
            when(formulaRepository.findById(formulaId)).thenReturn(Optional.of(formula));
            UUID owner = formulaId;
            for (int level = 1; level <= FormulaCompositionService.MAX_PREMIX_DEPTH; level++) {
                Formula nested = premix("PX-" + level);
                FormulaPhase phase = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(owner).label("A")
                        .sortOrder(0).build();
                when(lineRepository.findCompositionByFormulaIdIn(Set.of(owner)))
                        .thenReturn(List.of(premixLine(owner, phase, 0, null, nested, "100", false)));
                owner = nested.getId();
            }
            FormulaPhase deepest = FormulaPhase.builder().id(UUID.randomUUID()).formulaId(owner).label("A").sortOrder(0)
                    .build();
            when(lineRepository.findCompositionByFormulaIdIn(Set.of(owner)))
                    .thenReturn(List.of(premixLine(owner, deepest, 0, water, null, "100", false)));

            // When
            FormulaScreeningResponse screening = service.getScreeningRawMaterials(formulaId);

            // Then
            assertThat(screening.rows()).extracting(ScreeningRawMaterialRowResponse::rawMaterialId)
                    .containsExactly(water.getId());
            assertThat(screening.rows().get(0).viaPremixCodes()).containsExactly("PX-1", "PX-2", "PX-3", "PX-4",
                    "PX-5");
            verify(lineRepository, times(FormulaCompositionService.SCREENING_GENERATIONS))
                    .findCompositionByFormulaIdIn(any(Set.class));
        }
    }

    @Nested
    @DisplayName("findPremixTotals - the ingredient search's figure")
    class FindPremixTotals {

        @Test
        @DisplayName("AC5: a pre-mix totalling 95 reads 95, one completed by a QSP line reads exactly 100")
        void findPremixTotals_derivesTheTotal_when_thePremixHasFilledLines() {
            UUID ninetyFive = UUID.randomUUID();
            UUID completed = UUID.randomUUID();
            when(lineRepository.findFilledLineShares(List.of(ninetyFive, completed)))
                    .thenReturn(List.of(new PremixLineShareRow(ninetyFive, false, new BigDecimal("45")),
                            new PremixLineShareRow(ninetyFive, false, new BigDecimal("50")),
                            new PremixLineShareRow(completed, false, new BigDecimal("30")),
                            new PremixLineShareRow(completed, true, null)));

            Map<UUID, BigDecimal> totals = service.findPremixTotals(List.of(ninetyFive, completed));

            assertThat(totals.get(ninetyFive)).isEqualByComparingTo("95");
            assertThat(totals.get(completed)).isEqualByComparingTo("100");
        }

        @Test
        @DisplayName("a pre-mix with no filled line is absent from the map, so the search defaults its total to 0")
        void findPremixTotals_returnsNoEntry_when_thePremixIsEmpty() {
            UUID empty = UUID.randomUUID();
            when(lineRepository.findFilledLineShares(List.of(empty))).thenReturn(List.of());

            assertThat(service.findPremixTotals(List.of(empty))).isEmpty();
        }

        @Test
        @DisplayName("findPremixTotals queries nothing for an empty candidate list")
        void findPremixTotals_queriesNothing_when_noCandidates() {
            assertThat(service.findPremixTotals(List.of())).isEmpty();

            verifyNoInteractions(lineRepository);
        }
    }
}
