package com.genericsoftware.regplatform.core.service.variant;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.variant.CreateVariantRequest;
import com.genericsoftware.regplatform.core.dto.variant.UpdateVariantRequest;
import com.genericsoftware.regplatform.core.dto.variant.VariantResponse;
import com.genericsoftware.regplatform.core.dto.variant.VariantSearchCriteria;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.formula.VariantFormulaCount;
import com.genericsoftware.regplatform.core.repository.formula.VariantFormulaSummary;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostService;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostService.CostPerKg;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("VariantService Unit Tests")
class VariantServiceTest {

    @Mock
    private VariantRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private FormulaRepository formulaRepository;

    @Mock
    private FormulaCostService formulaCostService;

    @InjectMocks
    private VariantService service;

    private UUID projectId;
    private Project project;
    private UUID variantId;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        project = Project.builder().id(projectId).name("Acme Mascara").code("PRJ5235MA").build();
        variantId = UUID.randomUUID();
    }

    /** Stubs both batch queries as returning nothing, i.e. every variant on the page has no formulas. */
    private void stubNoFormulas() {
        when(formulaRepository.countByVariantIdIn(anyCollection())).thenReturn(List.of());
        when(formulaRepository.findLatestByVariantIdIn(anyCollection())).thenReturn(List.of());
    }

    private static VariantFormulaSummary formulaRow(UUID variantId, String code, String statusCode,
            ZonedDateTime createdDate) {
        return new VariantFormulaSummary(variantId, UUID.randomUUID(), code, code + " name", statusCode, createdDate);
    }

    @Test
    @DisplayName("create returns a response when the project exists and code/name are unique")
    void create_returnsResponse_when_projectExistsAndUnique() {
        CreateVariantRequest request = new CreateVariantRequest(projectId, "Rose Shade", "VAR001", "Rose", "desc");
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(repository.existsByCodeIgnoreCase("VAR001")).thenReturn(false);
        when(repository.existsByProject_IdAndNameIgnoreCase(projectId, "Rose Shade")).thenReturn(false);
        when(repository.save(any(Variant.class))).thenAnswer(invocation -> {
            Variant saved = invocation.getArgument(0);
            saved.setId(variantId);
            return saved;
        });

        VariantResponse response = service.create(request);

        assertThat(response.id()).isEqualTo(variantId);
        assertThat(response.projectId()).isEqualTo(projectId);
        assertThat(response.name()).isEqualTo("Rose Shade");
        assertThat(response.code()).isEqualTo("VAR001");
        assertThat(response.shade()).isEqualTo("Rose");
        assertThat(response.texture()).isNull();
        assertThat(response.fragrance()).isNull();
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when the project does not exist")
    void create_throwsResourceNotFoundException_when_projectMissing() {
        CreateVariantRequest request = new CreateVariantRequest(projectId, "Rose Shade", "VAR001", null, null);
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when the code already exists")
    void create_throwsDuplicateResourceException_when_codeExists() {
        CreateVariantRequest request = new CreateVariantRequest(projectId, "Rose Shade", "VAR001", null, null);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(repository.existsByCodeIgnoreCase("VAR001")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when the name already exists in the project")
    void create_throwsDuplicateResourceException_when_nameExistsInProject() {
        CreateVariantRequest request = new CreateVariantRequest(projectId, "Rose Shade", "VAR001", null, null);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(repository.existsByCodeIgnoreCase("VAR001")).thenReturn(false);
        when(repository.existsByProject_IdAndNameIgnoreCase(projectId, "Rose Shade")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create translates a DataIntegrityViolationException into a DuplicateResourceException")
    void create_translatesDataIntegrityViolationException_when_databaseRejectsSave() {
        CreateVariantRequest request = new CreateVariantRequest(projectId, "Rose Shade", "VAR001", null, null);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(repository.existsByCodeIgnoreCase("VAR001")).thenReturn(false);
        when(repository.existsByProject_IdAndNameIgnoreCase(projectId, "Rose Shade")).thenReturn(false);
        when(repository.save(any(Variant.class))).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("findById returns a response when the variant exists")
    void findById_returnsResponse_when_variantExists() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        stubNoFormulas();

        VariantResponse response = service.findById(variantId);

        assertThat(response.id()).isEqualTo(variantId);
        assertThat(response.projectId()).isEqualTo(projectId);
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when the variant does not exist")
    void findById_throwsResourceNotFoundException_when_variantMissing() {
        when(repository.findById(variantId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(variantId)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("search delegates to the repository with the built specification and returns mapped results")
    void search_returnsMappedPage_when_criteriaProvided() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<Variant> page = new PageImpl<>(List.of(entity), pageable, 1);
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        stubNoFormulas();

        VariantSearchCriteria criteria = new VariantSearchCriteria(Optional.of(projectId), Optional.empty());
        Page<VariantResponse> result = service.search(criteria, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).id()).isEqualTo(variantId);
    }

    @Test
    @DisplayName("findById carries the latest formula's estimated cost per kg and its currency")
    void findById_returnsLatestFormulaCost_when_latestFormulaCosted() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        VariantFormulaSummary latest = formulaRow(variantId, "PRJ5235MA-1.02", "DEVELOPMENT", ZonedDateTime.now());
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(formulaRepository.countByVariantIdIn(anyCollection()))
                .thenReturn(List.of(new VariantFormulaCount(variantId, 2L)));
        when(formulaRepository.findLatestByVariantIdIn(anyCollection())).thenReturn(List.of(latest));
        when(formulaCostService.estimateCostPerKg(List.of(latest.id())))
                .thenReturn(Map.of(latest.id(), new CostPerKg(new BigDecimal("12.34"), "USD")));

        VariantResponse response = service.findById(variantId);

        assertThat(response.estCostPerKg()).isEqualByComparingTo("12.34");
        assertThat(response.estCostCurrencyCode()).isEqualTo("USD");
    }

    @Test
    @DisplayName("search costs every latest formula of the page in ONE call and maps each cost to its own variant")
    void search_batchesCostOnce_when_pageHasSeveralVariants() {
        UUID secondVariantId = UUID.randomUUID();
        Variant first = Variant.builder().id(variantId).project(project).name("Rose").code("VAR001").build();
        Variant second = Variant.builder().id(secondVariantId).project(project).name("Nude").code("VAR002").build();
        VariantFormulaSummary firstLatest = formulaRow(variantId, "F-1", "DEVELOPMENT", ZonedDateTime.now());
        VariantFormulaSummary secondLatest = formulaRow(secondVariantId, "F-2", "DEVELOPMENT", ZonedDateTime.now());
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(first, second), pageable, 2));
        when(formulaRepository.countByVariantIdIn(anyCollection())).thenReturn(List.of());
        when(formulaRepository.findLatestByVariantIdIn(anyCollection())).thenReturn(List.of(firstLatest, secondLatest));
        when(formulaCostService.estimateCostPerKg(anyCollection()))
                .thenReturn(Map.of(secondLatest.id(), new CostPerKg(new BigDecimal("3.50"), "EUR")));

        List<VariantResponse> result = service
                .search(new VariantSearchCriteria(Optional.of(projectId), Optional.empty()), pageable).getContent();

        // The first variant's latest formula could not be costed: both values are null, never a defaulted 0.
        assertThat(result.get(0).estCostPerKg()).isNull();
        assertThat(result.get(0).estCostCurrencyCode()).isNull();
        assertThat(result.get(1).estCostPerKg()).isEqualByComparingTo("3.50");
        assertThat(result.get(1).estCostCurrencyCode()).isEqualTo("EUR");
        verify(formulaCostService, times(1)).estimateCostPerKg(anyCollection());
    }

    @Test
    @DisplayName("findById carries a null cost and currency when the variant has no formula")
    void findById_returnsNullCost_when_noLatestFormula() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        stubNoFormulas();

        VariantResponse response = service.findById(variantId);

        assertThat(response.latestFormula()).isNull();
        assertThat(response.estCostPerKg()).isNull();
        assertThat(response.estCostCurrencyCode()).isNull();
    }

    @Test
    @DisplayName("update applies only the provided fields")
    void update_appliesProvidedFields_when_partialRequest() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(repository.save(any(Variant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        stubNoFormulas();

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of("Matte"), Optional.of("Floral"), Optional.of("#1a1a1a"));

        VariantResponse response = service.update(variantId, request);

        assertThat(response.name()).isEqualTo("Rose Shade");
        assertThat(response.code()).isEqualTo("VAR001");
        assertThat(response.texture()).isEqualTo("Matte");
        assertThat(response.fragrance()).isEqualTo("Floral");
        assertThat(response.color()).isEqualTo("#1a1a1a");
    }

    @Test
    @DisplayName("update persists the color when a valid hex value is provided")
    void update_persistsColor_when_validHexProvided() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(repository.save(any(Variant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        stubNoFormulas();

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of("#ff00ff"));

        VariantResponse response = service.update(variantId, request);

        assertThat(response.color()).isEqualTo("#ff00ff");
    }

    @Test
    @DisplayName("update clears the color when an explicit empty string sentinel is provided")
    void update_clearsColor_when_emptyStringProvided() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001")
                .color("#1a1a1a").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(repository.save(any(Variant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        stubNoFormulas();

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(""));

        VariantResponse response = service.update(variantId, request);

        assertThat(response.color()).isNull();
    }

    @Test
    @DisplayName("update leaves the color untouched when the field is omitted")
    void update_leavesColorUntouched_when_fieldOmitted() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001")
                .color("#1a1a1a").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(repository.save(any(Variant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        stubNoFormulas();

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        VariantResponse response = service.update(variantId, request);

        assertThat(response.color()).isEqualTo("#1a1a1a");
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when the variant does not exist")
    void update_throwsResourceNotFoundException_when_variantMissing() {
        when(repository.findById(variantId)).thenReturn(Optional.empty());

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.of("New Name"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> service.update(variantId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when the new code already exists")
    void update_throwsDuplicateResourceException_when_codeExists() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(repository.existsByCodeIgnoreCaseAndIdNot("VAR002", variantId)).thenReturn(true);

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.empty(), Optional.of("VAR002"),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> service.update(variantId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when the new name already exists in the project")
    void update_throwsDuplicateResourceException_when_nameExistsInProject() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(repository.existsByProject_IdAndNameIgnoreCaseAndIdNot(projectId, "Other Shade", variantId))
                .thenReturn(true);

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.of("Other Shade"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> service.update(variantId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete removes the variant when it exists and has no formulas")
    void delete_removesVariant_when_variantHasNoFormulas() {
        when(repository.existsById(variantId)).thenReturn(true);
        when(formulaRepository.countByVariant_Id(variantId)).thenReturn(0L);

        service.delete(variantId);

        verify(repository).deleteById(variantId);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when the variant does not exist")
    void delete_throwsResourceNotFoundException_when_variantMissing() {
        when(repository.existsById(variantId)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(variantId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete throws ResourceInUseException when the variant still has formulas")
    void delete_throwsResourceInUseException_when_variantHasFormulas() {
        when(repository.existsById(variantId)).thenReturn(true);
        when(formulaRepository.countByVariant_Id(variantId)).thenReturn(3L);

        assertThatThrownBy(() -> service.delete(variantId)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete translates a DataIntegrityViolationException into a ResourceInUseException when a formula "
            + "appears after the count")
    void delete_translatesDataIntegrityViolationException_when_databaseRejectsDelete() {
        when(repository.existsById(variantId)).thenReturn(true);
        when(formulaRepository.countByVariant_Id(variantId)).thenReturn(0L);
        doThrow(new DataIntegrityViolationException("fk_formula_variant")).when(repository).deleteById(variantId);

        assertThatThrownBy(() -> service.delete(variantId)).isInstanceOf(ResourceInUseException.class);
    }

    // --- MP-693 section E: the read-time formula pair -----------------------------------------------------------

    @Test
    @DisplayName("findById reports zero formulas and a null latest formula when the variant has none")
    void findById_reportsNoFormulas_when_variantHasNone() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        stubNoFormulas();

        VariantResponse response = service.findById(variantId);

        assertThat(response.totalFormulas()).isZero();
        assertThat(response.latestFormula()).isNull();
    }

    @Test
    @DisplayName("findById returns the most recently created formula regardless of status - AC5: an older "
            + "VALIDATED_ACTIVE never outranks a newer DEVELOPMENT")
    void findById_returnsNewestFormulaRegardlessOfStatus_when_olderFormulaIsValidatedActive() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        ZonedDateTime older = ZonedDateTime.parse("2026-01-10T09:00:00Z");
        ZonedDateTime newer = ZonedDateTime.parse("2026-03-22T09:00:00Z");
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(formulaRepository.countByVariantIdIn(anyCollection()))
                .thenReturn(List.of(new VariantFormulaCount(variantId, 2L)));
        // The repository orders latest-first, so the newer DEVELOPMENT formula is the first row.
        when(formulaRepository.findLatestByVariantIdIn(anyCollection()))
                .thenReturn(List.of(formulaRow(variantId, "VAR001-1.02", "DEVELOPMENT", newer),
                        formulaRow(variantId, "VAR001-1.01", "VALIDATED_ACTIVE", older)));

        VariantResponse response = service.findById(variantId);

        assertThat(response.totalFormulas()).isEqualTo(2);
        assertThat(response.latestFormula()).isNotNull();
        assertThat(response.latestFormula().code()).isEqualTo("VAR001-1.02");
        assertThat(response.latestFormula().status()).isEqualTo("DEVELOPMENT");
        assertThat(response.latestFormula().createdDate()).isEqualTo(newer);
        assertThat(response.latestFormula().id()).isNotNull();
    }

    @Test
    @DisplayName("findById breaks a created-date tie on code descending, keeping the repository's first row")
    void findById_breaksTieOnCodeDescending_when_twoFormulasShareACreatedDate() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        ZonedDateTime shared = ZonedDateTime.parse("2026-03-22T09:00:00Z");
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(formulaRepository.countByVariantIdIn(anyCollection()))
                .thenReturn(List.of(new VariantFormulaCount(variantId, 2L)));
        // Same createdDate: the query's "code DESC" tie-break puts VAR001-1.09 first.
        when(formulaRepository.findLatestByVariantIdIn(anyCollection()))
                .thenReturn(List.of(formulaRow(variantId, "VAR001-1.09", "DEVELOPMENT", shared),
                        formulaRow(variantId, "VAR001-1.08", "DEVELOPMENT", shared)));

        VariantResponse response = service.findById(variantId);

        assertThat(response.latestFormula().code()).isEqualTo("VAR001-1.09");
    }

    @Test
    @DisplayName("findById ranks a NULL-createdDate formula last, so an undated system-written row never wins")
    void findById_ranksNullCreatedDateLast_when_aFormulaHasNoAuditDate() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        ZonedDateTime dated = ZonedDateTime.parse("2026-01-10T09:00:00Z");
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(formulaRepository.countByVariantIdIn(anyCollection()))
                .thenReturn(List.of(new VariantFormulaCount(variantId, 2L)));
        // The query's CASE expression ranks NULL createdDate last, so the dated row comes first even though its
        // code sorts lower - a NULL date must never beat a real one.
        when(formulaRepository.findLatestByVariantIdIn(anyCollection()))
                .thenReturn(List.of(formulaRow(variantId, "VAR001-1.01", "DEVELOPMENT", dated),
                        formulaRow(variantId, "VAR001-1.99", "DEVELOPMENT", null)));

        VariantResponse response = service.findById(variantId);

        assertThat(response.latestFormula().code()).isEqualTo("VAR001-1.01");
        assertThat(response.latestFormula().createdDate()).isEqualTo(dated);
    }

    @Test
    @DisplayName("search resolves each variant's own latest formula and issues a constant number of queries "
            + "regardless of page size")
    void search_issuesConstantQueryCount_when_pageHasSeveralVariants() {
        UUID secondId = UUID.randomUUID();
        UUID thirdId = UUID.randomUUID();
        Variant first = Variant.builder().id(variantId).project(project).name("Rose").code("VAR001").build();
        Variant second = Variant.builder().id(secondId).project(project).name("Coral").code("VAR002").build();
        Variant third = Variant.builder().id(thirdId).project(project).name("Plum").code("VAR003").build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<Variant> page = new PageImpl<>(List.of(first, second, third), pageable, 3);
        ZonedDateTime when = ZonedDateTime.parse("2026-03-22T09:00:00Z");

        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(formulaRepository.countByVariantIdIn(anyCollection()))
                .thenReturn(List.of(new VariantFormulaCount(variantId, 2L), new VariantFormulaCount(secondId, 5L)));
        when(formulaRepository.findLatestByVariantIdIn(anyCollection()))
                .thenReturn(List.of(formulaRow(variantId, "VAR001-1.02", "DEVELOPMENT", when),
                        formulaRow(secondId, "VAR002-1.05", "VALIDATED_ACTIVE", when)));

        VariantSearchCriteria criteria = new VariantSearchCriteria(Optional.of(projectId), Optional.empty());
        List<VariantResponse> result = service.search(criteria, pageable).getContent();

        assertThat(result.get(0).totalFormulas()).isEqualTo(2);
        assertThat(result.get(0).latestFormula().code()).isEqualTo("VAR001-1.02");
        assertThat(result.get(1).totalFormulas()).isEqualTo(5);
        assertThat(result.get(1).latestFormula().code()).isEqualTo("VAR002-1.05");
        // The third variant produced no aggregate row at all: absent from the map means zero, not missing data.
        assertThat(result.get(2).totalFormulas()).isZero();
        assertThat(result.get(2).latestFormula()).isNull();

        // Three variants on the page, still exactly one query each - no N+1.
        verify(formulaRepository, times(1)).countByVariantIdIn(anyCollection());
        verify(formulaRepository, times(1)).findLatestByVariantIdIn(anyCollection());
    }

    @Test
    @DisplayName("search issues no formula query at all when the page is empty")
    void search_issuesNoFormulaQuery_when_pageIsEmpty() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        VariantSearchCriteria criteria = new VariantSearchCriteria(Optional.of(projectId), Optional.empty());

        assertThat(service.search(criteria, pageable).getContent()).isEmpty();
        verify(formulaRepository, never()).countByVariantIdIn(anyCollection());
        verify(formulaRepository, never()).findLatestByVariantIdIn(anyCollection());
    }

    @Test
    @DisplayName("update returns the real formula pair, not a defaulted empty one")
    void update_returnsRealFormulaPair_when_variantHasFormulas() {
        Variant entity = Variant.builder().id(variantId).project(project).name("Rose Shade").code("VAR001").build();
        ZonedDateTime when = ZonedDateTime.parse("2026-03-22T09:00:00Z");
        when(repository.findById(variantId)).thenReturn(Optional.of(entity));
        when(repository.save(any(Variant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(formulaRepository.countByVariantIdIn(anyCollection()))
                .thenReturn(List.of(new VariantFormulaCount(variantId, 4L)));
        when(formulaRepository.findLatestByVariantIdIn(anyCollection()))
                .thenReturn(List.of(formulaRow(variantId, "VAR001-1.04", "IN_SUBMISSION", when)));

        UpdateVariantRequest request = new UpdateVariantRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of("Matte"), Optional.empty(), Optional.empty());

        VariantResponse response = service.update(variantId, request);

        assertThat(response.totalFormulas()).isEqualTo(4);
        assertThat(response.latestFormula().code()).isEqualTo("VAR001-1.04");
    }

    @Test
    @DisplayName("create reports zero formulas without querying, since a new variant provably has none")
    void create_reportsNoFormulasWithoutQuerying_when_variantIsNew() {
        CreateVariantRequest request = new CreateVariantRequest(projectId, "Rose Shade", "VAR001", null, null);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(repository.existsByCodeIgnoreCase("VAR001")).thenReturn(false);
        when(repository.existsByProject_IdAndNameIgnoreCase(projectId, "Rose Shade")).thenReturn(false);
        when(repository.save(any(Variant.class))).thenAnswer(invocation -> {
            Variant saved = invocation.getArgument(0);
            saved.setId(variantId);
            return saved;
        });

        VariantResponse response = service.create(request);

        assertThat(response.totalFormulas()).isZero();
        assertThat(response.latestFormula()).isNull();
        verify(formulaRepository, never()).countByVariantIdIn(anyCollection());
        verify(formulaRepository, never()).findLatestByVariantIdIn(anyCollection());
    }
}
