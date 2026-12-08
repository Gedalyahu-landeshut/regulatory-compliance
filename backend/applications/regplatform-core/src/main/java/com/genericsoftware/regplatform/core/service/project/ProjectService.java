package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.brand.Brand;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.project.ProjectMilestone;
import com.genericsoftware.regplatform.core.domain.project.ProjectStatusHistory;
import com.genericsoftware.regplatform.core.domain.project.ProjectTeamMember;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Lab;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.dto.project.ChangeProjectStatusRequest;
import com.genericsoftware.regplatform.core.dto.project.CreateProjectRequest;
import com.genericsoftware.regplatform.core.dto.project.ProjectResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchCriteria;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchResponse;
import com.genericsoftware.regplatform.core.dto.project.UpdateProjectRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.project.ProjectMapper;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulationProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.LabRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.MilestoneStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.repository.specification.ProjectSpecification;
import com.genericsoftware.regplatform.core.repository.variant.ProjectVariantCount;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.service.teammember.TeamMemberService;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service for managing Project entities - the top-level entity in the Formulation hierarchy.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProjectService {

    private static final String DEFAULT_PROJECT_STATUS_NAME = "In Progress";
    private static final String DEFAULT_MILESTONE_STATUS_NAME = "Pending";

    /** {@code unit_type.code} a sample quantity's unit must carry (MP-729, seeded by the MP-729 migration). */
    static final String SAMPLE_QUANTITY_UNIT_TYPE_CODE = "COUNT";

    /** {@code unit_type.code} a bulk weight's unit must carry (MP-729). */
    static final String BULK_WEIGHT_UNIT_TYPE_CODE = "WEIGHT";

    /** Separator of the ids/codes named in a "not found" message. */
    private static final String ID_LIST_SEPARATOR = ", ";

    private final ProjectRepository repository;
    private final ProjectStatusRepository projectStatusRepository;
    private final RinseStatusRepository rinseStatusRepository;
    private final MilestoneStatusRepository milestoneStatusRepository;
    private final BrandRepository brandRepository;
    private final FormulationProductTypeRepository formulationProductTypeRepository;
    private final LabRepository labRepository;
    private final CompanyRepository companyRepository;
    private final MilestoneTemplateRepository milestoneTemplateRepository;
    private final TeamMemberService teamMemberService;
    private final VariantRepository variantRepository;
    private final CurrencyRepository currencyRepository;
    private final UnitRepository unitRepository;
    private final SubstanceApplicationAndUseRepository applicationUseRepository;
    private final CountryRepository countryRepository;
    private final FormulaRepository formulaRepository;
    private final ProjectDocumentService projectDocumentService;

    /**
     * Creates a new project.
     *
     * <p>
     * Defaults {@code projectStatus} to the seeded "In Progress" status. If {@code templateId} is provided, the
     * project's milestones are seeded from the template's ordered steps (label text copied, target dates left unset),
     * and {@code sourceTemplate} is recorded.
     *
     * @param request the create request
     * @return the created project response
     * @throws DuplicateResourceException if a project with the same name or code already exists
     * @throws ResourceNotFoundException if any referenced entity (brand, product type, lab, subcontractor, template,
     * team member) does not exist
     */
    public ProjectResponse create(CreateProjectRequest request) {
        log.info("Creating new project with name: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Project with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.duplicate.project.name", request.name());
        }
        if (repository.existsByCodeIgnoreCase(request.code())) {
            log.warn("Project with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.duplicate.project.code", request.code());
        }

        ProjectStatus defaultStatus = projectStatusRepository.findAllByActiveTrue().stream()
                .filter(status -> DEFAULT_PROJECT_STATUS_NAME.equalsIgnoreCase(status.getName())).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("exception.project.status.not.found.by.id",
                        DEFAULT_PROJECT_STATUS_NAME));

        MilestoneTemplate sourceTemplate =
                request.templateId() != null ? resolveMilestoneTemplate(request.templateId()) : null;

        Project entity = Project.builder().name(request.name()).code(request.code())
                .rinseStatus(resolveRinseStatus(request.rinseStatusId())).projectStatus(defaultStatus)
                .brand(resolveBrand(request.brandId()))
                .formulationProductType(resolveFormulationProductType(request.formulationProductTypeId()))
                .lab(resolveLab(request.labId())).subcontractor(resolveSubcontractor(request.subcontractorId()))
                .targetLaunchDate(request.targetLaunchDate()).sourceTemplate(sourceTemplate).build();

        entity.getTeam().addAll(resolveTeamMembers(entity, request.teamMemberUsernames()));

        if (sourceTemplate != null) {
            entity.replaceMilestones(toMilestonesFromTemplate(sourceTemplate));
        }

        entity.getStatusHistory()
                .add(ProjectStatusHistory.builder().project(entity).fromStatus(null).toStatus(defaultStatus)
                        .changedAt(ZonedDateTime.now()).changedBy(SecurityContextHelper.getCurrentUsername()).build());

        Project saved = repository.save(entity);
        log.info("Project created with ID: {}", saved.getId());
        return ProjectMapper.toResponse(saved, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(UUID id) {
        return ProjectMapper.toResponse(getEntityById(id), LocalDate.now());
    }

    /**
     * Searches projects with criteria and pagination, backing the All Projects grid and (via a fixed
     * {@code teamMemberId}) the My Work project list.
     *
     * <p>
     * Each summary carries its read-time {@code variantsCount}, batch-fetched for the whole page in ONE grouped query
     * on top of the page and active-count queries - so this issues a constant number of queries whatever the number of
     * projects on the page, never one per project.
     *
     * @param criteria the search criteria
     * @param pageable the pagination information
     * @return the paged project summaries plus an active-status count for the "N projects &middot; M active" header
     */
    @Transactional(readOnly = true)
    public ProjectSearchResponse search(ProjectSearchCriteria criteria, Pageable pageable) {
        log.debug("Searching projects with criteria: {}, pagination: {}", criteria, pageable);
        Page<Project> page = repository.findAll(ProjectSpecification.bySearchCriteria(criteria), pageable);
        long activeCount = repository.count(ProjectSpecification.activeBySearchCriteria(criteria));
        LocalDate today = LocalDate.now();
        Map<UUID, Integer> variantCounts = variantCountsFor(page);
        return new ProjectSearchResponse(page.map(entity -> ProjectMapper.toSummaryResponse(entity, today,
                variantCounts.getOrDefault(entity.getId(), 0))), activeCount);
    }

    /**
     * Batch-fetches the variant count of every project on the page in one grouped query.
     *
     * <p>
     * Follows the established batch-fetch skeleton: early-return on an empty page, extract the ids, one batch query,
     * group into a map for O(1) lookup - and no query inside the caller's {@code page.map(...)} lambda. Projects with
     * no variants are absent from the map, so the caller defaults a missing key to zero.
     *
     * @param page the page of projects
     * @return variant count by project id, empty when the page is empty
     */
    private Map<UUID, Integer> variantCountsFor(Page<Project> page) {
        if (page.isEmpty()) {
            return Map.of();
        }
        List<UUID> projectIds = page.getContent().stream().map(Project::getId).toList();
        return variantRepository.countByProjectIdIn(projectIds).stream()
                .collect(Collectors.toMap(ProjectVariantCount::projectId, row -> Math.toIntExact(row.variantCount())));
    }

    /**
     * Updates a project.
     *
     * <p>
     * Top-level components follow the partial-update contract (absent leaves the column unchanged). The MP-729 groups -
     * {@code brief}, {@code pricing}, {@code samples} - are replaced whole when present, {@code null}s included, and
     * the two link sets are replaced whole when present (see {@link UpdateProjectRequest}).
     *
     * <p>
     * <b>Only a value that changes is validated</b> (design doc §5, obligation 1). A currency, unit, application/use or
     * country the project already references is kept as it is, even if an admin has since deactivated it, so an
     * unrelated save never fails on it. A newly referenced one must exist and be active, and a newly chosen unit must
     * be of the right type ({@value #SAMPLE_QUANTITY_UNIT_TYPE_CODE} for the sample quantity,
     * {@value #BULK_WEIGHT_UNIT_TYPE_CODE} for the bulk weight, matched on the type's code).
     *
     * @param id the project ID
     * @param request the update request
     * @return the updated project
     * @throws ResourceNotFoundException if the project or a newly referenced entity does not exist
     * @throws DuplicateResourceException if the new name or code is already used by another project
     * @throws BusinessRuleException if a newly referenced entry is inactive, a unit has the wrong type, a price target
     * is set without a currency, or an amount is set without its unit (or the reverse)
     */
    public ProjectResponse update(UUID id, UpdateProjectRequest request) {
        log.info("Updating project with ID: {}", id);

        Project entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Project with name already exists: {}", name);
                throw new DuplicateResourceException("exception.duplicate.project.name", name);
            }
            entity.setName(name);
        });

        request.code().ifPresent(code -> {
            if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
                log.warn("Project with code already exists: {}", code);
                throw new DuplicateResourceException("exception.duplicate.project.code", code);
            }
            entity.setCode(code);
        });

        request.rinseStatusId().ifPresent(rinseStatusId -> entity.setRinseStatus(resolveRinseStatus(rinseStatusId)));
        request.brandId().ifPresent(brandId -> entity.setBrand(resolveBrand(brandId)));
        request.formulationProductTypeId()
                .ifPresent(typeId -> entity.setFormulationProductType(resolveFormulationProductType(typeId)));
        request.labId().ifPresent(labId -> entity.setLab(resolveLab(labId)));
        request.subcontractorId()
                .ifPresent(subcontractorId -> entity.setSubcontractor(resolveSubcontractor(subcontractorId)));
        request.targetLaunchDate().ifPresent(entity::setTargetLaunchDate);
        request.comment().ifPresent(entity::setComment);

        request.teamMemberUsernames().ifPresent(usernames -> {
            entity.getTeam().clear();
            entity.getTeam().addAll(resolveTeamMembers(entity, usernames));
        });

        request.brief().ifPresent(brief -> applyBrief(entity, brief));
        request.pricing().ifPresent(pricing -> applyPricing(entity, pricing));
        request.samples().ifPresent(samples -> applySamples(entity, samples));
        request.applicationUseIds().ifPresent(ids -> replaceApplicationUses(entity, ids));
        request.targetMarketCodes().ifPresent(codes -> replaceTargetMarkets(entity, codes));

        Project updated = repository.save(entity);
        log.info("Project updated with ID: {}", id);
        return ProjectMapper.toResponse(updated, LocalDate.now());
    }

    /**
     * Deletes a project, its variants (by cascade) and its attachments with their stored files.
     *
     * <p>
     * Refused while any of the project's variants still has a formula: the variant cascade would meet
     * {@code fk_formula_variant ... ON DELETE RESTRICT}, so the count is checked first and the refusal is the same
     * {@link ResourceInUseException} {@code VariantService#delete} raises for one variant. The count is not serialised
     * against a concurrent formula creation, so the database refusal is translated too (see
     * {@link #deleteAndFlushOrTranslateConflict(UUID)}).
     *
     * <p>
     * The attachments go in three steps: {@link ProjectDocumentService#detachAll(UUID)} collects their files and
     * deletes the links, the project is deleted and FLUSHED, and only then
     * {@link ProjectDocumentService#deleteFiles(List)} removes the stored files - so a refused delete rolls back the
     * links and leaves every attachment, file included, in place.
     *
     * @param id the project ID
     * @throws ResourceNotFoundException if the project does not exist
     * @throws ResourceInUseException if a variant of the project still has a formula
     * @throws IOException if a stored attachment file cannot be deleted
     */
    public void delete(UUID id) throws IOException {
        log.info("Deleting project with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Project not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.project.not.found.by.id", id);
        }

        long formulaCount = formulaRepository.countByVariant_Project_Id(id);
        if (formulaCount > 0) {
            log.warn("Refusing to delete project {}: its variants still have {} formula(s)", id, formulaCount);
            throw new ResourceInUseException("exception.project.in.use", formulaCount);
        }

        List<UUID> attachmentFileIds = projectDocumentService.detachAll(id);
        deleteAndFlushOrTranslateConflict(id);
        projectDocumentService.deleteFiles(attachmentFileIds);
        log.info("Project deleted with ID: {} ({} attachment file(s) removed)", id, attachmentFileIds.size());
    }

    /**
     * Deletes the project and FLUSHES, translating a database refusal into the {@link ResourceInUseException} the
     * pre-check in {@link #delete(UUID)} raises.
     *
     * <p>
     * The flush is what makes the translation reachable: {@code deleteById} only schedules the DELETE, so without it
     * the refusal would surface at commit, outside this {@code try}. In production the only refusal on this path is
     * {@code fk_formula_variant}'s RESTRICT, met when a formula is created between the pre-check and this statement.
     *
     * @param id the project ID
     * @throws ResourceInUseException if the database refuses the delete
     */
    private void deleteAndFlushOrTranslateConflict(UUID id) {
        try {
            repository.deleteById(id);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            log.warn("Project delete rejected by database constraint for ID: {}", id);
            throw new ResourceInUseException("exception.project.in.use.unknown.count", ex);
        }
    }

    /**
     * Changes a project's status, appending a {@link ProjectStatusHistory} entry and updating {@code statusReason}.
     *
     * <p>
     * A non-blank {@code reason} is required when transitioning to "On Hold" or "Cancelled" - mirrored server-side even
     * though the frontend also validates it, as defense in depth.
     *
     * @param id the project ID
     * @param request the status change request
     * @return the updated project response
     * @throws ResourceNotFoundException if the project or target status does not exist
     * @throws BusinessRuleException if the target status requires a reason and none was provided
     */
    public ProjectResponse changeStatus(UUID id, ChangeProjectStatusRequest request) {
        log.info("Changing status of project {} to {}", id, request.statusId());

        Project entity = getEntityById(id);
        ProjectStatus targetStatus = projectStatusRepository.findById(request.statusId()).orElseThrow(
                () -> new ResourceNotFoundException("exception.project.status.not.found.by.id", request.statusId()));

        if (statusRequiresReason(targetStatus) && (request.reason() == null || request.reason().isBlank())) {
            log.warn("Status change to '{}' for project {} is missing a required reason", targetStatus.getName(), id);
            throw new BusinessRuleException("exception.project.status.reason.required", targetStatus.getName());
        }

        ProjectStatus previousStatus = entity.getProjectStatus();
        entity.setProjectStatus(targetStatus);
        entity.setStatusReason(request.reason());
        entity.getStatusHistory()
                .add(ProjectStatusHistory.builder().project(entity).fromStatus(previousStatus).toStatus(targetStatus)
                        .reason(request.reason()).changedAt(ZonedDateTime.now())
                        .changedBy(SecurityContextHelper.getCurrentUsername()).build());

        Project updated = repository.save(entity);
        log.info("Project {} status changed to {}", id, targetStatus.getName());
        return ProjectMapper.toResponse(updated, LocalDate.now());
    }

    private boolean statusRequiresReason(ProjectStatus status) {
        return "On Hold".equalsIgnoreCase(status.getName()) || "Cancelled".equalsIgnoreCase(status.getName());
    }

    /**
     * Loads a project for a single-project read or write, with its MP-729 detail references and applications/uses
     * fetched in the same query ({@link ProjectRepository#findDetailById(UUID)}); its target markets load lazily, in
     * one further query, inside the calling transaction.
     *
     * @param id the project ID
     * @return the project
     * @throws ResourceNotFoundException if the project does not exist
     */
    Project getEntityById(UUID id) {
        return repository.findDetailById(id).orElseThrow(() -> {
            log.warn("Project not found with ID: {}", id);
            return new ResourceNotFoundException("exception.project.not.found.by.id", id);
        });
    }

    /** Replaces the Brief card's four free texts; blank becomes {@code null}. */
    private static void applyBrief(Project entity, UpdateProjectRequest.BriefFields brief) {
        entity.setTargetConsumer(blankToNull(brief.targetConsumer()));
        entity.setClaims(blankToNull(brief.claims()));
        entity.setFormulationConstraints(blankToNull(brief.formulationConstraints()));
        entity.setPackagingConstraints(blankToNull(brief.packagingConstraints()));
    }

    /**
     * Replaces the Pricing card. A price target needs a currency ({@code chk_project_price_target_currency}); a
     * currency alone is allowed.
     */
    private void applyPricing(Project entity, UpdateProjectRequest.PricingFields pricing) {
        String currencyCode = blankToNull(pricing.currencyCode());
        boolean anyTarget =
                Stream.of(pricing.costPriceTarget(), pricing.distributorPriceTarget(), pricing.retailPriceTarget())
                        .anyMatch(Objects::nonNull);
        if (anyTarget && currencyCode == null) {
            log.warn("Rejected pricing of project {}: a price target is set without a currency", entity.getId());
            throw new BusinessRuleException("exception.project.price.target.currency.required");
        }
        entity.setCurrency(resolveCurrency(currencyCode, entity.getCurrency()));
        entity.setCostPriceTarget(pricing.costPriceTarget());
        entity.setDistributorPriceTarget(pricing.distributorPriceTarget());
        entity.setRetailPriceTarget(pricing.retailPriceTarget());
    }

    /**
     * Replaces the Samples card. Each amount and its unit are set together or not at all
     * ({@code chk_project_sample_quantity_unit}, {@code chk_project_bulk_weight_unit}).
     */
    private void applySamples(Project entity, UpdateProjectRequest.SampleFields samples) {
        requirePaired(samples.sampleQuantity(), samples.sampleQuantityUnitId(),
                "exception.project.sample.quantity.unit.pair");
        requirePaired(samples.bulkWeight(), samples.bulkWeightUnitId(), "exception.project.bulk.weight.unit.pair");
        entity.setSampleQuantityUnit(resolveUnit(samples.sampleQuantityUnitId(), entity.getSampleQuantityUnit(),
                SAMPLE_QUANTITY_UNIT_TYPE_CODE, "exception.project.sample.quantity.unit.type"));
        entity.setSampleQuantity(samples.sampleQuantity());
        entity.setBulkWeightUnit(resolveUnit(samples.bulkWeightUnitId(), entity.getBulkWeightUnit(),
                BULK_WEIGHT_UNIT_TYPE_CODE, "exception.project.bulk.weight.unit.type"));
        entity.setBulkWeight(samples.bulkWeight());
    }

    private static void requirePaired(BigDecimal amount, UUID unitId, String messageKey) {
        if ((amount == null) != (unitId == null)) {
            log.warn("Rejected project samples: an amount and its unit must be set together ({})", messageKey);
            throw new BusinessRuleException(messageKey);
        }
    }

    /**
     * Resolves the pricing currency. The currency already saved is kept as it is - not re-checked - so a currency
     * deactivated since does not block an unrelated save; a newly chosen one must exist and be active.
     */
    private Currency resolveCurrency(String code, Currency current) {
        if (code == null) {
            return null;
        }
        if (current != null && code.equals(current.getCode())) {
            return current;
        }
        Currency currency = currencyRepository.findById(code).orElseThrow(() -> {
            log.warn("Currency not found with code: {}", code);
            return new ResourceNotFoundException("exception.currency.not.found.by.code", code);
        });
        requireActive(currency.getActive(), currency.getName());
        return currency;
    }

    /**
     * Resolves a sample unit. The unit already saved is kept as it is - neither its active flag nor its type is
     * re-checked; a newly chosen one must exist, be active and belong to the required unit type, matched on the type's
     * code, and that type must be active too - the client hides an inactive type's units, so the server refuses them
     * ({@code exception.reference.data.inactive}, naming the type).
     */
    private Unit resolveUnit(UUID unitId, Unit current, String requiredTypeCode, String wrongTypeKey) {
        if (unitId == null) {
            return null;
        }
        if (current != null && unitId.equals(current.getId())) {
            return current;
        }
        Unit unit = unitRepository.findById(unitId).orElseThrow(() -> {
            log.warn("Unit not found with ID: {}", unitId);
            return new ResourceNotFoundException("exception.unit.not.found.by.id", unitId);
        });
        requireActive(unit.getActive(), unit.getName());
        String typeCode = unit.getUnitType() != null ? unit.getUnitType().getCode() : null;
        if (!requiredTypeCode.equals(typeCode)) {
            log.warn("Rejected unit '{}' of type '{}': a {} unit is required", unit.getCode(), typeCode,
                    requiredTypeCode);
            throw new BusinessRuleException(wrongTypeKey, unit.getName());
        }
        requireActive(unit.getUnitType().getActive(), unit.getUnitType().getName());
        return unit;
    }

    /**
     * Replaces the project's applications/uses with the requested set (duplicates collapsed). Entries already linked
     * are kept without a check; each newly linked one must exist and be active.
     */
    private void replaceApplicationUses(Project entity, List<UUID> requestedIds) {
        Set<UUID> ids =
                requestedIds.stream().filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<UUID, SubstanceApplicationAndUse> linked = entity.getApplicationUses().stream()
                .collect(Collectors.toMap(SubstanceApplicationAndUse::getId, Function.identity()));
        List<UUID> added = ids.stream().filter(id -> !linked.containsKey(id)).toList();
        Map<UUID, SubstanceApplicationAndUse> found = added.isEmpty() ? Map.of()
                : applicationUseRepository.findAllById(added).stream()
                        .collect(Collectors.toMap(SubstanceApplicationAndUse::getId, Function.identity()));
        List<String> missing = added.stream().filter(id -> !found.containsKey(id)).map(UUID::toString).toList();
        if (!missing.isEmpty()) {
            log.warn("Applications/uses not found: {}", missing);
            throw new ResourceNotFoundException("exception.applications.not.found.by.ids",
                    String.join(ID_LIST_SEPARATOR, missing));
        }
        found.values().forEach(use -> requireActive(use.getActive(), use.getName()));
        Set<SubstanceApplicationAndUse> next = ids.stream().map(id -> linked.getOrDefault(id, found.get(id)))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        entity.getApplicationUses().retainAll(next);
        entity.getApplicationUses().addAll(next);
    }

    /**
     * Replaces the project's target markets with the requested country codes (stripped, blanks dropped, duplicates
     * collapsed). Countries already linked are kept without a check; each newly linked one must exist and be active.
     */
    private void replaceTargetMarkets(Project entity, List<String> requestedCodes) {
        Set<String> codes = requestedCodes.stream().map(ProjectService::blankToNull).filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, Country> linked =
                entity.getTargetMarkets().stream().collect(Collectors.toMap(Country::getCode, Function.identity()));
        List<String> added = codes.stream().filter(code -> !linked.containsKey(code)).toList();
        Map<String, Country> found = added.isEmpty() ? Map.of()
                : countryRepository.findAllById(added).stream()
                        .collect(Collectors.toMap(Country::getCode, Function.identity()));
        List<String> missing = added.stream().filter(code -> !found.containsKey(code)).toList();
        if (!missing.isEmpty()) {
            log.warn("Countries not found: {}", missing);
            throw new ResourceNotFoundException("exception.countries.not.found.by.codes",
                    String.join(ID_LIST_SEPARATOR, missing));
        }
        found.values().forEach(country -> requireActive(country.getActive(), country.getName()));
        Set<Country> next = codes.stream().map(code -> linked.getOrDefault(code, found.get(code)))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        entity.getTargetMarkets().retainAll(next);
        entity.getTargetMarkets().addAll(next);
    }

    /**
     * Rejects a newly referenced reference-data entry that is not active, as {@code RawmaterialSiteService} does.
     *
     * @param active the entry's active flag; {@code null} is treated as inactive
     * @param name the entry's display name, the message parameter
     */
    private static void requireActive(Boolean active, String name) {
        if (!Boolean.TRUE.equals(active)) {
            log.warn("Rejected project write: reference data '{}' is inactive", name);
            throw new BusinessRuleException("exception.reference.data.inactive", name);
        }
    }

    /** Strips a free-text value, storing a blank one as {@code null}. */
    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private RinseStatus resolveRinseStatus(UUID rinseStatusId) {
        return rinseStatusRepository.findById(rinseStatusId).orElseThrow(
                () -> new ResourceNotFoundException("exception.rinse.status.not.found.by.id", rinseStatusId));
    }

    private Brand resolveBrand(UUID brandId) {
        if (brandId == null) {
            return null;
        }
        return brandRepository.findById(brandId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.brand.not.found.by.id", brandId));
    }

    private FormulationProductType resolveFormulationProductType(UUID formulationProductTypeId) {
        if (formulationProductTypeId == null) {
            return null;
        }
        return formulationProductTypeRepository.findById(formulationProductTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.formulation.product.type.not.found.by.id",
                        formulationProductTypeId));
    }

    private Lab resolveLab(UUID labId) {
        if (labId == null) {
            return null;
        }
        return labRepository.findById(labId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.lab.not.found.by.id", labId));
    }

    private Company resolveSubcontractor(UUID subcontractorId) {
        if (subcontractorId == null) {
            return null;
        }
        return companyRepository.findById(subcontractorId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.company.not.found.by.id", subcontractorId));
    }

    private MilestoneTemplate resolveMilestoneTemplate(UUID templateId) {
        return milestoneTemplateRepository.findById(templateId).orElseThrow(
                () -> new ResourceNotFoundException("exception.milestone.template.not.found.by.id", templateId));
    }

    private List<ProjectTeamMember> resolveTeamMembers(Project project, List<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return List.of();
        }
        List<ProjectTeamMember> result = new ArrayList<>();
        for (String username : usernames) {
            TeamMember teamMember = teamMemberService.findOrCreateByUsername(username);
            result.add(ProjectTeamMember.builder()
                    .id(new ProjectTeamMember.ProjectTeamMemberId(project.getId(), teamMember.getId())).project(project)
                    .teamMember(teamMember).build());
        }
        return result;
    }

    private List<ProjectMilestone> toMilestonesFromTemplate(MilestoneTemplate template) {
        MilestoneStatus pendingStatus = resolveDefaultMilestoneStatus();
        List<ProjectMilestone> milestones = new ArrayList<>();
        template.getSteps().forEach(step -> milestones.add(ProjectMilestone.builder().label(step.getLabelName())
                .milestoneStatus(pendingStatus).sortOrder(step.getSortOrder()).build()));
        return milestones;
    }

    private MilestoneStatus resolveDefaultMilestoneStatus() {
        return milestoneStatusRepository.findByNameIgnoreCase(DEFAULT_MILESTONE_STATUS_NAME)
                .orElseThrow(() -> new ResourceNotFoundException("exception.milestone.status.not.found.by.id",
                        DEFAULT_MILESTONE_STATUS_NAME));
    }
}
