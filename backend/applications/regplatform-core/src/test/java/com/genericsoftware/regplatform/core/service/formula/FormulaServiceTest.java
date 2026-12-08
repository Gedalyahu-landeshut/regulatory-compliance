package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPremixUse;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.ChangeFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.formula.CreateFormulaRequest;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCreationSource;
import com.genericsoftware.regplatform.core.dto.formula.FormulaResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaSearchCriteria;
import com.genericsoftware.regplatform.core.dto.formula.PremixCandidateResponse;
import com.genericsoftware.regplatform.core.dto.formula.UnlockFormulaCompositionRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPremixUseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.formula.PremixCandidateRow;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FormulaService Unit Tests")
class FormulaServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    /** Standard status codes the service never names, so {@link FormulaWorkflow} no longer declares them. */
    private static final String IN_SUBMISSION = "IN_SUBMISSION";
    private static final String SUBMISSION_ACCEPTED = "SUBMISSION_ACCEPTED";
    private static final String VALIDATED = "VALIDATED";

    /** Admin-created statuses: one leaving the composition editable, one locking it, one deactivated. */
    private static final String CUSTOM_UNLOCKED = "LAB_REVIEW";
    private static final String CUSTOM_LOCKED = "CLIENT_HOLD";
    private static final String CUSTOM_RETIRED = "RETIRED_CUSTOM";

    @Mock
    private FormulaRepository repository;

    @Mock
    private FormulaStatusRepository statusRepository;

    @Mock
    private FormulaPremixUseRepository premixUseRepository;

    @Mock
    private VariantRepository variantRepository;

    @Mock
    private SiteReferenceDataRepository siteRepository;

    @Mock
    private TeamMemberRepository teamMemberRepository;

    @Mock
    private FormulaAuditService auditService;

    @Mock
    private FormulaCompositionService compositionService;

    @InjectMocks
    private FormulaService service;

    private UUID formulaId;
    private UUID variantId;
    private UUID siteId;
    private UUID formulatorId;
    private Variant variant;
    private Site site;
    private TeamMember formulator;
    private FormulaStatus development;
    private FormulaStatus submissionRejected;
    private FormulaStatus validated;
    private FormulaStatus validatedActive;
    private FormulaStatus archived;
    private FormulaStatus customUnlocked;
    private FormulaStatus customLocked;
    private Map<String, FormulaStatus> standardStatuses;

    @BeforeEach
    void setUp() {
        formulaId = UUID.randomUUID();
        variantId = UUID.randomUUID();
        siteId = UUID.randomUUID();
        formulatorId = UUID.randomUUID();

        variant = Variant.builder().id(variantId).code("PRJ5234MA-1").name("Rose").build();
        site = Site.builder().id(siteId).code("SITE-A").name("Lyon Plant").build();
        formulator = TeamMember.builder().id(formulatorId).username("mdupont").displayName("M. Dupont").initials("MD")
                .build();

        development = status(FormulaWorkflow.DEVELOPMENT, "Development", false, true);
        submissionRejected = status(FormulaWorkflow.SUBMISSION_REJECTED, "Submission rejected", false, true);
        validated = status(VALIDATED, "Validated", true, true);
        validatedActive = status(FormulaWorkflow.VALIDATED_ACTIVE, "Validated - Active", true, true);
        archived = status(FormulaWorkflow.ARCHIVED, "Archived", true, true);
        customUnlocked = status(CUSTOM_UNLOCKED, "Lab review", false, false);
        customLocked = status(CUSTOM_LOCKED, "Client hold", true, false);
        standardStatuses = Map.of(FormulaWorkflow.DEVELOPMENT, development, IN_SUBMISSION,
                status(IN_SUBMISSION, "In submission", false, true), SUBMISSION_ACCEPTED,
                status(SUBMISSION_ACCEPTED, "Submission accepted", false, true), FormulaWorkflow.SUBMISSION_REJECTED,
                submissionRejected, VALIDATED, validated, FormulaWorkflow.VALIDATED_ACTIVE, validatedActive,
                FormulaWorkflow.ARCHIVED, archived);
    }

    private static FormulaStatus status(String code, String label, boolean locks, boolean standard) {
        return FormulaStatus.builder().id(UUID.randomUUID()).code(code).label(label).color("#DBEAFE")
                .locksComposition(locks).displayOrder(10).standard(standard).active(true).build();
    }

    private Formula formulaIn(FormulaStatus status) {
        return Formula.builder().id(formulaId).variant(variant).code("PRJ5234MA-1.04").externalCode("ERP-1")
                .name("Base").site(site).formulator(formulator).status(status).notes("initial notes").isPremix(false)
                .build();
    }

    private static UpdateFormulaRequest emptyUpdate() {
        return new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("create initialises the status to DEVELOPMENT when the source is blank")
        void create_initialisesDevelopmentStatus_when_sourceIsBlank() {
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", "ERP-1", "Base",
                    siteId, formulatorId, "v1 reason", "notes", FormulaCreationSource.BLANK, null);
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.create(request);

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.DEVELOPMENT);
            assertThat(response.duplicatedFromCode()).isNull();
            assertThat(response.isPremix()).isFalse();
            verify(auditService).recordCreated(any(Formula.class), eq("Blank formula"));
            verify(compositionService, never()).copyComposition(any(UUID.class), any(UUID.class));
        }

        @Test
        @DisplayName("create stores the version reason and the notes as two independent fields")
        void create_storesVersionReasonAndNotesSeparately_when_bothSupplied() {
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", "ERP-1", "Base",
                    siteId, formulatorId, "Reformulated to remove allergen", "Batch ran cloudy at 40C",
                    FormulaCreationSource.BLANK, null);
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.create(request);

            assertThat(response.versionReason()).isEqualTo("Reformulated to remove allergen");
            assertThat(response.notes()).isEqualTo("Batch ran cloudy at 40C");
        }

        @Test
        @DisplayName("create leaves the version reason null when the request omits it")
        void create_leavesVersionReasonNull_when_omitted() {
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.BLANK, null);
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.create(request);

            assertThat(response.versionReason()).isNull();
        }

        @Test
        @DisplayName("create records the source code as provenance and still starts in DEVELOPMENT when duplicating")
        void create_recordsProvenanceAndStartsInDevelopment_when_duplicating() {
            UUID sourceId = UUID.randomUUID();
            Formula source = Formula.builder().id(sourceId).variant(variant).code("PRJ5234MA-1.03").site(site)
                    .formulator(formulator).status(validatedActive).isPremix(false).build();
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.DUPLICATE_OTHER, sourceId);
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);
            when(repository.findById(sourceId)).thenReturn(Optional.of(source));
            UUID createdId = UUID.randomUUID();
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> {
                Formula saved = invocation.getArgument(0);
                saved.setId(createdId);
                return saved;
            });

            FormulaResponse response = service.create(request);

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.DEVELOPMENT);
            assertThat(response.duplicatedFromCode()).isEqualTo("PRJ5234MA-1.03");
            verify(auditService).recordCreated(any(Formula.class), eq("Duplicated from PRJ5234MA-1.03"));
            verify(compositionService).copyComposition(sourceId, createdId);
        }

        @ParameterizedTest
        @ValueSource(strings = {"DUPLICATE_LAST", "DUPLICATE_OTHER"})
        @DisplayName("create copies the source's general operating procedure in BOTH duplicate modes (AC12)")
        void create_copiesGeneralProcedureFromSource_when_duplicating(String mode) {
            // Given - the general procedure lives on the FORMULA row, which copyComposition never touches, and it is
            // not a field of the request: if this path does not read it from the source, AC12 is lost with no error
            UUID sourceId = UUID.randomUUID();
            Formula source = sourceFormula(sourceId, "Heat phase A to 75 °C, then disperse phase B.");
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.valueOf(mode), sourceId);
            givenCreationSucceeds();
            when(repository.findById(sourceId)).thenReturn(Optional.of(source));

            // When
            service.create(request);

            // Then - the duplicate carries the text, and the source is a different object that still carries its own
            Formula created = savedFormula();
            assertThat(created.getOperatingProcedure()).isEqualTo("Heat phase A to 75 °C, then disperse phase B.");
            assertThat(created).isNotSameAs(source);
            assertThat(source.getOperatingProcedure()).isEqualTo("Heat phase A to 75 °C, then disperse phase B.");
            // The phase procedures and the line instructions ride the composition copy, delegated here and asserted
            // against the real schema by FormulaCompositionProceduresControllerIT
            verify(compositionService).copyComposition(eq(sourceId), any(UUID.class));
        }

        @Test
        @DisplayName("create leaves the general operating procedure null on a blank creation")
        void create_leavesGeneralProcedureNull_when_creationIsBlank() {
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.BLANK, null);
            givenCreationSucceeds();

            service.create(request);

            assertThat(savedFormula().getOperatingProcedure()).isNull();
            verify(compositionService, never()).copyComposition(any(UUID.class), any(UUID.class));
        }

        @Test
        @DisplayName("create copies a source that has no general procedure as null rather than failing")
        void create_leavesGeneralProcedureNull_when_sourceHasNone() {
            UUID sourceId = UUID.randomUUID();
            Formula source = sourceFormula(sourceId, null);
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.DUPLICATE_OTHER, sourceId);
            givenCreationSucceeds();
            when(repository.findById(sourceId)).thenReturn(Optional.of(source));

            service.create(request);

            assertThat(savedFormula().getOperatingProcedure()).isNull();
        }

        private Formula sourceFormula(UUID sourceId, String operatingProcedure) {
            return Formula.builder().id(sourceId).variant(variant).code("PRJ5234MA-1.03").site(site)
                    .formulator(formulator).status(validatedActive).isPremix(false)
                    .operatingProcedure(operatingProcedure).build();
        }

        private void givenCreationSucceeds() {
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> {
                Formula saved = invocation.getArgument(0);
                saved.setId(UUID.randomUUID());
                return saved;
            });
        }

        /** The one entity handed to {@code save}, so an assertion reads what was really written. */
        private Formula savedFormula() {
            ArgumentCaptor<Formula> captor = ArgumentCaptor.forClass(Formula.class);
            verify(repository).save(captor.capture());
            return captor.getValue();
        }

        @Test
        @DisplayName("create rejects a duplicate formula code")
        void create_throwsDuplicate_when_codeAlreadyExists() {
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.BLANK, null);
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(true);

            assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class)
                    .hasMessage("exception.formula.code.already.exists");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("create rejects a duplicate source that names no source formula")
        void create_throwsBusinessRule_when_duplicateSourceHasNoSourceFormula() {
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.DUPLICATE_LAST, null);
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);

            assertThatThrownBy(() -> service.create(request)).isInstanceOf(BusinessRuleException.class)
                    .hasMessage("exception.formula.source.formula.required");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("create rejects a blank source that nevertheless names a source formula")
        void create_throwsBusinessRule_when_blankSourceNamesSourceFormula() {
            CreateFormulaRequest request = new CreateFormulaRequest(variantId, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.BLANK, UUID.randomUUID());
            when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
            when(siteRepository.findById(siteId)).thenReturn(Optional.of(site));
            when(teamMemberRepository.findById(formulatorId)).thenReturn(Optional.of(formulator));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);

            assertThatThrownBy(() -> service.create(request)).isInstanceOf(BusinessRuleException.class)
                    .hasMessage("exception.formula.source.formula.unexpected");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("create reports the missing variant rather than a raw foreign key failure")
        void create_throwsNotFound_when_variantMissing() {
            CreateFormulaRequest request = new CreateFormulaRequest(MISSING_ID, "PRJ5234MA-1.04", null, null, siteId,
                    formulatorId, null, null, FormulaCreationSource.BLANK, null);
            when(variantRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.create(request)).isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("exception.variant.not.found.by.id");
            verify(repository, never()).save(any(Formula.class));
        }
    }

    @Nested
    @DisplayName("update - the locked-site rule (§2.1)")
    class LockedSite {

        @Test
        @DisplayName("update refuses an industrial site change when the composition is locked")
        void update_throwsResourceInUse_when_siteChangedOnLockedFormula() {
            Formula entity = formulaIn(validated);
            UUID newSiteId = UUID.randomUUID();
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            UpdateFormulaRequest request = new UpdateFormulaRequest(Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.of(newSiteId), Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.empty());

            assertThatThrownBy(() -> service.update(formulaId, request)).isInstanceOf(ResourceInUseException.class)
                    .hasMessage("exception.formula.site.locked");

            assertThat(entity.getSite().getId()).isEqualTo(siteId);
            verify(repository, never()).save(any(Formula.class));
            verify(auditService, never()).recordAttributeModified(any(Formula.class), any(String.class),
                    any(String.class), any(String.class));
        }

        @Test
        @DisplayName("update allows an industrial site change while the composition is unlocked")
        void update_appliesSiteChange_when_compositionUnlocked() {
            Formula entity = formulaIn(development);
            UUID newSiteId = UUID.randomUUID();
            Site newSite = Site.builder().id(newSiteId).code("SITE-B").name("Nantes Plant").build();
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(siteRepository.findById(newSiteId)).thenReturn(Optional.of(newSite));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request = new UpdateFormulaRequest(Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.of(newSiteId), Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.empty());

            FormulaResponse response = service.update(formulaId, request);

            assertThat(response.industrialSiteId()).isEqualTo(newSiteId);
            verify(auditService).recordAttributeModified(entity, "industrialSiteId", "Lyon Plant", "Nantes Plant");
        }

        @Test
        @DisplayName("update accepts the site field on a locked formula when the value is unchanged")
        void update_succeeds_when_lockedFormulaResubmitsSameSite() {
            Formula entity = formulaIn(validated);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(siteId),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

            FormulaResponse response = service.update(formulaId, request);

            assertThat(response.industrialSiteId()).isEqualTo(siteId);
            verify(auditService, never()).recordAttributeModified(any(Formula.class), any(String.class),
                    any(String.class), any(String.class));
        }
    }

    @Nested
    @DisplayName("update - audit entries and the pre-mix rule (§4.5, §6.2)")
    class UpdateAttributes {

        @Test
        @DisplayName("update records one audit entry per changed attribute and none for unchanged ones")
        void update_recordsOneEntryPerChangedAttribute_when_someFieldsUnchanged() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.existsByCodeIgnoreCaseAndIdNot("PRJ5234MA-1.05", formulaId)).thenReturn(false);
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request = new UpdateFormulaRequest(Optional.of("PRJ5234MA-1.05"), Optional.of("ERP-1"),
                    Optional.of("Reworked base"), Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.empty());

            service.update(formulaId, request);

            verify(auditService).recordAttributeModified(entity, "code", "PRJ5234MA-1.04", "PRJ5234MA-1.05");
            verify(auditService).recordAttributeModified(entity, "name", "Base", "Reworked base");
            verify(auditService, never()).recordAttributeModified(any(Formula.class), eq("externalCode"),
                    any(String.class), any(String.class));
        }

        @Test
        @DisplayName("update records the formulator change using display names, not identifiers")
        void update_recordsDisplayNames_when_formulatorChanged() {
            Formula entity = formulaIn(development);
            UUID newFormulatorId = UUID.randomUUID();
            TeamMember newFormulator = TeamMember.builder().id(newFormulatorId).username("smartin")
                    .displayName("S. Martin").initials("SM").build();
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(teamMemberRepository.findById(newFormulatorId)).thenReturn(Optional.of(newFormulator));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.of(newFormulatorId), Optional.empty(), Optional.empty(), Optional.empty());

            service.update(formulaId, request);

            verify(auditService).recordAttributeModified(entity, "formulatorId", "M. Dupont", "S. Martin");
        }

        @Test
        @DisplayName("update refuses to clear the pre-mix flag while daughter formulas consume the formula")
        void update_throwsResourceInUse_when_premixClearedWhileDaughtersExist() {
            Formula entity = formulaIn(development);
            entity.setIsPremix(true);
            Formula daughter = Formula.builder().id(UUID.randomUUID()).variant(variant).code("PRJ5234MA-2.01")
                    .site(site).formulator(formulator).status(development).build();
            FormulaPremixUse use = FormulaPremixUse.builder().formula(daughter).premixFormula(entity).build();
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(premixUseRepository.findByPremixFormula_Id(formulaId)).thenReturn(List.of(use));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(false));

            assertThatThrownBy(() -> service.update(formulaId, request)).isInstanceOf(ResourceInUseException.class)
                    .hasMessage("exception.formula.premix.in.use");

            assertThat(entity.getIsPremix()).isTrue();
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("update clears the pre-mix flag when no daughter formula consumes the formula")
        void update_clearsPremixFlag_when_noDaughtersExist() {
            Formula entity = formulaIn(development);
            entity.setIsPremix(true);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(premixUseRepository.findByPremixFormula_Id(formulaId)).thenReturn(List.of());
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(false));

            FormulaResponse response = service.update(formulaId, request);

            assertThat(response.isPremix()).isFalse();
            verify(auditService).recordAttributeModified(entity, "isPremix", "Yes", "No");
        }

        @Test
        @DisplayName("MP-691 S7: turning the pre-mix flag OFF clears that formula's line levels in the same transaction")
        void update_clearsLineLevels_when_premixFlagTurnedOff() {
            Formula entity = formulaIn(development);
            entity.setIsPremix(true);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(premixUseRepository.findByPremixFormula_Id(formulaId)).thenReturn(List.of());
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(false));

            service.update(formulaId, request);

            verify(compositionService).clearNotIncludedLevels(formulaId);
            verify(compositionService, never()).requireEveryNotIncludedLineHasLevel(any(UUID.class));
        }

        @Test
        @DisplayName("MP-691 S7: turning the pre-mix flag ON is refused while a ticked line has no level, and writes nothing")
        void update_throwsBusinessRule_when_premixFlagTurnedOnWithALevellessTickedLine() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            doThrow(new BusinessRuleException("exception.formula.premix.not.included.level.missing"))
                    .when(compositionService).requireEveryNotIncludedLineHasLevel(formulaId);
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(true));

            assertThatThrownBy(() -> service.update(formulaId, request)).isInstanceOf(BusinessRuleException.class)
                    .hasMessage("exception.formula.premix.not.included.level.missing");

            assertThat(entity.getIsPremix()).isFalse();
            verify(repository, never()).save(any(Formula.class));
            verify(auditService, never()).recordAttributeModified(any(Formula.class), eq("isPremix"), any(String.class),
                    any(String.class));
        }

        @Test
        @DisplayName("MP-691 S7: turning the pre-mix flag ON checks the lines but clears nothing")
        void update_checksTheLines_when_premixFlagTurnedOn() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(true));

            service.update(formulaId, request);

            verify(compositionService).requireEveryNotIncludedLineHasLevel(formulaId);
            verify(compositionService, never()).clearNotIncludedLevels(any(UUID.class));
        }

        @Test
        @DisplayName("update turns the pre-mix flag on without consulting the daughter lookup")
        void update_setsPremixFlag_when_turnedOn() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(true));

            FormulaResponse response = service.update(formulaId, request);

            assertThat(response.isPremix()).isTrue();
            verify(premixUseRepository, never()).findByPremixFormula_Id(any(UUID.class));
            verify(auditService).recordAttributeModified(entity, "isPremix", "No", "Yes");
        }

        @Test
        @DisplayName("update rejects a code already taken by another formula")
        void update_throwsDuplicate_when_codeTakenByAnotherFormula() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.existsByCodeIgnoreCaseAndIdNot("PRJ5234MA-1.05", formulaId)).thenReturn(true);
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.of("PRJ5234MA-1.05"), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

            assertThatThrownBy(() -> service.update(formulaId, request)).isInstanceOf(DuplicateResourceException.class)
                    .hasMessage("exception.formula.code.already.exists");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("update leaves every field untouched when the request is empty")
        void update_writesNoAuditEntries_when_requestIsEmpty() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.update(formulaId, emptyUpdate());

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.04");
            verify(auditService, never()).recordAttributeModified(any(Formula.class), any(String.class),
                    any(String.class), any(String.class));
        }

        @Test
        @DisplayName("update records a versionReason change under its field key with previous and new values")
        void update_recordsAttributeModified_when_versionReasonChanged() {
            Formula entity = formulaIn(development);
            entity.setVersionReason("Initial version");
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.of("Allergen removed"), Optional.empty(), Optional.empty());

            FormulaResponse response = service.update(formulaId, request);

            assertThat(response.versionReason()).isEqualTo("Allergen removed");
            verify(auditService).recordAttributeModified(entity, "versionReason", "Initial version",
                    "Allergen removed");
        }

        @Test
        @DisplayName("update records the first version reason with a null previous value")
        void update_recordsNullPreviousValue_when_versionReasonSetForFirstTime() {
            Formula entity = formulaIn(development);

            assertThat(entity.getVersionReason()).isNull();
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.of("Allergen removed"), Optional.empty(), Optional.empty());

            service.update(formulaId, request);

            verify(auditService).recordAttributeModified(entity, "versionReason", null, "Allergen removed");
        }

        @Test
        @DisplayName("update writes no versionReason audit entry when the value is resubmitted unchanged")
        void update_writesNoAuditEntry_when_versionReasonUnchanged() {
            Formula entity = formulaIn(development);
            entity.setVersionReason("Initial version");
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request =
                    new UpdateFormulaRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.of("Initial version"), Optional.empty(), Optional.empty());

            service.update(formulaId, request);

            verify(auditService, never()).recordAttributeModified(any(Formula.class), eq("versionReason"),
                    any(String.class), any(String.class));
        }

        @Test
        @DisplayName("update audits versionReason and notes as two independent attributes")
        void update_recordsSeparateEntries_when_versionReasonAndNotesBothChanged() {
            Formula entity = formulaIn(development);
            entity.setVersionReason("Initial version");
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UpdateFormulaRequest request = new UpdateFormulaRequest(Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.empty(), Optional.empty(), Optional.of("Allergen removed"),
                    Optional.of("Reworked the emulsifier"), Optional.empty());

            FormulaResponse response = service.update(formulaId, request);

            assertThat(response.versionReason()).isEqualTo("Allergen removed");
            assertThat(response.notes()).isEqualTo("Reworked the emulsifier");
            verify(auditService).recordAttributeModified(entity, "versionReason", "Initial version",
                    "Allergen removed");
            verify(auditService).recordAttributeModified(entity, "notes", "initial notes", "Reworked the emulsifier");
        }
    }

    @Nested
    @DisplayName("changeStatus - the MP-709 status rules")
    class ChangeStatus {

        @ParameterizedTest(name = "DEVELOPMENT -> {0}")
        @ValueSource(strings = {IN_SUBMISSION, SUBMISSION_ACCEPTED, VALIDATED, FormulaWorkflow.ARCHIVED})
        @DisplayName("AC1 - changeStatus moves a Development formula straight to any standard status")
        void changeStatus_succeeds_when_movingFromDevelopmentToAnyStandardStatus(String targetCode) {
            FormulaStatus target = standardStatuses.get(targetCode);
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(targetCode)).thenReturn(Optional.of(target));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.changeStatus(formulaId, new ChangeFormulaStatusRequest(targetCode, null));

            assertThat(response.statusCode()).isEqualTo(targetCode);
            verify(auditService).recordStatusChanged(entity, development, target, null);
        }

        @Test
        @DisplayName("AC1 - changeStatus moves a Development formula straight to Submission rejected with a reason")
        void changeStatus_succeeds_when_rejectingFromDevelopmentWithReason() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.SUBMISSION_REJECTED))
                    .thenReturn(Optional.of(submissionRejected));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.SUBMISSION_REJECTED, "  Stability failed  "));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.SUBMISSION_REJECTED);
            verify(auditService).recordStatusChanged(entity, development, submissionRejected, "Stability failed");
        }

        @Test
        @DisplayName("AC1/AC7 - changeStatus activates a Development formula directly and archives the active one")
        void changeStatus_archivesIncumbent_when_activatingStraightFromDevelopment() {
            Formula entity = formulaIn(development);
            Formula incumbent = activeIncumbent();
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.VALIDATED_ACTIVE))
                    .thenReturn(Optional.of(validatedActive));
            when(repository.findFirstByVariant_IdAndStatus_CodeAndIdNot(variantId, FormulaWorkflow.VALIDATED_ACTIVE,
                    formulaId)).thenReturn(Optional.of(incumbent));
            when(statusRepository.findByCode(FormulaWorkflow.ARCHIVED)).thenReturn(Optional.of(archived));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.VALIDATED_ACTIVE, null));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.VALIDATED_ACTIVE);
            assertThat(incumbent.getStatus()).isEqualTo(archived);
            verify(auditService).recordSystemStatusChanged(incumbent, validatedActive, archived,
                    "Automatically archived - PRJ5234MA-1.04 became Validated - Active");
            verify(auditService).recordStatusChanged(entity, development, validatedActive, null);
        }

        @Test
        @DisplayName("AC2 - changeStatus moves a Development formula to a custom status that does not lock")
        void changeStatus_succeeds_when_movingFromDevelopmentToCustomUnlockedStatus() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(CUSTOM_UNLOCKED)).thenReturn(Optional.of(customUnlocked));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.changeStatus(formulaId, new ChangeFormulaStatusRequest(CUSTOM_UNLOCKED, null));

            assertThat(response.statusCode()).isEqualTo(CUSTOM_UNLOCKED);
            verify(auditService).recordStatusChanged(entity, development, customUnlocked, null);
        }

        @Test
        @DisplayName("AC2 - changeStatus moves a formula from a custom status that does not lock back to Development")
        void changeStatus_succeeds_when_movingFromCustomUnlockedStatusToDevelopment() {
            Formula entity = formulaIn(customUnlocked);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.changeStatus(formulaId, new ChangeFormulaStatusRequest(FormulaWorkflow.DEVELOPMENT, null));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.DEVELOPMENT);
            verify(auditService).recordStatusChanged(entity, customUnlocked, development, null);
        }

        @Test
        @DisplayName("AC3 - changeStatus moves a Validated formula to Archived")
        void changeStatus_succeeds_when_movingFromValidatedToArchived() {
            Formula entity = formulaIn(validated);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.ARCHIVED)).thenReturn(Optional.of(archived));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.changeStatus(formulaId, new ChangeFormulaStatusRequest(FormulaWorkflow.ARCHIVED, null));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.ARCHIVED);
            verify(auditService).recordStatusChanged(entity, validated, archived, null);
        }

        @Test
        @DisplayName("AC3/AC7 - changeStatus archives the variant's previously active formula when activating another")
        void changeStatus_archivesIncumbent_when_activatingAnotherFormula() {
            Formula entity = formulaIn(validated);
            Formula incumbent = activeIncumbent();
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.VALIDATED_ACTIVE))
                    .thenReturn(Optional.of(validatedActive));
            when(repository.findFirstByVariant_IdAndStatus_CodeAndIdNot(variantId, FormulaWorkflow.VALIDATED_ACTIVE,
                    formulaId)).thenReturn(Optional.of(incumbent));
            when(statusRepository.findByCode(FormulaWorkflow.ARCHIVED)).thenReturn(Optional.of(archived));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.VALIDATED_ACTIVE, null));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.VALIDATED_ACTIVE);
            assertThat(incumbent.getStatus()).isEqualTo(archived);
            verify(auditService).recordSystemStatusChanged(incumbent, validatedActive, archived,
                    "Automatically archived - PRJ5234MA-1.04 became Validated - Active");
            verify(auditService).recordStatusChanged(entity, validated, validatedActive, null);
        }

        @Test
        @DisplayName("AC7 - changeStatus activates without archiving when the variant has no active formula")
        void changeStatus_archivesNothing_when_variantHasNoActiveFormula() {
            Formula entity = formulaIn(validated);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.VALIDATED_ACTIVE))
                    .thenReturn(Optional.of(validatedActive));
            when(repository.findFirstByVariant_IdAndStatus_CodeAndIdNot(variantId, FormulaWorkflow.VALIDATED_ACTIVE,
                    formulaId)).thenReturn(Optional.empty());
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response = service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.VALIDATED_ACTIVE, null));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.VALIDATED_ACTIVE);
            verify(auditService, never()).recordSystemStatusChanged(any(Formula.class), any(FormulaStatus.class),
                    any(FormulaStatus.class), any(String.class));
        }

        @Test
        @DisplayName("changeStatus archives an active formula by hand without activating another")
        void changeStatus_leavesVariantWithoutActiveFormula_when_archivingActiveFormulaByHand() {
            Formula entity = formulaIn(validatedActive);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.ARCHIVED)).thenReturn(Optional.of(archived));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.changeStatus(formulaId, new ChangeFormulaStatusRequest(FormulaWorkflow.ARCHIVED, null));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.ARCHIVED);
            verify(repository, never()).findFirstByVariant_IdAndStatus_CodeAndIdNot(any(UUID.class), any(String.class),
                    any(UUID.class));
            verify(auditService, never()).recordSystemStatusChanged(any(Formula.class), any(FormulaStatus.class),
                    any(FormulaStatus.class), any(String.class));
        }

        @ParameterizedTest(name = "VALIDATED -> {0}")
        @ValueSource(strings = {FormulaWorkflow.DEVELOPMENT, IN_SUBMISSION})
        @DisplayName("AC3 - changeStatus refuses to leave Validated for a status that does not lock: unlock first")
        void changeStatus_throwsUnlockRequired_when_leavingValidatedForUnlockedStatus(String targetCode) {
            Formula entity = formulaIn(validated);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(targetCode)).thenReturn(Optional.of(standardStatuses.get(targetCode)));

            assertThatThrownBy(() -> service.changeStatus(formulaId, new ChangeFormulaStatusRequest(targetCode, null)))
                    .isInstanceOf(BusinessRuleException.class).hasMessage("exception.formula.status.unlock.required");

            assertThat(entity.getStatus()).isEqualTo(validated);
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("changeStatus reads the lock from a custom status's flag: leaving it for Development needs an unlock")
        void changeStatus_throwsUnlockRequired_when_leavingCustomLockingStatusForUnlockedStatus() {
            Formula entity = formulaIn(customLocked);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));

            assertThatThrownBy(() -> service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.DEVELOPMENT, null)))
                    .isInstanceOf(BusinessRuleException.class).hasMessage("exception.formula.status.unlock.required");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("changeStatus moves a formula from a custom locking status to another locking status")
        void changeStatus_succeeds_when_movingFromCustomLockingStatusToLockingStatus() {
            Formula entity = formulaIn(customLocked);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.ARCHIVED)).thenReturn(Optional.of(archived));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.changeStatus(formulaId, new ChangeFormulaStatusRequest(FormulaWorkflow.ARCHIVED, null));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.ARCHIVED);
            verify(auditService).recordStatusChanged(entity, customLocked, archived, null);
        }

        @Test
        @DisplayName("AC5 - changeStatus submits a formula without consulting its composition")
        void changeStatus_succeeds_when_submittingWithoutCheckingComposition() {
            FormulaStatus inSubmission = standardStatuses.get(IN_SUBMISSION);
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(IN_SUBMISSION)).thenReturn(Optional.of(inSubmission));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.changeStatus(formulaId, new ChangeFormulaStatusRequest(IN_SUBMISSION, null));

            assertThat(response.statusCode()).isEqualTo(IN_SUBMISSION);
            verifyNoInteractions(compositionService);
            verify(auditService).recordStatusChanged(entity, development, inSubmission, null);
        }

        @Test
        @DisplayName("AC6 - changeStatus requires a reason when rejecting a submission")
        void changeStatus_throwsBusinessRule_when_rejectionHasNoReason() {
            Formula entity = formulaIn(standardStatuses.get(IN_SUBMISSION));
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.SUBMISSION_REJECTED))
                    .thenReturn(Optional.of(submissionRejected));

            assertThatThrownBy(() -> service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.SUBMISSION_REJECTED, "   ")))
                    .isInstanceOf(BusinessRuleException.class).hasMessage("exception.formula.status.reason.required");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("AC6 - changeStatus requires a reason when rejecting straight from Development")
        void changeStatus_throwsBusinessRule_when_rejectionFromDevelopmentHasNoReason() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.SUBMISSION_REJECTED))
                    .thenReturn(Optional.of(submissionRejected));

            assertThatThrownBy(() -> service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.SUBMISSION_REJECTED, null)))
                    .isInstanceOf(BusinessRuleException.class).hasMessage("exception.formula.status.reason.required");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("changeStatus refuses to move a formula to the status it already holds")
        void changeStatus_throwsBusinessRule_when_targetIsCurrentStatus() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));

            assertThatThrownBy(() -> service.changeStatus(formulaId,
                    new ChangeFormulaStatusRequest(FormulaWorkflow.DEVELOPMENT, null)))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("exception.formula.status.transition.not.allowed");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("changeStatus refuses an inactive target status")
        void changeStatus_throwsBusinessRule_when_targetStatusInactive() {
            FormulaStatus retired = status(CUSTOM_RETIRED, "Retired", false, false);
            retired.setActive(false);
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(CUSTOM_RETIRED)).thenReturn(Optional.of(retired));

            assertThatThrownBy(
                    () -> service.changeStatus(formulaId, new ChangeFormulaStatusRequest(CUSTOM_RETIRED, null)))
                    .isInstanceOf(BusinessRuleException.class).hasMessage("exception.reference.data.inactive");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("changeStatus reports an unknown target status as not found")
        void changeStatus_throwsNotFound_when_targetStatusUnknown() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(CUSTOM_RETIRED)).thenReturn(Optional.empty());

            assertThatThrownBy(
                    () -> service.changeStatus(formulaId, new ChangeFormulaStatusRequest(CUSTOM_RETIRED, null)))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("exception.formula.status.not.found.by.code");
            verify(repository, never()).save(any(Formula.class));
        }

        private Formula activeIncumbent() {
            return Formula.builder().id(UUID.randomUUID()).variant(variant).code("PRJ5234MA-1.03").site(site)
                    .formulator(formulator).status(validatedActive).isPremix(false).build();
        }
    }

    @Nested
    @DisplayName("unlockComposition - §4.4")
    class UnlockComposition {

        @Test
        @DisplayName("unlockComposition returns a locked formula to Development and records both entries")
        void unlockComposition_returnsToDevelopment_when_compositionLocked() {
            Formula entity = formulaIn(validated);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.unlockComposition(formulaId, new UnlockFormulaCompositionRequest("  Needs rework  "));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.DEVELOPMENT);
            assertThat(response.locksComposition()).isFalse();
            verify(auditService).recordCompositionUnlocked(entity, "Needs rework");
            verify(auditService).recordStatusChanged(entity, validated, development, "Needs rework");
        }

        @Test
        @DisplayName("unlockComposition refuses a formula whose status does not lock the composition")
        void unlockComposition_throwsBusinessRule_when_compositionNotLocked() {
            Formula entity = formulaIn(development);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));

            assertThatThrownBy(
                    () -> service.unlockComposition(formulaId, new UnlockFormulaCompositionRequest("Needs rework")))
                    .isInstanceOf(BusinessRuleException.class).hasMessage("exception.formula.composition.not.locked");
            verify(repository, never()).save(any(Formula.class));
        }

        @Test
        @DisplayName("unlockComposition unlocks an archived formula, its only route back to rework")
        void unlockComposition_returnsToDevelopment_when_formulaArchived() {
            Formula entity = formulaIn(archived);
            when(repository.findById(formulaId)).thenReturn(Optional.of(entity));
            when(statusRepository.findByCode(FormulaWorkflow.DEVELOPMENT)).thenReturn(Optional.of(development));
            when(repository.save(any(Formula.class))).thenAnswer(invocation -> invocation.getArgument(0));

            FormulaResponse response =
                    service.unlockComposition(formulaId, new UnlockFormulaCompositionRequest("Reviving"));

            assertThat(response.statusCode()).isEqualTo(FormulaWorkflow.DEVELOPMENT);
            verify(auditService).recordCompositionUnlocked(entity, "Reviving");
        }
    }

    @Nested
    @DisplayName("reads")
    class Reads {

        @Test
        @DisplayName("findById reports a missing formula as not found")
        void findById_throwsNotFound_when_formulaMissing() {
            when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.findById(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("exception.formula.not.found.by.id");
        }

        @Test
        @DisplayName("search delegates to the specification and maps the page")
        void search_returnsMappedPage_when_criteriaProvided() {
            Pageable pageable = PageRequest.of(0, 20);
            Page<Formula> page = new PageImpl<>(List.of(formulaIn(development)), pageable, 1);
            when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
            FormulaSearchCriteria criteria =
                    new FormulaSearchCriteria(Optional.of("PRJ"), Optional.of(variantId), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(true));

            Page<FormulaResponse> result = service.search(criteria, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).code()).isEqualTo("PRJ5234MA-1.04");
        }

        @Test
        @DisplayName("search returns an empty page when nothing matches")
        void search_returnsEmptyPage_when_nothingMatches() {
            Pageable pageable = PageRequest.of(0, 20);
            when(repository.findAll(any(Specification.class), eq(pageable)))
                    .thenReturn(new PageImpl<>(List.of(), pageable, 0));
            FormulaSearchCriteria criteria =
                    new FormulaSearchCriteria(Optional.of("nope"), Optional.empty(), Optional.empty(), Optional.empty(),
                            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

            Page<FormulaResponse> result = service.search(criteria, pageable);

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }

        @Test
        @DisplayName("findDaughters returns the formulas consuming this one as a pre-mix, read in ONE fetch-joined query")
        void findDaughters_returnsConsumers_when_premixIsUsed() {
            Formula daughter = Formula.builder().id(UUID.randomUUID()).variant(variant).code("PRJ5234MA-2.01")
                    .site(site).formulator(formulator).status(development).isPremix(false).build();
            when(repository.existsById(formulaId)).thenReturn(true);
            when(premixUseRepository.findDaughterFormulasByPremixFormulaId(formulaId)).thenReturn(List.of(daughter));

            List<FormulaResponse> daughters = service.findDaughters(formulaId);

            assertThat(daughters).hasSize(1);
            assertThat(daughters.get(0).code()).isEqualTo("PRJ5234MA-2.01");
            assertThat(daughters.get(0).variantCode()).isEqualTo(variant.getCode());
            assertThat(daughters.get(0).industrialSiteName()).isEqualTo(site.getName());
            assertThat(daughters.get(0).formulatorName()).isEqualTo(formulator.getDisplayName());
            assertThat(daughters.get(0).statusLabel()).isEqualTo(development.getLabel());
            // The usage rows are NOT walked any more: doing so dereferenced four LAZY associations per daughter.
            verify(premixUseRepository, never()).findByPremixFormula_Id(any(UUID.class));
        }

        @Test
        @DisplayName("findDaughters reports a missing formula rather than returning an empty list")
        void findDaughters_throwsNotFound_when_formulaMissing() {
            when(repository.existsById(MISSING_ID)).thenReturn(false);

            assertThatThrownBy(() -> service.findDaughters(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("exception.formula.not.found.by.id");
        }
    }

    @Nested
    @DisplayName("searchPremixCandidates - the grid's ingredient search, MP-691")
    class SearchPremixCandidates {

        private static final UUID PREMIX_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

        @Test
        @DisplayName("AC1: a pre-mix still in DEVELOPMENT is offered, with its status carried for display only")
        void searchPremixCandidates_returnsADevelopmentPremix_when_itMatches() {
            when(repository.findPremixCandidates(eq("pmx"), eq("pmx"), any(Pageable.class)))
                    .thenReturn(List.of(new PremixCandidateRow(PREMIX_ID, "PMX-BASE-01", "Preservative base",
                            "DEVELOPMENT", "Development", "#93C5FD")));
            when(compositionService.findPremixTotals(List.of(PREMIX_ID)))
                    .thenReturn(Map.of(PREMIX_ID, new BigDecimal("95")));

            List<PremixCandidateResponse> candidates = service.searchPremixCandidates(" PMX ", siteId);

            assertThat(candidates).hasSize(1);
            PremixCandidateResponse candidate = candidates.get(0);
            assertThat(candidate.premixFormulaId()).isEqualTo(PREMIX_ID);
            assertThat(candidate.code()).isEqualTo("PMX-BASE-01");
            assertThat(candidate.name()).isEqualTo("Preservative base");
            assertThat(candidate.statusCode()).isEqualTo("DEVELOPMENT");
            assertThat(candidate.statusLabel()).isEqualTo("Development");
            assertThat(candidate.statusColor()).isEqualTo("#93C5FD");
            assertThat(candidate.premixTotalPercent()).isEqualByComparingTo("95");
        }

        @Test
        @DisplayName("AC5: a pre-mix with no composition reads a total of 0 rather than nothing at all")
        void searchPremixCandidates_defaultsTheTotalToZero_when_thePremixIsEmpty() {
            when(repository.findPremixCandidates(eq("pmx"), eq("pmx"), any(Pageable.class)))
                    .thenReturn(List.of(new PremixCandidateRow(PREMIX_ID, "PMX-EMPTY", null, "DEVELOPMENT",
                            "Development", "#93C5FD")));
            when(compositionService.findPremixTotals(List.of(PREMIX_ID))).thenReturn(Map.of());

            List<PremixCandidateResponse> candidates = service.searchPremixCandidates("pmx", siteId);

            assertThat(candidates.get(0).premixTotalPercent()).isEqualByComparingTo("0");
            assertThat(candidates.get(0).name()).isEmpty();
        }

        @Test
        @DisplayName("a blank term returns nothing and queries nothing, as on the raw-material side")
        void searchPremixCandidates_returnsEmptyList_when_termIsBlank() {
            assertThat(service.searchPremixCandidates("   ", siteId)).isEmpty();
            assertThat(service.searchPremixCandidates(null, siteId)).isEmpty();

            verifyNoInteractions(compositionService);
            verify(repository, never()).findPremixCandidates(any(String.class), any(String.class), any(Pageable.class));
        }

        @Test
        @DisplayName("no match asks for no total")
        void searchPremixCandidates_asksForNoTotal_when_nothingMatches() {
            when(repository.findPremixCandidates(eq("nope"), eq("nope"), any(Pageable.class))).thenReturn(List.of());

            assertThat(service.searchPremixCandidates("nope", siteId)).isEmpty();

            verifyNoInteractions(compositionService);
        }

        @Test
        @DisplayName("F10: the term's LIKE wildcards are escaped, so '%' and '_' are searched for literally")
        void searchPremixCandidates_escapesTheWildcards_when_theTermCarriesThem() {
            when(repository.findPremixCandidates(any(String.class), any(String.class), any(Pageable.class)))
                    .thenReturn(List.of());

            service.searchPremixCandidates("100%_pmx!", siteId);

            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            verify(repository).findPremixCandidates(eq("100%_pmx!"), captor.capture(), any(Pageable.class));
            // The escape character itself first, or escaping the wildcards would be undone by it.
            assertThat(captor.getValue()).isEqualTo("100!%!_pmx!!");
        }

        @Test
        @DisplayName("F10: the candidate query is capped, so the totals query is never asked for more than one page of ids")
        void searchPremixCandidates_capsTheQuery_when_theTermMatchesManyPremixes() {
            when(repository.findPremixCandidates(any(String.class), any(String.class), any(Pageable.class)))
                    .thenReturn(List.of());

            service.searchPremixCandidates("%", siteId);

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(repository).findPremixCandidates(eq("%"), eq("!%"), captor.capture());
            assertThat(captor.getValue().getPageNumber()).isZero();
            assertThat(captor.getValue().getPageSize()).isEqualTo(FormulaService.MAX_PREMIX_CANDIDATES);
            assertThat(captor.getValue().getSort().isSorted()).isFalse();
        }
    }
}
