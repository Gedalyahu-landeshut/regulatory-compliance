package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.ChangeFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.formula.CreateFormulaRequest;
import com.genericsoftware.regplatform.core.dto.formula.FormulaResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaSearchCriteria;
import com.genericsoftware.regplatform.core.dto.formula.PremixCandidateResponse;
import com.genericsoftware.regplatform.core.dto.formula.UnlockFormulaCompositionRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.formula.FormulaMapper;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPremixUseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.formula.PremixCandidateRow;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.specification.FormulaSpecification;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing Formula entities - level 3 of the Formulation hierarchy
 * ({@code Project &gt; Variant &gt; Formula &gt; Batch}) and the regulatory unit of record (MP-612).
 *
 * <p>
 * This class owns the workflow rules the database deliberately does not enforce:
 *
 * <ul>
 * <li>§3.2 - a new formula always starts in {@code DEVELOPMENT}, whatever its creation source.</li>
 * <li>§4.1 - at most one formula per Variant holds {@code VALIDATED_ACTIVE}; activating one archives the incumbent in
 * the same transaction.</li>
 * <li>§4.2 (as revised by MP-709) - no fixed transition graph: any move to a different, active status is permitted
 * except one that leaves a locked composition for an unlocked one, which must go through the unlock endpoint. Moving
 * into {@code SUBMISSION_REJECTED} requires a reason. See {@link FormulaWorkflow}.</li>
 * <li>§4.4 - the composition lock, always read from the status row's {@code locksComposition} flag and never inferred
 * from a status code.</li>
 * <li>§4.5 - the pre-mix flag cannot be turned off while daughter formulas still consume the formula.</li>
 * </ul>
 *
 * <p>
 * Every mutating method is transactional, which is what makes the §4.1 invariant hold: the incumbent's archive and the
 * newcomer's activation either both land or neither does.
 *
 * @see FormulaWorkflow
 * @see FormulaAuditService
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FormulaService {

    /** Field key of the industrial site, as stored in the audit trail and named in refusals (§6.2). */
    private static final String ATTRIBUTE_INDUSTRIAL_SITE_ID = "industrialSiteId";

    /** Field key of the formulator (§6.2). */
    private static final String ATTRIBUTE_FORMULATOR_ID = "formulatorId";

    /** Field key of the pre-mix flag (§6.2). */
    private static final String ATTRIBUTE_IS_PREMIX = "isPremix";

    /** Field key of the formula code (§6.2). */
    private static final String ATTRIBUTE_CODE = "code";

    /** Field key of the external code (§6.2). */
    private static final String ATTRIBUTE_EXTERNAL_CODE = "externalCode";

    /** Field key of the name (§6.2). */
    private static final String ATTRIBUTE_NAME = "name";

    /** Field key of the version reason (§6.2). */
    private static final String ATTRIBUTE_VERSION_REASON = "versionReason";

    /** Field key of the notes (§6.2). */
    private static final String ATTRIBUTE_NOTES = "notes";

    /** Display value of a true boolean attribute in the History tab (§6.2). */
    private static final String DISPLAY_YES = "Yes";

    /** Display value of a false boolean attribute in the History tab (§6.2). */
    private static final String DISPLAY_NO = "No";

    /**
     * How many pre-mix candidates one search answers with (MP-691 AC1).
     *
     * <p>
     * The picker renders a short list, and every candidate returned costs a share of the second query that reads and
     * sums the candidates' filled lines - on each debounced keystroke. The cap is applied by the query, so a broader
     * term answers with the best-ranked page rather than with the whole table.
     */
    public static final int MAX_PREMIX_CANDIDATES = 50;

    /** The first - and only - page of pre-mix candidates a search reads. */
    private static final Pageable PREMIX_CANDIDATE_PAGE = PageRequest.of(0, MAX_PREMIX_CANDIDATES);

    private final FormulaRepository repository;
    private final FormulaStatusRepository statusRepository;
    private final FormulaPremixUseRepository premixUseRepository;
    private final VariantRepository variantRepository;
    private final SiteReferenceDataRepository siteRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final FormulaAuditService auditService;
    private final FormulaCompositionService compositionService;

    /**
     * Creates a formula under a Variant (§3.2).
     *
     * <p>
     * The status is initialised to {@code DEVELOPMENT} by this method regardless of the creation source - a duplicated
     * formula does not inherit its source's status, and the source formula is never modified. When duplicating, the
     * source's code is recorded as provenance and its composition - every phase and line with raw material, percentage,
     * QSP flag, order and the line's instruction, but never a lot nor a batch (MP-690 AC10, MP-723 AC12) - is copied in
     * this same transaction by {@link FormulaCompositionService#copyComposition(UUID, UUID)}. A blank formula starts
     * with no phase and no line.
     *
     * <p>
     * <strong>The general operating procedure is copied HERE, not by the composition copy</strong> (MP-723 AC12): it
     * lives on the formula row, which {@code copyComposition} never touches, and it is not a field of the request - the
     * duplicate dialog does not ask for one. Both duplicate modes reach this single path, since
     * {@code FormulaCreationSource.isDuplication()} is true for either and a resolved {@code source} - not the mode -
     * is what the copy keys off. A blank creation leaves it {@code null}.
     *
     * @param request the create request
     * @return the created formula
     * @throws ResourceNotFoundException if the Variant, site, formulator, source formula or the {@code DEVELOPMENT}
     * status reference row does not exist
     * @throws DuplicateResourceException if the formula code is already taken
     * @throws BusinessRuleException if the creation source and {@code sourceFormulaId} contradict each other
     */
    public FormulaResponse create(CreateFormulaRequest request) {
        log.info("Creating formula '{}' under variant {} from source {}", request.code(), request.variantId(),
                request.source());

        Variant variant = resolveVariant(request.variantId());
        Site site = resolveSite(request.industrialSiteId());
        TeamMember formulator = resolveFormulator(request.formulatorId());
        FormulaStatus initialStatus = resolveStatusByCode(FormulaWorkflow.DEVELOPMENT);

        if (repository.existsByCodeIgnoreCase(request.code())) {
            log.warn("Formula with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.formula.code.already.exists", request.code());
        }

        Formula source = resolveCreationSource(request);

        Formula entity = Formula.builder().variant(variant).code(request.code()).externalCode(request.externalCode())
                .name(request.name()).site(site).formulator(formulator).status(initialStatus)
                .versionReason(request.versionReason()).notes(request.notes()).isPremix(false)
                .duplicatedFromCode(source == null ? null : source.getCode())
                .operatingProcedure(source == null ? null : source.getOperatingProcedure()).build();

        Formula saved = saveOrTranslateConflict(entity);
        if (source != null) {
            compositionService.copyComposition(source.getId(), saved.getId());
        }
        auditService.recordCreated(saved, creationDetail(source));

        log.info("Formula created with ID: {}", saved.getId());
        return FormulaMapper.toResponse(saved);
    }

    /**
     * Retrieves a formula by id.
     *
     * @param id the formula id
     * @return the formula
     * @throws ResourceNotFoundException if no formula has that id
     */
    @Transactional(readOnly = true)
    public FormulaResponse findById(UUID id) {
        log.debug("Fetching formula with ID: {}", id);
        return FormulaMapper.toResponse(getEntityById(id));
    }

    /**
     * Searches formulas with the §3.1 filters, paginated and sorted (MP-682).
     *
     * <p>
     * The sort is handed to the SPECIFICATION and stripped from the {@link Pageable} passed to the repository. That is
     * not a refactor for tidiness: Spring Data resolves an association sort path such as
     * {@code variant.project.brand.name} into an implicit INNER join, which would silently drop every formula whose
     * Project has no Brand and shrink {@code totalElements}. The specification builds the same ordering over its own
     * explicit LEFT joins instead, so a missing Brand sorts as {@code NULL} and no row is lost. Leaving the sort on the
     * {@code Pageable} would add the inner join back alongside it.
     *
     * <p>
     * Pagination itself is untouched - only the sort moves.
     *
     * @param criteria the search criteria
     * @param pageable pagination and sort; the sort's properties are client column ids (see {@code FormulaSortKey})
     * @return the matching formulas
     * @see FormulaSpecification#bySearchCriteria(FormulaSearchCriteria, org.springframework.data.domain.Sort)
     */
    @Transactional(readOnly = true)
    public Page<FormulaResponse> search(FormulaSearchCriteria criteria, Pageable pageable) {
        log.debug("Searching formulas with criteria: {}, pagination: {}", criteria, pageable);
        Pageable unsortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        return repository.findAll(FormulaSpecification.bySearchCriteria(criteria, pageable.getSort()), unsortedPageable)
                .map(FormulaMapper::toResponse);
    }

    /**
     * Lists the formulas that consume the given formula as a pre-mix ingredient (§4.5), ordered by code.
     *
     * <p>
     * ONE statement whatever the number of daughters: every association the response renders - variant, site,
     * formulator and status - is fetch-joined by
     * {@link FormulaPremixUseRepository#findDaughterFormulasByPremixFormulaId(UUID)}, because all four are LAZY and the
     * formula description page reads this section on every load.
     *
     * @param premixId the pre-mix formula id
     * @return the daughter formulas, empty when none consume it
     * @throws ResourceNotFoundException if no formula has that id
     */
    @Transactional(readOnly = true)
    public List<FormulaResponse> findDaughters(UUID premixId) {
        log.debug("Fetching daughter formulas of pre-mix {}", premixId);
        requireExists(premixId);
        return FormulaMapper.toResponseList(premixUseRepository.findDaughterFormulasByPremixFormulaId(premixId));
    }

    /**
     * Searches the pre-mix formulas a composition line may reference (MP-691 AC1).
     *
     * <p>
     * <strong>Whatever their status, Development included.</strong> The status is carried for display and gates
     * nothing, so a freshly created pre-mix is offered the moment it exists. Ranked the way
     * {@code RawMaterialSiteDataService#searchFormulaCandidates} ranks raw materials - exact, then starts-with, then
     * contains, code before name - so the grid can merge the two lists into one comparably ordered picker. A blank term
     * returns nothing, as on the raw-material side.
     *
     * <p>
     * {@code siteId} is accepted so the two candidate endpoints take the same parameters, and deliberately does NOT
     * restrict the result: a pre-mix is site-independent and is priced at the EDITING formula's site when its tree is
     * read, which is exactly what AC3 asks for - the same pre-mix used by a formula made at another site uses that
     * other site's prices.
     *
     * <p>
     * Two queries whatever the number of matches: the ranked candidates, then their own totals in one batch. Both are
     * BOUNDED by {@link #MAX_PREMIX_CANDIDATES}, because the second one reads and sums every filled line of every
     * candidate the first returned, and this runs on each debounced keystroke of the ingredient picker. A term's
     * {@code %} and {@code _} are escaped, so a typed wildcard matches literally instead of matching every pre-mix.
     *
     * <p>
     * <strong>The term is never logged.</strong> It is caller-supplied text with no constraint on its shape, so an
     * embedded CR/LF would forge a second log record; only its LENGTH is logged, which is what a "why did the picker
     * return nothing" question actually needs.
     *
     * @param query the search term, matched case-insensitively against the formula code and name; blank returns nothing
     * @param siteId the editing formula's industrial site, carried for symmetry with the raw-material search
     * @return the ranked pre-mix candidates, each with its own total as entered, at most {@link #MAX_PREMIX_CANDIDATES}
     * of them
     */
    @Transactional(readOnly = true)
    public List<PremixCandidateResponse> searchPremixCandidates(String query, UUID siteId) {
        String needle = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return List.of();
        }
        log.debug("Searching pre-mix candidates for a {}-character term (site {} carried for symmetry)",
                needle.length(), siteId);
        List<PremixCandidateRow> candidates =
                repository.findPremixCandidates(needle, escapeLikeWildcards(needle), PREMIX_CANDIDATE_PAGE);
        if (candidates.isEmpty()) {
            return List.of();
        }
        Map<UUID, BigDecimal> totals = compositionService
                .findPremixTotals(candidates.stream().map(PremixCandidateRow::premixFormulaId).toList());
        return candidates.stream().map(row -> toCandidateResponse(row, totals)).toList();
    }

    /**
     * Escapes the two SQL {@code LIKE} wildcards, and the escape character itself, so a term containing them matches
     * them LITERALLY (MP-691 AC1).
     *
     * <p>
     * Without it {@code q=%} matches every pre-mix in the tenant, and each match is then summed line by line;
     * {@code q=PMX_1} silently matches {@code PMX-1} as well. The escape character is escaped FIRST, or escaping the
     * wildcards would then be undone - {@code "a!b%"} must become {@code "a!!b!%"} and not {@code "a!b!%"}.
     *
     * @param term the lower-cased, trimmed term
     * @return the term as a literal {@code LIKE} pattern body, to be used with
     * {@link FormulaRepository#LIKE_ESCAPE_CHARACTER}
     */
    private static String escapeLikeWildcards(String term) {
        return term
                .replace(FormulaRepository.LIKE_ESCAPE_CHARACTER,
                        FormulaRepository.LIKE_ESCAPE_CHARACTER + FormulaRepository.LIKE_ESCAPE_CHARACTER)
                .replace("%", FormulaRepository.LIKE_ESCAPE_CHARACTER + "%")
                .replace("_", FormulaRepository.LIKE_ESCAPE_CHARACTER + "_");
    }

    /**
     * Maps one ranked candidate, defaulting the total of a pre-mix with no filled line to {@code 0} - an empty
     * composition is a reachable search result (AC1) and the client's figure is not optional.
     */
    private PremixCandidateResponse toCandidateResponse(PremixCandidateRow row, Map<UUID, BigDecimal> totals) {
        return new PremixCandidateResponse(row.premixFormulaId(), row.code(),
                row.name() == null ? FormulaMapper.NO_FORMULA_NAME : row.name(), row.statusCode(), row.statusLabel(),
                row.statusColor(), totals.getOrDefault(row.premixFormulaId(), BigDecimal.ZERO));
    }

    /**
     * Applies a partial update to the eight audited attributes, recording one audit entry per field that actually
     * changes (§2.1, §6.2).
     *
     * <p>
     * Two refusals abort the whole update before anything is written, so a rejected field can never leave a
     * half-applied edit behind:
     *
     * <ul>
     * <li>changing the industrial site while the composition is locked (§2.1), because the site determines the
     * site-specific raw material codes and prices of that composition;</li>
     * <li>turning the pre-mix flag off while daughter formulas still consume this one (§4.5).</li>
     * </ul>
     *
     * <p>
     * Submitting a field with its current value is not a change: it is accepted, writes no audit entry, and - for the
     * industrial site - is not refused even on a locked formula.
     *
     * @param id the formula id
     * @param request the partial update
     * @return the updated formula
     * @throws ResourceNotFoundException if the formula, the new site or the new formulator does not exist
     * @throws DuplicateResourceException if the new code is already taken by another formula
     * @throws ResourceInUseException if the composition is locked and the site would change, or if the pre-mix flag
     * would be turned off while daughters still consume the formula
     */
    public FormulaResponse update(UUID id, UpdateFormulaRequest request) {
        log.info("Updating formula with ID: {}", id);

        Formula entity = getEntityById(id);

        applyCodeChange(entity, request.code(), id);
        applySimpleChange(entity, ATTRIBUTE_EXTERNAL_CODE, request.externalCode(), entity.getExternalCode(),
                entity::setExternalCode);
        applySimpleChange(entity, ATTRIBUTE_NAME, request.name(), entity.getName(), entity::setName);
        applySimpleChange(entity, ATTRIBUTE_VERSION_REASON, request.versionReason(), entity.getVersionReason(),
                entity::setVersionReason);
        applySimpleChange(entity, ATTRIBUTE_NOTES, request.notes(), entity.getNotes(), entity::setNotes);
        applySiteChange(entity, request.industrialSiteId());
        applyFormulatorChange(entity, request.formulatorId());
        applyPremixChange(entity, request.isPremix());

        Formula updated = saveOrTranslateConflict(entity);
        log.info("Formula updated with ID: {}", id);
        return FormulaMapper.toResponse(updated);
    }

    /**
     * Applies a status transition (§4.2, §4.3, as revised by MP-709).
     *
     * <p>
     * Any move to a different, active status is permitted - standard or custom - except one that leaves a locked
     * composition for an unlocked one, which must go through
     * {@link #unlockComposition(UUID, UnlockFormulaCompositionRequest)} so its mandatory reason is recorded (see
     * {@link FormulaWorkflow}). The composition's total plays no part: a formula whose composition does not reach 100%
     * can still be submitted. Moving into {@code SUBMISSION_REJECTED} requires a reason.
     *
     * <p>
     * Becoming {@code VALIDATED_ACTIVE}, from whatever status, enforces the §4.1 invariant that a Variant has at most
     * one active formula: the incumbent is archived first, in this same transaction, with its own audit entry
     * attributed to {@code System} (§6.3) since the user acted on a different formula. Moving a formula out of
     * {@code VALIDATED_ACTIVE} by hand activates nothing else, so the Variant is then left with no active formula.
     *
     * @param id the formula id
     * @param request the target status and optional reason
     * @return the updated formula
     * @throws ResourceNotFoundException if the formula or the target status does not exist
     * @throws BusinessRuleException if the target status is inactive or already held, if the move would leave a locked
     * composition for an unlocked one, or if a mandatory reason is missing
     */
    public FormulaResponse changeStatus(UUID id, ChangeFormulaStatusRequest request) {
        log.info("Changing status of formula {} to {}", id, request.status());

        Formula entity = getEntityById(id);
        FormulaStatus currentStatus = entity.getStatus();
        FormulaStatus targetStatus = resolveStatusByCode(request.status());
        String targetCode = targetStatus.getCode();

        requireTransitionAllowed(id, currentStatus, targetStatus);

        String reason = normalizeReason(request.reason());
        if (FormulaWorkflow.requiresReason(targetCode) && reason == null) {
            log.warn("Transition to {} requires a reason for formula {}", targetCode, id);
            throw new BusinessRuleException("exception.formula.status.reason.required", targetStatus.getLabel());
        }

        if (FormulaWorkflow.VALIDATED_ACTIVE.equals(targetCode)) {
            archivePreviouslyActiveSibling(entity);
        }

        entity.setStatus(targetStatus);
        Formula updated = repository.save(entity);
        auditService.recordStatusChanged(updated, currentStatus, targetStatus, reason);

        log.info("Formula {} moved from {} to {}", id, currentStatus.getCode(), targetCode);
        return FormulaMapper.toResponse(updated);
    }

    /**
     * Reopens a locked composition and returns the formula to Development (§4.4).
     *
     * <p>
     * The reason is mandatory and is recorded on both the {@code COMPOSITION_UNLOCKED} entry and the status change it
     * causes, so the History tab explains the reopening from either row. Unlocking a formula whose composition is not
     * locked is refused: there is nothing to unlock, and silently accepting it would let this endpoint become a second,
     * unguarded route back to Development from any status.
     *
     * @param id the formula id
     * @param request the mandatory reason
     * @return the updated formula
     * @throws ResourceNotFoundException if the formula or the {@code DEVELOPMENT} status does not exist
     * @throws BusinessRuleException if the composition is not currently locked
     */
    public FormulaResponse unlockComposition(UUID id, UnlockFormulaCompositionRequest request) {
        log.info("Unlocking composition of formula {}", id);

        Formula entity = getEntityById(id);
        FormulaStatus currentStatus = entity.getStatus();

        if (!isCompositionLocked(entity)) {
            log.warn("Formula {} is in status {} which does not lock the composition", id, currentStatus.getCode());
            throw new BusinessRuleException("exception.formula.composition.not.locked", currentStatus.getLabel());
        }

        String reason = normalizeReason(request.reason());
        FormulaStatus development = resolveStatusByCode(FormulaWorkflow.DEVELOPMENT);

        entity.setStatus(development);
        Formula updated = repository.save(entity);

        auditService.recordCompositionUnlocked(updated, reason);
        auditService.recordStatusChanged(updated, currentStatus, development, reason);

        log.info("Formula {} unlocked and returned to {}", id, FormulaWorkflow.DEVELOPMENT);
        return FormulaMapper.toResponse(updated);
    }

    /**
     * Loads a formula entity by id for use by collaborating services.
     *
     * @param id the formula id
     * @return the formula entity
     * @throws ResourceNotFoundException if no formula has that id
     */
    Formula getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Formula not found with ID: {}", id);
            return new ResourceNotFoundException("exception.formula.not.found.by.id", id);
        });
    }

    /**
     * Archives the Variant's currently active formula so the newcomer can take its place (§4.1, §4.2).
     *
     * <p>
     * The archive is attributed to {@code System} because the user acted on a different formula (§6.3).
     *
     * @param newlyActive the formula being activated
     */
    private void archivePreviouslyActiveSibling(Formula newlyActive) {
        Optional<Formula> incumbent = repository.findFirstByVariant_IdAndStatus_CodeAndIdNot(
                newlyActive.getVariant().getId(), FormulaWorkflow.VALIDATED_ACTIVE, newlyActive.getId());

        if (incumbent.isEmpty()) {
            return;
        }

        Formula previous = incumbent.get();
        FormulaStatus previousStatus = previous.getStatus();
        FormulaStatus archived = resolveStatusByCode(FormulaWorkflow.ARCHIVED);

        previous.setStatus(archived);
        Formula saved = repository.save(previous);
        auditService.recordSystemStatusChanged(saved, previousStatus, archived,
                autoArchiveDetail(newlyActive.getCode()));

        log.info("Formula {} auto-archived because {} became {}", previous.getId(), newlyActive.getCode(),
                FormulaWorkflow.VALIDATED_ACTIVE);
    }

    /**
     * Refuses a status move that {@link FormulaWorkflow#checkTransition(FormulaStatus, FormulaStatus)} does not permit,
     * with a message that tells the user what to do about it.
     *
     * @param id the formula id, for logging
     * @param current the formula's current status
     * @param target the requested status
     * @throws BusinessRuleException if the target is inactive, already held, or would unlock a locked composition
     */
    private void requireTransitionAllowed(UUID id, FormulaStatus current, FormulaStatus target) {
        FormulaWorkflow.TransitionCheck check = FormulaWorkflow.checkTransition(current, target);
        if (check == FormulaWorkflow.TransitionCheck.ALLOWED) {
            return;
        }

        log.warn("Transition {} -> {} refused for formula {}: {}", current.getCode(), target.getCode(), id, check);
        switch (check) {
            case TARGET_INACTIVE ->
                throw new BusinessRuleException("exception.reference.data.inactive", target.getLabel());
            case COMPOSITION_LOCKED ->
                throw new BusinessRuleException("exception.formula.status.unlock.required", target.getLabel());
            // SAME_STATUS, and any refusal added later, fails closed with the generic message.
            default -> throw new BusinessRuleException("exception.formula.status.transition.not.allowed",
                    current.getLabel(), target.getLabel());
        }
    }

    private void applyCodeChange(Formula entity, Optional<String> requested, UUID id) {
        requested.ifPresent(code -> {
            if (code.equals(entity.getCode())) {
                return;
            }
            if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
                log.warn("Formula with code already exists: {}", code);
                throw new DuplicateResourceException("exception.formula.code.already.exists", code);
            }
            String previous = entity.getCode();
            entity.setCode(code);
            auditService.recordAttributeModified(entity, ATTRIBUTE_CODE, previous, code);
        });
    }

    private void applySimpleChange(Formula entity, String attribute, Optional<String> requested, String currentValue,
            java.util.function.Consumer<String> setter) {
        requested.ifPresent(value -> {
            if (value.equals(currentValue)) {
                return;
            }
            setter.accept(value);
            auditService.recordAttributeModified(entity, attribute, currentValue, value);
        });
    }

    private void applySiteChange(Formula entity, Optional<UUID> requested) {
        requested.ifPresent(siteId -> {
            if (siteId.equals(entity.getSite().getId())) {
                return;
            }
            if (isCompositionLocked(entity)) {
                log.warn("Refusing industrial site change on locked formula {} (status {})", entity.getId(),
                        entity.getStatus().getCode());
                throw new ResourceInUseException("exception.formula.site.locked", entity.getStatus().getLabel());
            }
            Site previous = entity.getSite();
            Site site = resolveSite(siteId);
            entity.setSite(site);
            auditService.recordAttributeModified(entity, ATTRIBUTE_INDUSTRIAL_SITE_ID, previous.getName(),
                    site.getName());
        });
    }

    private void applyFormulatorChange(Formula entity, Optional<UUID> requested) {
        requested.ifPresent(formulatorId -> {
            if (formulatorId.equals(entity.getFormulator().getId())) {
                return;
            }
            TeamMember previous = entity.getFormulator();
            TeamMember formulator = resolveFormulator(formulatorId);
            entity.setFormulator(formulator);
            auditService.recordAttributeModified(entity, ATTRIBUTE_FORMULATOR_ID, previous.getDisplayName(),
                    formulator.getDisplayName());
        });
    }

    /**
     * Flips the pre-mix flag, and makes the formula's lines follow it (§4.5, MP-691 rule S7).
     *
     * <p>
     * Nothing about HOW a formula is marked as a pre-mix changes: the flag, the daughter guard and the audit entry are
     * exactly as MP-612 wrote them. What is added acts only on the lines' exclusion LEVEL, which names a position in a
     * nesting relation and therefore means nothing on a formula that is not a pre-mix:
     *
     * <ul>
     * <li>{@code TRUE -> FALSE} clears every line's level in this same transaction, keeping the "Not included" flag
     * itself - the lab still weighs the ingredient, there is simply no longer a level to choose;</li>
     * <li>{@code FALSE -> TRUE} is REFUSED while a line is ticked with no level, because that pair is legal before the
     * flip and incomplete after it and the formulator is never asked - the box is already ticked. Writing a default
     * would answer a mandatory question (what AC11 forbids) and unticking would drop what the lab weighs.</li>
     * </ul>
     */
    private void applyPremixChange(Formula entity, Optional<Boolean> requested) {
        requested.ifPresent(isPremix -> {
            if (isPremix.equals(entity.getIsPremix())) {
                return;
            }
            if (Boolean.FALSE.equals(isPremix)) {
                refuseIfConsumedByDaughters(entity);
            } else {
                compositionService.requireEveryNotIncludedLineHasLevel(entity.getId());
            }
            Boolean previous = entity.getIsPremix();
            entity.setIsPremix(isPremix);
            if (Boolean.FALSE.equals(isPremix)) {
                compositionService.clearNotIncludedLevels(entity.getId());
            }
            auditService.recordAttributeModified(entity, ATTRIBUTE_IS_PREMIX, booleanDisplay(previous),
                    booleanDisplay(isPremix));
        });
    }

    /**
     * Refuses to turn the pre-mix flag off while daughter formulas still consume this one (§4.5), naming the affected
     * formulas so the user can act on them rather than being told only that it failed.
     *
     * @param entity the formula whose pre-mix flag would be cleared
     * @throws ResourceInUseException if any daughter formula consumes it
     */
    private void refuseIfConsumedByDaughters(Formula entity) {
        List<String> daughterCodes = premixUseRepository.findByPremixFormula_Id(entity.getId()).stream()
                .map(use -> use.getFormula().getCode()).sorted().toList();

        if (daughterCodes.isEmpty()) {
            return;
        }

        log.warn("Refusing to clear pre-mix flag on formula {}: still used by {}", entity.getId(), daughterCodes);
        throw new ResourceInUseException("exception.formula.premix.in.use", daughterCodes.size(),
                String.join(", ", daughterCodes));
    }

    /**
     * Whether the formula's composition is currently locked, read from the status reference row (§4.4). The lock is
     * never inferred from a status code, so a custom status added by an admin declares its own behaviour.
     *
     * @param entity the formula
     * @return true if the composition is locked
     */
    private boolean isCompositionLocked(Formula entity) {
        return Boolean.TRUE.equals(entity.getStatus().getLocksComposition());
    }

    /**
     * Resolves the source formula for a duplication, enforcing that the creation source and {@code sourceFormulaId}
     * agree (§3.2).
     *
     * @param request the create request
     * @return the source formula, or {@code null} for a blank creation
     * @throws BusinessRuleException if a duplicate mode carries no source, or a blank creation carries one
     * @throws ResourceNotFoundException if the named source formula does not exist
     */
    private Formula resolveCreationSource(CreateFormulaRequest request) {
        boolean duplicating = request.source().isDuplication();
        UUID sourceId = request.sourceFormulaId();

        if (duplicating && sourceId == null) {
            log.warn("Creation source {} requires a source formula", request.source());
            throw new BusinessRuleException("exception.formula.source.formula.required", request.source().name());
        }
        if (!duplicating && sourceId != null) {
            log.warn("Creation source {} must not carry a source formula", request.source());
            throw new BusinessRuleException("exception.formula.source.formula.unexpected", request.source().name());
        }
        if (!duplicating) {
            return null;
        }

        return repository.findById(sourceId).orElseThrow(() -> {
            log.warn("Source formula not found with ID: {}", sourceId);
            return new ResourceNotFoundException("exception.formula.not.found.by.id", sourceId);
        });
    }

    private String creationDetail(Formula source) {
        return source == null ? "Blank formula" : "Duplicated from " + source.getCode();
    }

    private String autoArchiveDetail(String activatedCode) {
        return "Automatically archived - " + activatedCode + " became Validated - Active";
    }

    private String booleanDisplay(Boolean value) {
        return Boolean.TRUE.equals(value) ? DISPLAY_YES : DISPLAY_NO;
    }

    /**
     * Normalizes a submitted reason to either meaningful text or {@code null}, so a whitespace-only reason is treated
     * as no reason at all rather than satisfying a mandatory-reason rule.
     *
     * @param reason the submitted reason, possibly {@code null} or blank
     * @return the trimmed reason, or {@code null} when none was given
     */
    private String normalizeReason(String reason) {
        return reason == null || reason.isBlank() ? null : reason.trim();
    }

    private void requireExists(UUID id) {
        if (!repository.existsById(id)) {
            log.warn("Formula not found with ID: {}", id);
            throw new ResourceNotFoundException("exception.formula.not.found.by.id", id);
        }
    }

    private Variant resolveVariant(UUID variantId) {
        return variantRepository.findById(variantId).orElseThrow(() -> {
            log.warn("Variant not found with ID: {}", variantId);
            return new ResourceNotFoundException("exception.variant.not.found.by.id", variantId);
        });
    }

    private Site resolveSite(UUID siteId) {
        return siteRepository.findById(siteId).orElseThrow(() -> {
            log.warn("Site not found with ID: {}", siteId);
            return new ResourceNotFoundException("exception.site.not.found.by.id", siteId);
        });
    }

    private TeamMember resolveFormulator(UUID formulatorId) {
        return teamMemberRepository.findById(formulatorId).orElseThrow(() -> {
            log.warn("Team member not found with ID: {}", formulatorId);
            return new ResourceNotFoundException("exception.team.member.not.found.by.id", formulatorId);
        });
    }

    private FormulaStatus resolveStatusByCode(String code) {
        return statusRepository.findByCode(code).orElseThrow(() -> {
            log.warn("Formula status not found with code: {}", code);
            return new ResourceNotFoundException("exception.formula.status.not.found.by.code", code);
        });
    }

    /**
     * Saves the formula, translating a database unique-constraint violation into a precise
     * {@link DuplicateResourceException} rather than letting the raw {@link DataIntegrityViolationException} surface as
     * an opaque 500. This is the backstop for the check-then-act race between the code pre-check and this save, which
     * is not executed under a lock.
     *
     * @param entity the formula to save
     * @return the saved formula
     * @throws DuplicateResourceException if the database rejects the write as a duplicate
     */
    private Formula saveOrTranslateConflict(Formula entity) {
        try {
            return repository.save(entity);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Formula save rejected by database constraint for code '{}'", entity.getCode());
            throw new DuplicateResourceException("exception.formula.code.already.exists", ex, entity.getCode());
        }
    }
}
