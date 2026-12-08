package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplateStep;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.dto.project.ProjectApplicationUseResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectTargetMarketResponse;
import com.genericsoftware.regplatform.core.dto.project.ChangeProjectStatusRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectRequest;
import com.genericsoftware.regplatform.core.dto.project.ProjectResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchCriteria;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSummaryResponse;
import com.genericsoftware.regplatform.core.dto.project.UpdateProjectRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulationProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.LabRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.MilestoneStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.variant.ProjectVariantCount;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.service.teammember.TeamMemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectService Unit Tests")
class ProjectServiceTest {

    @Mock
    private ProjectRepository repository;

    @Mock
    private ProjectStatusRepository projectStatusRepository;

    @Mock
    private RinseStatusRepository rinseStatusRepository;

    @Mock
    private MilestoneStatusRepository milestoneStatusRepository;

    @Mock
    private BrandRepository brandRepository;

    @Mock
    private FormulationProductTypeRepository formulationProductTypeRepository;

    @Mock
    private LabRepository labRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private MilestoneTemplateRepository milestoneTemplateRepository;

    @Mock
    private TeamMemberService teamMemberService;

    @Mock
    private VariantRepository variantRepository;

    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private SubstanceApplicationAndUseRepository applicationUseRepository;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private FormulaRepository formulaRepository;

    @Mock
    private ProjectDocumentService projectDocumentService;

    @InjectMocks
    private ProjectService service;

    private UUID id;
    private ProjectStatus inProgressStatus;
    private RinseStatus leaveOnStatus;
    private MilestoneStatus pendingStatus;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        inProgressStatus = ProjectStatus.builder().id(UUID.randomUUID()).name("In Progress").active(true).build();
        leaveOnStatus = RinseStatus.builder().id(UUID.randomUUID()).name("Leave-on").active(true).build();
        pendingStatus = MilestoneStatus.builder().id(UUID.randomUUID()).name("Pending").active(true).build();
        lenient().when(rinseStatusRepository.findById(leaveOnStatus.getId())).thenReturn(Optional.of(leaveOnStatus));
        lenient().when(milestoneStatusRepository.findByNameIgnoreCase("Pending"))
                .thenReturn(Optional.of(pendingStatus));
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicateName() {
        CreateProjectRequest request = new CreateProjectRequest("Acme Mascara", "PRJ5235MA", leaveOnStatus.getId(),
                null, null, null, null, null, null, null);
        when(repository.existsByNameIgnoreCase("Acme Mascara")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create rejects duplicate code")
    void create_duplicateCode() {
        CreateProjectRequest request = new CreateProjectRequest("Acme Mascara", "PRJ5235MA", leaveOnStatus.getId(),
                null, null, null, null, null, null, null);
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(repository.existsByCodeIgnoreCase("PRJ5235MA")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create defaults to the seeded In Progress status and records initial status history")
    void create_defaultsToInProgressStatus() {
        CreateProjectRequest request = new CreateProjectRequest("Acme Mascara", "PRJ5235MA", leaveOnStatus.getId(),
                null, null, null, null, null, null, null);
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(repository.existsByCodeIgnoreCase(anyString())).thenReturn(false);
        when(projectStatusRepository.findAllByActiveTrue()).thenReturn(List.of(inProgressStatus));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse result = service.create(request);

        assertThat(result.projectStatusName()).isEqualTo("In Progress");
        assertThat(result.statusHistory()).hasSize(1);
        assertThat(result.statusHistory().get(0).fromStatusId()).isNull();
        assertThat(result.statusHistory().get(0).toStatusName()).isEqualTo("In Progress");
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when templateId does not exist")
    void create_throwsNotFound_when_templateMissing() {
        UUID templateId = UUID.randomUUID();
        CreateProjectRequest request = new CreateProjectRequest("Acme Mascara", "PRJ5235MA", leaveOnStatus.getId(),
                null, null, null, null, null, null, templateId);
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(repository.existsByCodeIgnoreCase(anyString())).thenReturn(false);
        when(projectStatusRepository.findAllByActiveTrue()).thenReturn(List.of(inProgressStatus));
        when(milestoneTemplateRepository.findById(templateId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create seeds milestones from the template's ordered steps when templateId is provided")
    void create_seedsMilestonesFromTemplate() {
        UUID templateId = UUID.randomUUID();
        MilestoneTemplate template = MilestoneTemplate.builder().id(templateId).name("Standard").active(true).build();
        template.replaceSteps(List.of(MilestoneTemplateStep.builder().labelName("Brief received").sortOrder(0).build(),
                MilestoneTemplateStep.builder().labelName("Formula approved").sortOrder(1).build()));

        CreateProjectRequest request = new CreateProjectRequest("Acme Mascara", "PRJ5235MA", leaveOnStatus.getId(),
                null, null, null, null, null, null, templateId);
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(repository.existsByCodeIgnoreCase(anyString())).thenReturn(false);
        when(projectStatusRepository.findAllByActiveTrue()).thenReturn(List.of(inProgressStatus));
        when(milestoneTemplateRepository.findById(templateId)).thenReturn(Optional.of(template));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse result = service.create(request);

        assertThat(result.milestones()).hasSize(2);
        assertThat(result.milestones().get(0).label()).isEqualTo("Brief received");
        assertThat(result.milestones().get(1).label()).isEqualTo("Formula approved");
        assertThat(result.sourceTemplateId()).isEqualTo(templateId);
    }

    @Test
    @DisplayName("create resolves team member usernames via TeamMemberService")
    void create_resolvesTeamMembers() {
        TeamMember teamMember = TeamMember.builder().id(UUID.randomUUID()).username("jane.doe").displayName("Jane Doe")
                .initials("JD").build();
        CreateProjectRequest request = new CreateProjectRequest("Acme Mascara", "PRJ5235MA", leaveOnStatus.getId(),
                null, null, null, null, List.of("jane.doe"), null, null);
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(repository.existsByCodeIgnoreCase(anyString())).thenReturn(false);
        when(projectStatusRepository.findAllByActiveTrue()).thenReturn(List.of(inProgressStatus));
        when(teamMemberService.findOrCreateByUsername("jane.doe")).thenReturn(teamMember);
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse result = service.create(request);

        assertThat(result.team()).hasSize(1);
        assertThat(result.team().get(0).username()).isEqualTo("jane.doe");
    }

    @Test
    @DisplayName("update rejects duplicate name")
    void update_duplicateName() {
        Project entity = Project.builder().id(id).name("Old Name").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("New Name", id)).thenReturn(true);

        UpdateProjectRequest request = new UpdateProjectRequest(Optional.of("New Name"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> service.update(id, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update allows changing the code even when the project already has children (no cascade)")
    void update_allowsCodeChange() {
        Project entity = Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByCodeIgnoreCaseAndIdNot("PRJ5236MA", id)).thenReturn(false);
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProjectRequest request = new UpdateProjectRequest(Optional.empty(), Optional.of("PRJ5236MA"),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        ProjectResponse result = service.update(id, request);

        assertThat(result.code()).isEqualTo("PRJ5236MA");
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when project not found")
    void delete_notFound() {
        when(repository.existsById(id)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("changeStatus appends a status history entry and updates the current status and reason")
    void changeStatus_appendsHistoryAndUpdatesStatus() {
        Project entity = Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        ProjectStatus completedStatus =
                ProjectStatus.builder().id(UUID.randomUUID()).name("Completed").active(true).build();
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(projectStatusRepository.findById(completedStatus.getId())).thenReturn(Optional.of(completedStatus));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse result =
                service.changeStatus(id, new ChangeProjectStatusRequest(completedStatus.getId(), null));

        assertThat(result.projectStatusName()).isEqualTo("Completed");
        assertThat(result.statusHistory()).hasSize(1);
        assertThat(result.statusHistory().get(0).fromStatusName()).isEqualTo("In Progress");
        assertThat(result.statusHistory().get(0).toStatusName()).isEqualTo("Completed");
    }

    @Test
    @DisplayName("changeStatus rejects a transition to On Hold without a reason")
    void changeStatus_rejectsOnHoldWithoutReason() {
        Project entity = Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        ProjectStatus onHoldStatus = ProjectStatus.builder().id(UUID.randomUUID()).name("On Hold").active(true).build();
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(projectStatusRepository.findById(onHoldStatus.getId())).thenReturn(Optional.of(onHoldStatus));

        assertThatThrownBy(() -> service.changeStatus(id, new ChangeProjectStatusRequest(onHoldStatus.getId(), null)))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("changeStatus allows a transition to On Hold when a reason is provided")
    void changeStatus_allowsOnHoldWithReason() {
        Project entity = Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        ProjectStatus onHoldStatus = ProjectStatus.builder().id(UUID.randomUUID()).name("On Hold").active(true).build();
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(projectStatusRepository.findById(onHoldStatus.getId())).thenReturn(Optional.of(onHoldStatus));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse result = service.changeStatus(id,
                new ChangeProjectStatusRequest(onHoldStatus.getId(), "Waiting on client approval"));

        assertThat(result.statusReason()).isEqualTo("Waiting on client approval");
    }

    @Test
    @DisplayName("changeStatus throws ResourceNotFoundException when the target status does not exist")
    void changeStatus_throwsNotFound_when_statusMissing() {
        Project entity = Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        UUID missingStatusId = UUID.randomUUID();
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(projectStatusRepository.findById(missingStatusId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeStatus(id, new ChangeProjectStatusRequest(missingStatusId, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("search returns paged summaries with an active count computed from the same criteria")
    void search_returnsPagedSummariesWithActiveCount() {
        Project entity = Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<Project> page = new PageImpl<>(List.of(entity), pageable, 1);

        ProjectSearchCriteria criteria =
                new ProjectSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(repository.count(any(Specification.class))).thenReturn(7L);
        when(variantRepository.countByProjectIdIn(anyCollection())).thenReturn(List.of());

        ProjectSearchResponse result = service.search(criteria, pageable);

        assertThat(result.page().getTotalElements()).isEqualTo(1);
        assertThat(result.activeCount()).isEqualTo(7L);
    }

    @Test
    @DisplayName("search reports each project's real variant count and issues one grouped variant query regardless "
            + "of page size")
    void search_issuesOneGroupedVariantQuery_when_pageHasSeveralProjects() {
        UUID secondId = UUID.randomUUID();
        UUID thirdId = UUID.randomUUID();
        Project first = Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        Project second = Project.builder().id(secondId).name("Acme Lipstick").code("PRJ5236MA")
                .rinseStatus(leaveOnStatus).projectStatus(inProgressStatus).build();
        Project third = Project.builder().id(thirdId).name("Acme Serum").code("PRJ5237MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<Project> page = new PageImpl<>(List.of(first, second, third), pageable, 3);

        ProjectSearchCriteria criteria =
                new ProjectSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(repository.count(any(Specification.class))).thenReturn(3L);
        when(variantRepository.countByProjectIdIn(anyCollection()))
                .thenReturn(List.of(new ProjectVariantCount(id, 4L), new ProjectVariantCount(secondId, 1L)));

        List<ProjectSummaryResponse> summaries = service.search(criteria, pageable).page().getContent();

        assertThat(summaries.get(0).variantsCount()).isEqualTo(4);
        assertThat(summaries.get(1).variantsCount()).isEqualTo(1);
        // The third project produced no aggregate row: absent from the map means zero variants, not missing data.
        assertThat(summaries.get(2).variantsCount()).isZero();

        // Three projects on the page, still exactly one variant query - no N+1.
        verify(variantRepository, times(1)).countByProjectIdIn(anyCollection());
    }

    @Test
    @DisplayName("search issues no variant query at all when the page is empty")
    void search_issuesNoVariantQuery_when_pageIsEmpty() {
        Pageable pageable = PageRequest.of(0, 20);
        ProjectSearchCriteria criteria =
                new ProjectSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));
        when(repository.count(any(Specification.class))).thenReturn(0L);

        assertThat(service.search(criteria, pageable).page().getContent()).isEmpty();
        verify(variantRepository, never()).countByProjectIdIn(anyCollection());
    }

    @Test
    @DisplayName("isLate is true for a past launch date on a non-terminal status")
    void isLate_trueForPastDateNonTerminalStatus() {
        Project entity = Project.builder().id(id).name("Late Project").code("PRJ5237MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).targetLaunchDate(LocalDate.of(2020, 1, 1)).build();

        assertThat(entity.isLate(LocalDate.of(2026, 1, 1))).isTrue();
    }

    @Test
    @DisplayName("isLate is false when the status is terminal, even with a past launch date")
    void isLate_falseForTerminalStatus() {
        ProjectStatus completed = ProjectStatus.builder().id(UUID.randomUUID()).name("Completed").active(true).build();
        Project entity = Project.builder().id(id).name("Done Project").code("PRJ5238MA").rinseStatus(leaveOnStatus)
                .projectStatus(completed).targetLaunchDate(LocalDate.of(2020, 1, 1)).build();

        assertThat(entity.isLate(LocalDate.of(2026, 1, 1))).isFalse();
    }

    @Test
    @DisplayName("isLate is false when there is no target launch date")
    void isLate_falseWhenNoDate() {
        Project entity = Project.builder().id(id).name("No Date Project").code("PRJ5239MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();

        assertThat(entity.isLate(LocalDate.of(2026, 1, 1))).isFalse();
    }

    // ── MP-729: brief, pricing, samples, regulatory, attachments ───────────────────────────────────────────────────

    private static final BigDecimal PRICE = new BigDecimal("12.5000");

    private Project existingProject() {
        return Project.builder().id(id).name("Acme Mascara").code("PRJ5235MA").rinseStatus(leaveOnStatus)
                .projectStatus(inProgressStatus).build();
    }

    private void stubLoadAndSave(Project entity) {
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static UpdateProjectRequest groups(Optional<UpdateProjectRequest.BriefFields> brief,
            Optional<UpdateProjectRequest.PricingFields> pricing, Optional<UpdateProjectRequest.SampleFields> samples,
            Optional<List<UUID>> applicationUseIds, Optional<List<String>> targetMarketCodes) {
        return new UpdateProjectRequest(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), brief, pricing, samples, applicationUseIds, targetMarketCodes);
    }

    private static UpdateProjectRequest pricing(String currencyCode, BigDecimal cost, BigDecimal distributor,
            BigDecimal retail) {
        return groups(Optional.empty(),
                Optional.of(new UpdateProjectRequest.PricingFields(currencyCode, cost, distributor, retail)),
                Optional.empty(), Optional.empty(), Optional.empty());
    }

    private static UpdateProjectRequest samples(BigDecimal quantity, UUID quantityUnitId, BigDecimal bulk,
            UUID bulkUnitId) {
        return groups(Optional.empty(), Optional.empty(),
                Optional.of(new UpdateProjectRequest.SampleFields(quantity, quantityUnitId, bulk, bulkUnitId)),
                Optional.empty(), Optional.empty());
    }

    private static UpdateProjectRequest applicationUses(List<UUID> ids) {
        return groups(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(ids), Optional.empty());
    }

    private static UpdateProjectRequest targetMarkets(List<String> codes) {
        return groups(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(codes));
    }

    private static Currency currency(String code, boolean active) {
        return Currency.builder().code(code).name(code + " name").active(active).build();
    }

    private static Unit unit(String code, String unitTypeCode, boolean active) {
        UnitType type = UnitType.builder().id(UUID.randomUUID()).code(unitTypeCode).name(unitTypeCode).build();
        return Unit.builder().id(UUID.randomUUID()).code(code).name(code + " name").unitType(type).active(active)
                .build();
    }

    private static SubstanceApplicationAndUse applicationUse(String name, boolean active) {
        return SubstanceApplicationAndUse.builder().id(UUID.randomUUID()).name(name)
                .category(SubstanceApplicationAndUseCategory.PRODUCT_FORM).active(active).build();
    }

    private static Country country(String code, String name, boolean active) {
        return Country.builder().code(code).name(name).active(active).build();
    }

    @Test
    @DisplayName("update writes the brief group, stripping text and storing blanks as null")
    void update_setsBriefFields_when_briefGroupPresent() {
        Project entity = existingProject();
        entity.setClaims("old claims");
        stubLoadAndSave(entity);

        ProjectResponse result = service.update(id,
                groups(Optional.of(new UpdateProjectRequest.BriefFields("  Women 25-40  ", "   ", null, "Airless")),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));

        assertThat(result.targetConsumer()).isEqualTo("Women 25-40");
        assertThat(result.claims()).isNull();
        assertThat(result.formulationConstraints()).isNull();
        assertThat(result.packagingConstraints()).isEqualTo("Airless");
    }

    @Test
    @DisplayName("update leaves every brief, pricing and sample column untouched when the groups are absent")
    void update_leavesGroupsUntouched_when_groupsAbsent() {
        Project entity = existingProject();
        entity.setTargetConsumer("Women 25-40");
        entity.setCurrency(currency("EUR", true));
        entity.setCostPriceTarget(PRICE);
        entity.setBulkWeight(BigDecimal.TEN);
        stubLoadAndSave(entity);

        ProjectResponse result = service.update(id,
                groups(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));

        assertThat(result.targetConsumer()).isEqualTo("Women 25-40");
        assertThat(result.currencyCode()).isEqualTo("EUR");
        assertThat(result.costPriceTarget()).isEqualByComparingTo(PRICE);
        assertThat(result.bulkWeight()).isEqualByComparingTo(BigDecimal.TEN);
    }

    @Test
    @DisplayName("update sets the currency and the three price targets when the currency is active")
    void update_setsPricing_when_currencyActive() {
        stubLoadAndSave(existingProject());
        when(currencyRepository.findById("USD")).thenReturn(Optional.of(currency("USD", true)));

        ProjectResponse result = service.update(id, pricing("USD", PRICE, BigDecimal.ONE, BigDecimal.TEN));

        assertThat(result.currencyCode()).isEqualTo("USD");
        assertThat(result.currencyName()).isEqualTo("USD name");
        assertThat(result.costPriceTarget()).isEqualByComparingTo(PRICE);
        assertThat(result.distributorPriceTarget()).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(result.retailPriceTarget()).isEqualByComparingTo(BigDecimal.TEN);
    }

    @Test
    @DisplayName("update clears the currency and every target when the pricing group is all null")
    void update_clearsPricing_when_pricingGroupAllNull() {
        Project entity = existingProject();
        entity.setCurrency(currency("EUR", true));
        entity.setCostPriceTarget(PRICE);
        entity.setRetailPriceTarget(PRICE);
        stubLoadAndSave(entity);

        ProjectResponse result = service.update(id, pricing(null, null, null, null));

        assertThat(result.currencyCode()).isNull();
        assertThat(result.currencyName()).isNull();
        assertThat(result.costPriceTarget()).isNull();
        assertThat(result.retailPriceTarget()).isNull();
        verify(currencyRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("update accepts a currency with no price target")
    void update_setsCurrencyAlone_when_noTarget() {
        stubLoadAndSave(existingProject());
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));

        ProjectResponse result = service.update(id, pricing("EUR", null, null, null));

        assertThat(result.currencyCode()).isEqualTo("EUR");
        assertThat(result.costPriceTarget()).isNull();
    }

    @Test
    @DisplayName("update rejects a price target without a currency, before any lookup")
    void update_throwsBusinessRule_when_priceTargetWithoutCurrency() {
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));

        assertThatThrownBy(() -> service.update(id, pricing("  ", null, PRICE, null)))
                .isInstanceOf(BusinessRuleException.class).extracting("messageKey")
                .isEqualTo("exception.project.price.target.currency.required");
        verify(currencyRepository, never()).findById(anyString());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when the new currency does not exist")
    void update_throwsNotFound_when_currencyMissing() {
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(currencyRepository.findById("XXX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, pricing("XXX", PRICE, null, null)))
                .isInstanceOf(ResourceNotFoundException.class).extracting("messageKey")
                .isEqualTo("exception.currency.not.found.by.code");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects a newly chosen currency that is inactive, naming it")
    void update_throwsInactive_when_newCurrencyInactive() {
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(currencyRepository.findById("GBP")).thenReturn(Optional.of(currency("GBP", false)));

        assertThatThrownBy(() -> service.update(id, pricing("GBP", PRICE, null, null)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.reference.data.inactive");
                    assertThat(ex.getParameters()).containsExactly("GBP name");
                });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update keeps an already-saved currency that has since been deactivated, without re-checking it")
    void update_keepsInactiveCurrency_when_currencyUnchanged() {
        Project entity = existingProject();
        entity.setCurrency(currency("EUR", false));
        stubLoadAndSave(entity);

        ProjectResponse result = service.update(id, pricing("EUR", PRICE, null, null));

        assertThat(result.currencyCode()).isEqualTo("EUR");
        assertThat(result.costPriceTarget()).isEqualByComparingTo(PRICE);
        verify(currencyRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("update sets both sample amounts with a COUNT unit and a WEIGHT unit")
    void update_setsSamples_when_unitsHaveRightTypes() {
        Unit pieces = unit("pcs", "COUNT", true);
        Unit grams = unit("g", "WEIGHT", true);
        stubLoadAndSave(existingProject());
        when(unitRepository.findById(pieces.getId())).thenReturn(Optional.of(pieces));
        when(unitRepository.findById(grams.getId())).thenReturn(Optional.of(grams));

        ProjectResponse result =
                service.update(id, samples(BigDecimal.TEN, pieces.getId(), new BigDecimal("500"), grams.getId()));

        assertThat(result.sampleQuantity()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(result.sampleQuantityUnitId()).isEqualTo(pieces.getId());
        assertThat(result.sampleQuantityUnitCode()).isEqualTo("pcs");
        assertThat(result.sampleQuantityUnitName()).isEqualTo("pcs name");
        assertThat(result.bulkWeight()).isEqualByComparingTo("500");
        assertThat(result.bulkWeightUnitId()).isEqualTo(grams.getId());
        assertThat(result.bulkWeightUnitCode()).isEqualTo("g");
    }

    @Test
    @DisplayName("update clears both sample amounts and units when the samples group is all null")
    void update_clearsSamples_when_samplesGroupAllNull() {
        Project entity = existingProject();
        entity.setSampleQuantity(BigDecimal.TEN);
        entity.setSampleQuantityUnit(unit("pcs", "COUNT", true));
        entity.setBulkWeight(BigDecimal.ONE);
        entity.setBulkWeightUnit(unit("kg", "WEIGHT", true));
        stubLoadAndSave(entity);

        ProjectResponse result = service.update(id, samples(null, null, null, null));

        assertThat(result.sampleQuantity()).isNull();
        assertThat(result.sampleQuantityUnitId()).isNull();
        assertThat(result.bulkWeight()).isNull();
        assertThat(result.bulkWeightUnitId()).isNull();
        verify(unitRepository, never()).findById(any(UUID.class));
    }

    @Test
    @DisplayName("update rejects a sample quantity whose unit is not a COUNT unit")
    void update_throwsBusinessRule_when_sampleUnitNotCount() {
        Unit grams = unit("g", "WEIGHT", true);
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(unitRepository.findById(grams.getId())).thenReturn(Optional.of(grams));

        assertThatThrownBy(() -> service.update(id, samples(BigDecimal.TEN, grams.getId(), null, null)))
                .isInstanceOf(BusinessRuleException.class).extracting("messageKey")
                .isEqualTo("exception.project.sample.quantity.unit.type");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects a bulk weight whose unit is not a WEIGHT unit")
    void update_throwsBusinessRule_when_bulkUnitNotWeight() {
        Unit litres = unit("L", "VOLUME", true);
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(unitRepository.findById(litres.getId())).thenReturn(Optional.of(litres));

        assertThatThrownBy(() -> service.update(id, samples(null, null, BigDecimal.ONE, litres.getId())))
                .isInstanceOf(BusinessRuleException.class).extracting("messageKey")
                .isEqualTo("exception.project.bulk.weight.unit.type");
    }

    @Test
    @DisplayName("update rejects a sample quantity sent without its unit, before any lookup")
    void update_throwsBusinessRule_when_sampleQuantityWithoutUnit() {
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));

        assertThatThrownBy(() -> service.update(id, samples(BigDecimal.TEN, null, null, null)))
                .isInstanceOf(BusinessRuleException.class).extracting("messageKey")
                .isEqualTo("exception.project.sample.quantity.unit.pair");
        verify(unitRepository, never()).findById(any(UUID.class));
    }

    @Test
    @DisplayName("update rejects a bulk weight unit sent without a bulk weight")
    void update_throwsBusinessRule_when_bulkUnitWithoutWeight() {
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));

        assertThatThrownBy(() -> service.update(id, samples(null, null, null, UUID.randomUUID())))
                .isInstanceOf(BusinessRuleException.class).extracting("messageKey")
                .isEqualTo("exception.project.bulk.weight.unit.pair");
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when a new sample unit does not exist")
    void update_throwsNotFound_when_unitMissing() {
        UUID missing = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(unitRepository.findById(missing)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, samples(BigDecimal.TEN, missing, null, null)))
                .isInstanceOf(ResourceNotFoundException.class).extracting("messageKey")
                .isEqualTo("exception.unit.not.found.by.id");
    }

    @Test
    @DisplayName("update rejects a newly chosen sample unit that is inactive")
    void update_throwsInactive_when_newUnitInactive() {
        Unit pieces = unit("pcs", "COUNT", false);
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(unitRepository.findById(pieces.getId())).thenReturn(Optional.of(pieces));

        assertThatThrownBy(() -> service.update(id, samples(BigDecimal.TEN, pieces.getId(), null, null)))
                .isInstanceOf(BusinessRuleException.class).extracting("messageKey")
                .isEqualTo("exception.reference.data.inactive");
    }

    @Test
    @DisplayName("update rejects a newly chosen active sample unit whose unit type is inactive, naming the type")
    void update_throwsInactive_when_newUnitTypeInactive() {
        Unit pieces = unit("pcs", "COUNT", true);
        pieces.getUnitType().setActive(false);
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(unitRepository.findById(pieces.getId())).thenReturn(Optional.of(pieces));

        assertThatThrownBy(() -> service.update(id, samples(BigDecimal.TEN, pieces.getId(), null, null)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.reference.data.inactive");
                    assertThat(ex.getParameters()).containsExactly("COUNT");
                });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update keeps an already-saved unit that is now inactive and of another type, without re-checking it")
    void update_keepsSavedUnit_when_unitUnchanged() {
        Unit retyped = unit("pcs", "WEIGHT", false);
        Project entity = existingProject();
        entity.setSampleQuantity(BigDecimal.ONE);
        entity.setSampleQuantityUnit(retyped);
        stubLoadAndSave(entity);

        ProjectResponse result = service.update(id, samples(BigDecimal.TEN, retyped.getId(), null, null));

        assertThat(result.sampleQuantity()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(result.sampleQuantityUnitId()).isEqualTo(retyped.getId());
        verify(unitRepository, never()).findById(any(UUID.class));
    }

    @Test
    @DisplayName("update replaces the application/use set, collapsing duplicates and looking up only new entries")
    void update_replacesApplicationUses_when_idsPresent() {
        SubstanceApplicationAndUse lip = applicationUse("Lip", true);
        SubstanceApplicationAndUse eye = applicationUse("Eye area", false);
        SubstanceApplicationAndUse body = applicationUse("body", true);
        Project entity = existingProject();
        entity.getApplicationUses().addAll(List.of(lip, eye));
        stubLoadAndSave(entity);
        when(applicationUseRepository.findAllById(List.of(body.getId()))).thenReturn(List.of(body));

        ProjectResponse result =
                service.update(id, applicationUses(List.of(eye.getId(), body.getId(), body.getId(), eye.getId())));

        // eye is inactive but already linked, so it is kept unchecked; lip is dropped; body is added once.
        assertThat(entity.getApplicationUses()).containsExactlyInAnyOrder(eye, body);
        assertThat(result.applicationUses()).extracting(ProjectApplicationUseResponse::name).containsExactly("body",
                "Eye area");
    }

    @Test
    @DisplayName("update clears the application/use set when an empty list is sent")
    void update_clearsApplicationUses_when_emptyList() {
        Project entity = existingProject();
        entity.getApplicationUses().add(applicationUse("Lip", true));
        stubLoadAndSave(entity);

        ProjectResponse result = service.update(id, applicationUses(List.of()));

        assertThat(result.applicationUses()).isEmpty();
        verify(applicationUseRepository, never()).findAllById(anyCollection());
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException naming the application/use ids that do not exist")
    void update_throwsNotFound_when_applicationUseMissing() {
        UUID missing = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(applicationUseRepository.findAllById(List.of(missing))).thenReturn(List.of());

        assertThatThrownBy(() -> service.update(id, applicationUses(List.of(missing))))
                .isInstanceOfSatisfying(ResourceNotFoundException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.applications.not.found.by.ids");
                    assertThat(ex.getParameters()).containsExactly(missing.toString());
                });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects a newly linked application/use that is inactive")
    void update_throwsInactive_when_newApplicationUseInactive() {
        SubstanceApplicationAndUse inactive = applicationUse("Baby", false);
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(applicationUseRepository.findAllById(List.of(inactive.getId()))).thenReturn(List.of(inactive));

        assertThatThrownBy(() -> service.update(id, applicationUses(List.of(inactive.getId()))))
                .isInstanceOf(BusinessRuleException.class).extracting("messageKey")
                .isEqualTo("exception.reference.data.inactive");
    }

    @Test
    @DisplayName("update replaces the target markets: codes stripped, blanks dropped, duplicates collapsed, sorted")
    void update_replacesTargetMarkets_when_codesPresent() {
        Country france = country("FR", "France", true);
        Country eu = country("EU", "European Union", true);
        Project entity = existingProject();
        entity.getTargetMarkets().add(country("US", "United States", true));
        stubLoadAndSave(entity);
        when(countryRepository.findAllById(List.of("FR", "EU"))).thenReturn(List.of(france, eu));

        ProjectResponse result = service.update(id, targetMarkets(List.of(" FR ", "EU", "", "FR")));

        assertThat(result.targetMarkets()).extracting(ProjectTargetMarketResponse::code).containsExactly("EU", "FR");
        assertThat(entity.getTargetMarkets()).containsExactlyInAnyOrder(france, eu);
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException naming the country codes that do not exist")
    void update_throwsNotFound_when_countryMissing() {
        when(repository.findDetailById(id)).thenReturn(Optional.of(existingProject()));
        when(countryRepository.findAllById(List.of("ZZ"))).thenReturn(List.of());

        assertThatThrownBy(() -> service.update(id, targetMarkets(List.of("ZZ"))))
                .isInstanceOf(ResourceNotFoundException.class).extracting("messageKey")
                .isEqualTo("exception.countries.not.found.by.codes");
    }

    @Test
    @DisplayName("update rejects a newly linked inactive country, and does not look up an inactive one already linked")
    void update_throwsInactive_when_newCountryInactive() {
        Country oldInactive = country("CA", "Canada", false);
        Country newInactive = country("MX", "Mexico", false);
        Project entity = existingProject();
        entity.getTargetMarkets().add(oldInactive);
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));
        when(countryRepository.findAllById(List.of("MX"))).thenReturn(List.of(newInactive));

        assertThatThrownBy(() -> service.update(id, targetMarkets(List.of("CA", "MX")))).isInstanceOfSatisfying(
                BusinessRuleException.class, ex -> assertThat(ex.getParameters()).containsExactly("Mexico"));
    }

    @Test
    @DisplayName("findById reads through the detail query and maps the MP-729 fields, markets sorted by name")
    void findById_mapsDetailFields_when_projectExists() {
        Project entity = existingProject();
        entity.setCurrency(currency("EUR", true));
        entity.getTargetMarkets().addAll(List.of(country("US", "United States", true), country("EU", "Europe", true)));
        when(repository.findDetailById(id)).thenReturn(Optional.of(entity));

        ProjectResponse result = service.findById(id);

        assertThat(result.currencyCode()).isEqualTo("EUR");
        assertThat(result.targetMarkets()).extracting(ProjectTargetMarketResponse::name).containsExactly("Europe",
                "United States");
        verify(repository, never()).findById(any(UUID.class));
    }

    @Test
    @DisplayName("delete detaches the attachments, deletes and flushes the project, then deletes the files - in that order")
    void delete_deletesFilesAfterProjectDeleteFlushed_when_noFormula() throws IOException {
        List<UUID> fileIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        when(repository.existsById(id)).thenReturn(true);
        when(formulaRepository.countByVariant_Project_Id(id)).thenReturn(0L);
        when(projectDocumentService.detachAll(id)).thenReturn(fileIds);

        service.delete(id);

        InOrder inOrder = inOrder(projectDocumentService, repository);
        inOrder.verify(projectDocumentService).detachAll(id);
        inOrder.verify(repository).deleteById(id);
        inOrder.verify(repository).flush();
        inOrder.verify(projectDocumentService).deleteFiles(fileIds);
    }

    @Test
    @DisplayName("delete refuses with ResourceInUseException, touching nothing, when a variant still has formulas")
    void delete_throwsResourceInUse_when_variantsStillHaveFormulas() throws IOException {
        when(repository.existsById(id)).thenReturn(true);
        when(formulaRepository.countByVariant_Project_Id(id)).thenReturn(3L);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOfSatisfying(ResourceInUseException.class, ex -> {
            assertThat(ex.getMessageKey()).isEqualTo("exception.project.in.use");
            assertThat(ex.getParameters()).containsExactly(3L);
        });
        verify(projectDocumentService, never()).detachAll(any(UUID.class));
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("delete translates a database refusal at flush into ResourceInUseException and deletes no file")
    void delete_throwsResourceInUseAndKeepsFiles_when_databaseRefusesTheFlush() throws IOException {
        when(repository.existsById(id)).thenReturn(true);
        when(formulaRepository.countByVariant_Project_Id(id)).thenReturn(0L);
        when(projectDocumentService.detachAll(id)).thenReturn(List.of(UUID.randomUUID()));
        doThrow(new DataIntegrityViolationException("fk_formula_variant")).when(repository).flush();

        assertThatThrownBy(() -> service.delete(id)).isInstanceOfSatisfying(ResourceInUseException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.project.in.use.unknown.count"));
        verify(projectDocumentService, never()).deleteFiles(anyList());
    }
}
