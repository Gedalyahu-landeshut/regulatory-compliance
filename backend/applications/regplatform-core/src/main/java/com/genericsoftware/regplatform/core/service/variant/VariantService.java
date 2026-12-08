package com.genericsoftware.regplatform.core.service.variant;

import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.variant.CreateVariantRequest;
import com.genericsoftware.regplatform.core.dto.variant.LatestFormulaResponse;
import com.genericsoftware.regplatform.core.dto.variant.UpdateVariantRequest;
import com.genericsoftware.regplatform.core.dto.variant.VariantResponse;
import com.genericsoftware.regplatform.core.dto.variant.VariantSearchCriteria;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.variant.VariantMapper;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.formula.VariantFormulaCount;
import com.genericsoftware.regplatform.core.repository.formula.VariantFormulaSummary;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.specification.VariantSpecification;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostService;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostService.CostPerKg;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing Variant entities - level 2 of the Formulation hierarchy ({@code Project &gt; Variant &gt;
 * Formula &gt; Batch}).
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class VariantService {

    private final VariantRepository repository;
    private final ProjectRepository projectRepository;
    private final FormulaRepository formulaRepository;
    private final FormulaCostService formulaCostService;

    /**
     * Creates a new variant under a project.
     *
     * @param request the create request
     * @return the created variant response
     * @throws ResourceNotFoundException if the parent project does not exist
     * @throws DuplicateResourceException if a variant with the same code already exists, or one with the same name
     * already exists within the parent project
     */
    public VariantResponse create(CreateVariantRequest request) {
        log.info("Creating new variant with name: {} under project: {}", request.name(), request.projectId());

        Project project = resolveProject(request.projectId());

        if (repository.existsByCodeIgnoreCase(request.code())) {
            log.warn("Variant with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.duplicate.variant.code", request.code());
        }
        if (repository.existsByProject_IdAndNameIgnoreCase(project.getId(), request.name())) {
            log.warn("Variant with name already exists in project {}: {}", project.getId(), request.name());
            throw new DuplicateResourceException("exception.duplicate.variant.name", request.name());
        }

        Variant entity = Variant.builder().project(project).name(request.name()).code(request.code())
                .shade(request.shade()).description(request.description()).build();

        Variant saved = saveOrTranslateConflict(entity);
        log.info("Variant created with ID: {}", saved.getId());
        // A Variant created in this transaction provably has no formulas: a Formula requires an existing parent
        // Variant, so none can reference an id that did not exist a moment ago. No query is needed to know this.
        return VariantMapper.toResponse(saved);
    }

    /**
     * Finds a variant by ID, including its read-time formula count, latest formula and that formula's estimated cost
     * per kg.
     *
     * @param id the variant ID
     * @return the variant response
     * @throws ResourceNotFoundException if the variant does not exist
     */
    @Transactional(readOnly = true)
    public VariantResponse findById(UUID id) {
        return withFormulaSnapshot(getEntityById(id));
    }

    /**
     * Searches variants with criteria and pagination, backing the Variants list under a Project.
     *
     * <p>
     * Each response carries its read-time formula count and latest formula, computed for the whole page in a fixed
     * <b>two</b> queries on top of the page query - one grouped count and one ordered projection - regardless of how
     * many variants the page holds, plus the latest formulas' estimated cost per kg, batched for the whole page by
     * {@link FormulaCostService} in a fixed number of queries per page: one line query, at most one per pre-mix tree
     * level, and the price resolutions per distinct site - independent of the number of variants and of pre-mixes. See
     * {@link #buildVariantResponsesPage(Page)}.
     *
     * @param criteria the search criteria
     * @param pageable the pagination information
     * @return the paged variant responses
     */
    @Transactional(readOnly = true)
    public Page<VariantResponse> search(VariantSearchCriteria criteria, Pageable pageable) {
        log.debug("Searching variants with criteria: {}, pagination: {}", criteria, pageable);
        Page<Variant> page = repository.findAll(VariantSpecification.bySearchCriteria(criteria), pageable);
        return buildVariantResponsesPage(page);
    }

    public VariantResponse update(UUID id, UpdateVariantRequest request) {
        log.info("Updating variant with ID: {}", id);

        Variant entity = getEntityById(id);

        request.code().ifPresent(code -> {
            if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
                log.warn("Variant with code already exists: {}", code);
                throw new DuplicateResourceException("exception.duplicate.variant.code", code);
            }
            entity.setCode(code);
        });

        request.name().ifPresent(name -> {
            if (repository.existsByProject_IdAndNameIgnoreCaseAndIdNot(entity.getProject().getId(), name, id)) {
                log.warn("Variant with name already exists in project {}: {}", entity.getProject().getId(), name);
                throw new DuplicateResourceException("exception.duplicate.variant.name", name);
            }
            entity.setName(name);
        });

        request.shade().ifPresent(entity::setShade);
        request.description().ifPresent(entity::setDescription);
        request.texture().ifPresent(entity::setTexture);
        request.fragrance().ifPresent(entity::setFragrance);
        request.color().ifPresent(color -> entity.setColor(color.isEmpty() ? null : color));

        Variant updated = saveOrTranslateConflict(entity);
        log.info("Variant updated with ID: {}", id);
        // The frontend feeds this response straight into state, so it must carry the real pair: a defaulted
        // totalFormulas of 0 would flip the Latest-formula card to its empty state and unblock the delete guard
        // after any attribute edit, until the next reload.
        return withFormulaSnapshot(updated);
    }

    /**
     * Deletes a variant by ID, refusing while it still has formulas.
     *
     * <p>
     * The {@code fk_formula_variant ... ON DELETE RESTRICT} constraint already refuses the write, but only as an opaque
     * integrity error. Checking first turns that into a precise 409 naming how many formulas block the deletion; the
     * translation in {@link #deleteOrTranslateConflict(UUID)} keeps the constraint as the backstop for the
     * check-then-act race, since nothing serialises the two statements.
     *
     * @param id the variant ID
     * @throws ResourceNotFoundException if the variant does not exist
     * @throws ResourceInUseException if the variant still has one or more formulas
     */
    public void delete(UUID id) {
        log.info("Deleting variant with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Variant not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.variant.not.found.by.id", id);
        }

        long formulaCount = formulaRepository.countByVariant_Id(id);
        if (formulaCount > 0) {
            log.warn("Refusing to delete variant {}: still has {} formula(s)", id, formulaCount);
            throw new ResourceInUseException("exception.variant.in.use", formulaCount);
        }

        deleteOrTranslateConflict(id);
        log.info("Variant deleted with ID: {}", id);
    }

    Variant getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Variant not found with ID: {}", id);
            return new ResourceNotFoundException("exception.variant.not.found.by.id", id);
        });
    }

    private Project resolveProject(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.project.not.found.by.id", projectId));
    }

    /**
     * Saves the entity, translating a database-level unique-constraint violation into a precise
     * {@link DuplicateResourceException} rather than letting the raw {@link DataIntegrityViolationException} surface as
     * an opaque 500. This is a backstop for the check-then-act race between the pre-checks above and this save - the
     * checks are not sufficient on their own since neither is executed under a lock.
     *
     * @param entity the variant to save
     * @return the saved entity
     * @throws DuplicateResourceException if the database rejects the write as a duplicate
     */
    private Variant saveOrTranslateConflict(Variant entity) {
        try {
            return repository.save(entity);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Variant save rejected by database constraint for code '{}' / name '{}'", entity.getCode(),
                    entity.getName());
            throw new DuplicateResourceException("exception.duplicate.variant.code.or.name", ex, entity.getCode(),
                    entity.getName());
        }
    }

    /**
     * Deletes the variant, translating the {@code fk_formula_variant ... ON DELETE RESTRICT} refusal into the same
     * {@link ResourceInUseException} the pre-check above raises.
     *
     * <p>
     * The pre-check is not sufficient on its own: nothing serialises it against a concurrent formula creation, so a
     * formula can appear between the count and this statement. Mirrors {@link #saveOrTranslateConflict(Variant)}.
     *
     * @param id the variant ID
     * @throws ResourceInUseException if the database refuses the delete because formulas still reference the variant
     */
    private void deleteOrTranslateConflict(UUID id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Variant delete rejected by database constraint for ID: {}", id);
            throw new ResourceInUseException("exception.variant.in.use.unknown.count", ex);
        }
    }

    /**
     * Builds a single variant's response, reading its formula count, latest formula and that formula's estimated cost
     * through the same batch path the list uses - a one-element page costs what a page does.
     *
     * @param entity the variant
     * @return the response carrying the read-time formula values
     */
    private VariantResponse withFormulaSnapshot(Variant entity) {
        List<UUID> ids = List.of(entity.getId());
        Map<UUID, LatestFormulaResponse> latest = latestByVariantId(ids);
        return toResponse(entity, countsByVariantId(ids), latest, costsByFormulaId(latest));
    }

    /**
     * Builds a page of variant responses with batch fetching, so the formula values cost a number of queries that does
     * not grow with the page size.
     *
     * <p>
     * Follows the established batch-fetch skeleton: early-return on an empty page, extract the ids, run the batch
     * queries once, group into maps, then map the page reading those maps - <b>no query inside the lambda</b>. For a
     * page of 20 variants the formula pair is 2 extra queries rather than 40; the cost adds one batched estimate for
     * the whole page, whose statement count depends on the pre-mix tree depth and the distinct sites, never on the
     * number of variants or of distinct pre-mixes (see {@link FormulaCostService}).
     *
     * @param page the page of variants
     * @return the page of responses, each carrying its formula count, latest formula and estimated cost
     */
    private Page<VariantResponse> buildVariantResponsesPage(Page<Variant> page) {
        if (page.isEmpty()) {
            return page.map(VariantMapper::toResponse);
        }

        List<UUID> variantIds = page.getContent().stream().map(Variant::getId).toList();
        Map<UUID, Integer> counts = countsByVariantId(variantIds);
        Map<UUID, LatestFormulaResponse> latest = latestByVariantId(variantIds);
        Map<UUID, CostPerKg> costs = costsByFormulaId(latest);

        return page.map(variant -> toResponse(variant, counts, latest, costs));
    }

    /**
     * Estimates the cost per kg of every latest formula in ONE batched call (MP-729 AC4) - see
     * {@link FormulaCostService} for its statement count.
     *
     * @param latest latest formula by variant id
     * @return cost by FORMULA id; a formula that cannot be costed is absent
     */
    private Map<UUID, CostPerKg> costsByFormulaId(Map<UUID, LatestFormulaResponse> latest) {
        return formulaCostService.estimateCostPerKg(latest.values().stream().map(LatestFormulaResponse::id).toList());
    }

    /**
     * Maps one variant from the batch maps; the cost is the LATEST formula's, so a variant with no formula, or whose
     * latest formula cannot be costed, carries a {@code null} cost and currency.
     */
    private static VariantResponse toResponse(Variant variant, Map<UUID, Integer> counts,
            Map<UUID, LatestFormulaResponse> latest, Map<UUID, CostPerKg> costs) {
        LatestFormulaResponse latestFormula = latest.get(variant.getId());
        CostPerKg cost = latestFormula == null ? null : costs.get(latestFormula.id());
        return VariantMapper.toResponse(variant, counts.getOrDefault(variant.getId(), 0), latestFormula,
                cost == null ? null : cost.amount(), cost == null ? null : cost.currencyCode());
    }

    /**
     * Groups the one-query formula count by variant id. Variants with no formulas are absent from the map, so callers
     * must default a missing key to zero.
     *
     * @param variantIds the variant ids, never empty
     * @return count by variant id
     */
    private Map<UUID, Integer> countsByVariantId(List<UUID> variantIds) {
        return formulaRepository.countByVariantIdIn(variantIds).stream()
                .collect(Collectors.toMap(VariantFormulaCount::variantId, row -> Math.toIntExact(row.formulaCount())));
    }

    /**
     * Groups the one-query ordered formula projection by variant id, keeping the FIRST row of each group.
     *
     * <p>
     * The query orders rows latest-first within each variant ({@code createdDate DESC, code DESC}, NULL dates last), so
     * the first row seen for a variant is its latest formula. The merge function therefore keeps the existing entry and
     * discards every later candidate.
     *
     * @param variantIds the variant ids, never empty
     * @return latest formula by variant id; variants with no formulas are absent
     */
    private Map<UUID, LatestFormulaResponse> latestByVariantId(List<UUID> variantIds) {
        return formulaRepository.findLatestByVariantIdIn(variantIds).stream().collect(Collectors
                .toMap(VariantFormulaSummary::variantId, VariantService::toLatestFormula, (first, later) -> first));
    }

    private static LatestFormulaResponse toLatestFormula(VariantFormulaSummary row) {
        return new LatestFormulaResponse(row.id(), row.code(), row.name(), row.statusCode(), row.createdDate());
    }
}
