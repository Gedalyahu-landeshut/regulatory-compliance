package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupMember;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.JoinMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateMultisourcingGroupIdentityRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.MultisourcingGroupMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AllergenCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionSubstancePercentageRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupMemberCountRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupMemberRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupSpecification;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service owning Multisourcing groups and their membership (MP-701).
 *
 * <p>
 * A Multisourcing group holds raw materials that are genuinely interchangeable: their ACTIVE INCI compositions carry
 * the same substances at the same percentages, ingredients and allergens taken together, in any order. A raw material
 * belongs to <strong>at most one</strong> group. A group's identity is that shared composition, written once at
 * creation and never recomputed. A group survives losing all of its members — it becomes inactive and is <strong>never
 * deleted</strong>.
 *
 * <p>
 * One service owns the group, its membership and its identity, because nothing else does: folding these rules into
 * {@code RawMaterialService} would mix two aggregates, and a group is shared by several materials.
 *
 * <p>
 * <strong>No pricing repository is injected here, deliberately.</strong> That is what makes "leaving a group touches no
 * pricing data" structural rather than a promise: the leave operation can only delete one membership row and possibly
 * flip one {@code active} column, because no pricing type is reachable from this class.
 *
 * <p>
 * <strong>There is no ordering, priority or rank anywhere in this service</strong>, and none is recorded: this ticket
 * gives a group members, not a ranking.
 *
 * <p>
 * The one hole, stated rather than implied: nothing here re-validates a group's stored identity after a member's
 * composition is edited. Intercepting that is explicitly out of this ticket's scope, so after such an edit a group's
 * identity and a live member's composition can disagree and nothing in the product detects it.
 *
 * @see MultisourcingGroupSpecification
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MultisourcingGroupService {

    /**
     * The server-side cap on the candidate list.
     *
     * <p>
     * Nothing bounds how many groups can share one composition identity, and the assign dialog refetches candidates on
     * every debounced keystroke, so an unbounded array is the one shape that cannot degrade gracefully. The dialog has
     * no page controls by design, so the contract is a stated hard cap rather than a {@code Pageable} endpoint.
     */
    private static final int CANDIDATE_LIMIT = 50;

    private static final String ACTIVE_COMPOSITION_REQUIRED_KEY =
            "exception.multisourcing.group.active.composition.required";
    private static final String COMPOSITION_EMPTY_KEY = "exception.multisourcing.group.composition.empty";
    private static final String PERCENTAGE_REQUIRED_KEY = "exception.multisourcing.group.percentage.required";
    private static final String MANUFACTURER_REQUIRED_KEY = "exception.multisourcing.group.manufacturer.required";
    private static final String DUPLICATE_CODE_KEY = "exception.duplicate.multisourcing.group.code";
    private static final String ALREADY_IN_GROUP_KEY = "exception.multisourcing.group.rawmaterial.already.member";
    private static final String INCOMPATIBLE_KEY = "exception.multisourcing.group.incompatible.composition";
    private static final String INACTIVE_KEY = "exception.multisourcing.group.inactive";
    private static final String GROUP_NOT_FOUND_KEY = "exception.multisourcing.group.not.found.by.id";
    private static final String NO_GROUP_FOR_RAWMATERIAL_KEY =
            "exception.multisourcing.group.not.found.for.rawmaterial";
    private static final String RAWMATERIAL_NOT_FOUND_KEY = "exception.raw.material.not.found.by.id";
    private static final String CODE_REQUIRED_KEY = "validation.multisourcing.group.code.required";

    private final MultisourcingGroupRepository groupRepository;
    private final MultisourcingGroupMemberRepository memberRepository;
    private final MultisourcingGroupCompositionRepository identityRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialCompositionRepository compositionRepository;
    private final IngredientCompositionRepository ingredientCompositionRepository;
    private final AllergenCompositionRepository allergenCompositionRepository;
    private final RawmaterialManufacturerRepository manufacturerRepository;

    /**
     * The group a raw material belongs to.
     *
     * @param rawMaterialId the raw material ID
     * @return the group, with its member count read at response time
     * @throws ResourceNotFoundException if the material belongs to no group. The client reads that as "not in a group
     * yet", which is why it is a plain 404 and not a refusal
     */
    @Transactional(readOnly = true)
    public MultisourcingGroupResponse getGroupForRawMaterial(UUID rawMaterialId) {
        log.debug("Reading the Multisourcing group of raw material {}", rawMaterialId);

        MultisourcingGroupMember membership = memberRepository.findByRawmaterialId(rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException(NO_GROUP_FOR_RAWMATERIAL_KEY, rawMaterialId));

        MultisourcingGroup group = membership.getMultisourcingGroup();
        return MultisourcingGroupMapper.toResponse(group, memberRepository.countByGroupId(group.getId()));
    }

    /**
     * The groups a raw material may join: identity-equal, active, and not already holding it.
     *
     * <p>
     * At most {@value #CANDIDATE_LIMIT} rows, ordered by Group Code ascending case-insensitively. An incompatible group
     * is <strong>absent</strong> from the result, never flagged.
     *
     * <p>
     * A composition that cannot support a group yields an <strong>empty list, never an error</strong>: the client has
     * already disabled the action and says why itself. The manufacturer precondition is deliberately not applied here
     * either — a material with no manufacturer may look at candidates, it just cannot join one.
     *
     * <p>
     * Two queries, whatever the row count: the candidates, then their member counts in one grouped read.
     *
     * @param rawMaterialId the raw material looking for a group
     * @param search optional case-insensitive substring matched against group code and name (not the comment), applied
     * over the whole candidate set before the cap
     * @return the joinable groups, at most {@value #CANDIDATE_LIMIT} of them
     * @throws ResourceNotFoundException if no raw material has the given ID
     */
    @Transactional(readOnly = true)
    public List<MultisourcingGroupSummaryResponse> listCompatibleGroups(UUID rawMaterialId, String search) {
        requireRawMaterial(rawMaterialId);

        Map<UUID, BigDecimal> probe = groupableIdentityOrEmpty(rawMaterialId);
        if (probe.isEmpty()) {
            log.debug("Raw material {} has no groupable ACTIVE composition; the candidate list is empty",
                    rawMaterialId);
            return List.of();
        }

        List<MultisourcingGroup> candidates = groupRepository.findBy(
                MultisourcingGroupSpecification.identityEqualTo(probe, rawMaterialId,
                        MultisourcingGroupMapper.normalizeOptionalText(search)),
                query -> query.sortBy(Sort.by(Sort.Order.asc("code").ignoreCase())).limit(CANDIDATE_LIMIT).all());

        Map<UUID, Long> memberCounts = memberCountsByGroupId(candidates);
        return candidates.stream().map(group -> MultisourcingGroupMapper.toSummaryResponse(group,
                memberCounts.getOrDefault(group.getId(), 0L))).toList();
    }

    /**
     * One page of the All groups catalog: every group, active and inactive, with members or none.
     *
     * <p>
     * This is not the candidate list and applies no compatibility, activity or membership filter. The order is Group
     * Code ascending case-insensitively and is pinned in the query, not taken from the caller's {@code Sort} — it is
     * part of the client contract, and an unspecified order would let a row appear on two pages and another on none.
     *
     * <p>
     * An out-of-range page answers empty content with the real totals, which is what a Spring {@code Pageable} does.
     *
     * @param search optional case-insensitive substring matched against group code, name and comment, applied to the
     * whole catalog before the page is cut
     * @param pageable the page to read; only its page number and size are used
     * @return one page of groups, each carrying its member count
     */
    @Transactional(readOnly = true)
    public Page<MultisourcingGroupResponse> listGroups(String search, Pageable pageable) {
        log.debug("Reading the Multisourcing group catalog - search: {} page: {}", search, pageable);

        Pageable pinnedOrder = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        return groupRepository.findCatalogPage(MultisourcingGroupMapper.normalizeOptionalText(search), pinnedOrder)
                .map(MultisourcingGroupMapper::toResponse);
    }

    /**
     * Creates a group with the given raw material as its first member.
     *
     * <p>
     * The group row, the member row and the identity rows are written in <strong>one</strong> transaction, so a refused
     * request creates nothing and a group never exists without the composition that defines it.
     *
     * <p>
     * The refusals are evaluated in the order the user should hear about them: a groupable composition, a manufacturer,
     * not already grouped, then a free Group Code.
     *
     * @param request the create request
     * @return the created group, with a member count of one
     * @throws ResourceNotFoundException if {@code rawMaterialId} names no raw material
     * @throws BusinessRuleException if the material has no groupable ACTIVE composition, or no manufacturer
     * @throws DuplicateResourceException if the material already belongs to a group, or the Group Code is taken
     * @throws ValidationException if the Group Code holds nothing but Unicode spaces
     */
    public MultisourcingGroupResponse createGroup(CreateMultisourcingGroupRequest request) {
        UUID rawMaterialId = request.rawMaterialId();
        log.info("Creating a Multisourcing group for raw material {}", rawMaterialId);

        requireRawMaterial(rawMaterialId);
        Map<UUID, BigDecimal> identity = requireGroupableIdentity(rawMaterialId);
        requireManufacturer(rawMaterialId);
        requireNotAlreadyGrouped(rawMaterialId);

        String code = requireNormalizedCode(request.code());
        if (groupRepository.existsByCodeIgnoreCase(code)) {
            log.warn("Multisourcing group code '{}' is already taken", code);
            throw new DuplicateResourceException(DUPLICATE_CODE_KEY, code);
        }

        MultisourcingGroup group = saveOrTranslateConflict(MultisourcingGroupMapper.toEntity(request));
        saveMemberOrTranslateConflict(group, rawMaterialId);
        identityRepository.saveAll(identity.entrySet().stream().map(pair -> MultisourcingGroupComposition.builder()
                .groupId(group.getId()).substanceId(pair.getKey()).percentage(pair.getValue()).build()).toList());

        log.info("Multisourcing group {} created with {} identity row(s)", group.getCode(), identity.size());
        return MultisourcingGroupMapper.toResponse(group, 1L);
    }

    /**
     * Adds a raw material to an existing group.
     *
     * <p>
     * The identity rule is re-checked here for the single target, because the candidate list is a read and can go
     * stale. An <strong>inactive</strong> target is refused: a group that lost its last member is kept rather than
     * deleted, so without that check a retired group would be rejoinable under its historical Group Code by anyone who
     * still holds its id.
     *
     * <p>
     * The target group is read under a <strong>pessimistic write lock</strong>, before the {@code active} check and
     * before the member row is inserted, so this join and a concurrent leave on the same group cannot interleave: see
     * {@link MultisourcingGroupRepository#findByIdForUpdate(UUID)} for the two interleavings that would otherwise be
     * reachable. The locking read is also the <em>only</em> read of the group here — reading it unlocked first and
     * re-reading it under the lock would return the first, stale instance from the persistence context and defeat the
     * lock.
     *
     * @param rawMaterialId the raw material joining
     * @param request the target group
     * @return the joined group, with its member count after the join
     * @throws ResourceNotFoundException if the raw material or the group does not exist
     * @throws BusinessRuleException if the composition is not groupable, there is no manufacturer, the group is
     * inactive, or the compositions are not identical
     * @throws DuplicateResourceException if the material already belongs to a group
     */
    public MultisourcingGroupResponse joinGroup(UUID rawMaterialId, JoinMultisourcingGroupRequest request) {
        log.info("Adding raw material {} to Multisourcing group {}", rawMaterialId, request.groupId());

        requireRawMaterial(rawMaterialId);
        Map<UUID, BigDecimal> probe = requireGroupableIdentity(rawMaterialId);
        requireManufacturer(rawMaterialId);
        requireNotAlreadyGrouped(rawMaterialId);

        MultisourcingGroup group = groupRepository.findByIdForUpdate(request.groupId())
                .orElseThrow(() -> new ResourceNotFoundException(GROUP_NOT_FOUND_KEY, request.groupId()));
        if (!Boolean.TRUE.equals(group.getActive())) {
            log.warn("Multisourcing group {} is inactive and cannot be joined", group.getCode());
            throw new BusinessRuleException(INACTIVE_KEY, group.getCode());
        }
        requireIdentityEqual(group, probe);

        saveMemberOrTranslateConflict(group, rawMaterialId);

        log.info("Raw material {} joined Multisourcing group {}", rawMaterialId, group.getCode());
        return MultisourcingGroupMapper.toResponse(group, memberRepository.countByGroupId(group.getId()));
    }

    /**
     * Removes a raw material from its group, deactivating a group that drops to zero members.
     *
     * <p>
     * <strong>Idempotent:</strong> a material that belongs to no group is a success, not a 404 — the caller asked for a
     * state that already holds, which is the outcome rather than a missing resource. The confirmation dialog retries on
     * a client-side failure and a second tab will send a leave for a membership another tab has already removed, so
     * this path is reached in normal use. 404 is reserved for a {@code rawMaterialId} naming no raw material at all.
     *
     * <p>
     * No pricing data is touched, structurally: see this class's note on its dependencies.
     *
     * @param rawMaterialId the raw material leaving its group
     * @throws ResourceNotFoundException if no raw material has the given ID
     */
    public void leaveGroup(UUID rawMaterialId) {
        requireRawMaterial(rawMaterialId);
        removeMembership(rawMaterialId);
    }

    /**
     * Removes a raw material's membership and deactivates an emptied group, without checking that the raw material
     * exists.
     *
     * <p>
     * This is the step {@code RawMaterialService.delete} runs before deleting a raw material, and it is public for that
     * reason: {@code fk_multisourcing_group_member_rawmaterial} is {@code ON DELETE RESTRICT}, so the delete aborts
     * unless the member row goes first — and routing it through this one method is what keeps a single owner of the "a
     * group that loses its last member becomes inactive" rule. A cascade would have emptied the group with no service
     * code running, leaving an active group with zero members.
     *
     * <p>
     * The group row is taken under a <strong>pessimistic write lock</strong> as soon as it is known and before the
     * member row is deleted, so the delete, the {@code COUNT} and the {@code active} decision are one atomic step
     * against any concurrent leave or join on the same group. Without it two simultaneous leaves each see the other's
     * uncommitted sibling and neither deactivates — see {@link MultisourcingGroupRepository#findByIdForUpdate(UUID)}.
     *
     * @param rawMaterialId the raw material whose membership is removed; a no-op when it has none
     */
    public void removeMembership(UUID rawMaterialId) {
        Optional<MultisourcingGroupMember> membership = memberRepository.findByRawmaterialId(rawMaterialId);
        if (membership.isEmpty()) {
            log.debug("Raw material {} belongs to no Multisourcing group; nothing to remove", rawMaterialId);
            return;
        }

        UUID groupId = membership.get().getGroupId();
        Optional<MultisourcingGroup> locked = groupRepository.findByIdForUpdate(groupId);

        memberRepository.delete(membership.get());
        // Explicit, so the count below is taken after the delete rather than relying on an automatic flush.
        memberRepository.flush();
        log.info("Raw material {} removed from Multisourcing group {}", rawMaterialId, groupId);

        if (memberRepository.countByGroupId(groupId) == 0) {
            locked.ifPresent(group -> {
                group.setActive(false);
                groupRepository.save(group);
                log.info("Multisourcing group {} deactivated: its last member left", group.getCode());
            });
        }
    }

    /**
     * Edits a group's identity: Group Code, Group Name and Comment, and nothing else.
     *
     * <p>
     * The group's composition identity rows, its member list and its {@code active} flag are untouched, so this is safe
     * to offer from a catalog that lists retired groups: relabelling a group moves nobody, revives nothing, and changes
     * who may join it not at all.
     *
     * <p>
     * A Group Code held by <strong>another</strong> group — active or inactive, in any letter case — is refused with
     * the same message key the create path uses, so the field error reads identically on both surfaces. The edited
     * group is excluded from the comparison.
     *
     * @param groupId the group to edit
     * @param request the new code, name and comment; name and comment are replacement-semantics and a null clears them
     * @return the edited group
     * @throws ResourceNotFoundException if no group has the given ID
     * @throws DuplicateResourceException if another group already holds the Group Code
     * @throws ValidationException if the Group Code holds nothing but Unicode spaces
     */
    public MultisourcingGroupResponse updateIdentity(UUID groupId, UpdateMultisourcingGroupIdentityRequest request) {
        log.info("Editing the identity of Multisourcing group {}", groupId);

        MultisourcingGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException(GROUP_NOT_FOUND_KEY, groupId));

        String code = requireNormalizedCode(request.code());
        if (groupRepository.existsByCodeIgnoreCaseAndIdNot(code, groupId)) {
            log.warn("Multisourcing group code '{}' is already held by another group", code);
            throw new DuplicateResourceException(DUPLICATE_CODE_KEY, code);
        }

        MultisourcingGroupMapper.updateEntity(group, request);
        MultisourcingGroup saved = saveOrTranslateConflict(group);

        return MultisourcingGroupMapper.toResponse(saved, memberRepository.countByGroupId(groupId));
    }

    /**
     * Derives the composition identity a group would be created on, refusing a composition that cannot support one.
     *
     * <p>
     * This is the single derivation, used by create as the writer of the identity rows and by join as the probe. The
     * source is the raw material's ACTIVE composition: its ingredient and allergen entries merged, one entry per
     * substance, percentages <strong>summed</strong> per substance. The comparison is on the substance
     * <strong>id</strong> and never on a substance name.
     *
     * <p>
     * Three composition states are refused, all of which the client models as one rule:
     * <ul>
     * <li>no ACTIVE composition — there is nothing to decide interchangeability on;</li>
     * <li>an ACTIVE composition holding no substance — it would mint an identity that matches nothing, so the group
     * could never be joined while permanently occupying a unique Group Code;</li>
     * <li>any entry with no percentage recorded — {@code percentage_used} is nullable, and a blank percentage is not
     * 0%. A SQL {@code SUM} would ignore the null and record a complete identity over an incomplete composition, which
     * is why completeness is asserted here, in front of the aggregation, rather than left to
     * {@code percentage NOT NULL}.</li>
     * </ul>
     *
     * @param rawMaterialId the raw material
     * @return the percentage by substance id; never empty
     * @throws BusinessRuleException if the composition cannot support a group
     */
    private Map<UUID, BigDecimal> requireGroupableIdentity(UUID rawMaterialId) {
        RawMaterialComposition composition = compositionRepository
                .findByRawMaterialIdAndStatus(rawMaterialId, CompositionStatus.ACTIVE).orElseThrow(() -> {
                    log.warn("Raw material {} has no ACTIVE composition", rawMaterialId);
                    return new BusinessRuleException(ACTIVE_COMPOSITION_REQUIRED_KEY, rawMaterialId);
                });

        List<CompositionSubstancePercentageRow> entries = compositionEntries(composition.getId());
        if (entries.isEmpty()) {
            log.warn("The ACTIVE composition of raw material {} holds no substance", rawMaterialId);
            throw new BusinessRuleException(COMPOSITION_EMPTY_KEY, rawMaterialId);
        }

        Optional<CompositionSubstancePercentageRow> blank =
                entries.stream().filter(entry -> entry.percentageUsed() == null).findFirst();
        if (blank.isPresent()) {
            UUID substanceId = blank.get().substanceId();
            log.warn("The ACTIVE composition of raw material {} records no percentage for substance {}", rawMaterialId,
                    substanceId);
            throw new BusinessRuleException(PERCENTAGE_REQUIRED_KEY, rawMaterialId, substanceId);
        }

        return sumBySubstance(entries);
    }

    /**
     * The same derivation as {@link #requireGroupableIdentity(UUID)}, answering an empty map instead of refusing.
     *
     * <p>
     * Used by the candidate read, where a composition the server does not consider groupable must produce an empty
     * candidate list and never an error. An empty probe matches no group, so the two agree.
     *
     * @param rawMaterialId the raw material
     * @return the percentage by substance id, or an empty map when the composition cannot support a group
     */
    private Map<UUID, BigDecimal> groupableIdentityOrEmpty(UUID rawMaterialId) {
        return compositionRepository.findByRawMaterialIdAndStatus(rawMaterialId, CompositionStatus.ACTIVE)
                .map(composition -> compositionEntries(composition.getId())).filter(entries -> !entries.isEmpty())
                .filter(entries -> entries.stream().allMatch(entry -> entry.percentageUsed() != null))
                .map(MultisourcingGroupService::sumBySubstance).orElseGet(Map::of);
    }

    /**
     * Refuses a group whose stored identity is not exactly the probe.
     *
     * <p>
     * The percentages are compared with {@link BigDecimal#compareTo} and never with {@code equals}, which compares
     * scale too and would report {@code 1.0} and {@code 1.00} — the same quantity at two scales — as different.
     *
     * @param group the target group
     * @param probe the joining material's identity
     * @throws BusinessRuleException if the two identities differ by a substance or by a percentage
     */
    private void requireIdentityEqual(MultisourcingGroup group, Map<UUID, BigDecimal> probe) {
        List<MultisourcingGroupComposition> stored = identityRepository.findByGroupId(group.getId());

        boolean identical = stored.size() == probe.size() && stored.stream().allMatch(row -> {
            BigDecimal expected = probe.get(row.getSubstanceId());
            return expected != null && expected.compareTo(row.getPercentage()) == 0;
        });

        if (!identical) {
            log.warn("Multisourcing group {} is not compatible with the joining composition", group.getCode());
            throw new BusinessRuleException(INCOMPATIBLE_KEY, group.getCode());
        }
    }

    /**
     * The ingredient and allergen entries of one composition, merged into one list. The merge is the rule: ingredients
     * and allergens are taken together, so a group whose identity drops one allergen is a different group.
     */
    private List<CompositionSubstancePercentageRow> compositionEntries(UUID compositionId) {
        List<CompositionSubstancePercentageRow> entries =
                new ArrayList<>(ingredientCompositionRepository.findSubstancePercentagesByCompositionId(compositionId));
        entries.addAll(allergenCompositionRepository.findSubstancePercentagesByCompositionId(compositionId));
        return entries;
    }

    /**
     * One entry per substance, percentages summed — which is what makes a substance appearing in both the ingredient
     * and the allergen list a single identity row, matching the one-row-per-substance grain the identity table
     * enforces.
     */
    private static Map<UUID, BigDecimal> sumBySubstance(List<CompositionSubstancePercentageRow> entries) {
        Map<UUID, BigDecimal> identity = new LinkedHashMap<>();
        entries.forEach(entry -> identity.merge(entry.substanceId(), entry.percentageUsed(), BigDecimal::add));
        return identity;
    }

    /**
     * Member counts for a set of groups, read in one grouped query rather than one count per row.
     */
    private Map<UUID, Long> memberCountsByGroupId(List<MultisourcingGroup> groups) {
        if (groups.isEmpty()) {
            return Map.of();
        }
        List<UUID> groupIds = groups.stream().map(MultisourcingGroup::getId).toList();
        return memberRepository.countMembersByGroupIdIn(groupIds).stream().collect(Collectors
                .toMap(MultisourcingGroupMemberCountRow::groupId, MultisourcingGroupMemberCountRow::memberCount));
    }

    private void requireRawMaterial(UUID rawMaterialId) {
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            log.warn("Raw material not found: {}", rawMaterialId);
            throw new ResourceNotFoundException(RAWMATERIAL_NOT_FOUND_KEY, rawMaterialId);
        }
    }

    /**
     * AC5: the precondition is the <strong>existence of the manufacturer assignment row</strong>, never a manufacturer
     * display name — the raw-material mapper nulls the company name while the id stays populated, so keying on a name
     * would refuse a material that does have a manufacturer. No flag is stored anywhere.
     */
    private void requireManufacturer(UUID rawMaterialId) {
        if (!manufacturerRepository.existsByRawmaterialId(rawMaterialId)) {
            log.warn("Raw material {} has no manufacturer recorded", rawMaterialId);
            throw new BusinessRuleException(MANUFACTURER_REQUIRED_KEY, rawMaterialId);
        }
    }

    private void requireNotAlreadyGrouped(UUID rawMaterialId) {
        memberRepository.findByRawmaterialId(rawMaterialId).ifPresent(membership -> {
            String code = membership.getMultisourcingGroup().getCode();
            log.warn("Raw material {} already belongs to Multisourcing group {}", rawMaterialId, code);
            throw new DuplicateResourceException(ALREADY_IN_GROUP_KEY, code);
        });
    }

    /**
     * Normalises the Group Code and refuses one that holds nothing but Unicode spaces.
     *
     * <p>
     * {@code @NotBlank} is defined by {@code Character.isWhitespace}, so a code consisting of a single no-break space
     * passes it while the normalisation this project applies empties it. The refusal is a 400 either way.
     */
    private static String requireNormalizedCode(String rawCode) {
        String code = MultisourcingGroupMapper.normalizeCode(rawCode);
        if (code == null) {
            throw new ValidationException(CODE_REQUIRED_KEY);
        }
        return code;
    }

    /**
     * Saves the group, translating the database's refusal of a duplicate Group Code into the same precise
     * {@link DuplicateResourceException} the pre-check raises, rather than letting the raw
     * {@link DataIntegrityViolationException} surface as an opaque 500.
     *
     * <p>
     * This is the backstop for the check-then-act race between the pre-check and this save: nothing serialises them, so
     * two concurrent creates can both pass the check and {@code uq_multisourcing_group_code_lower} is what then refuses
     * the second. Catching one specific technical exception to add business context is the documented narrow
     * translation, not a broad catch.
     *
     * @param entity the group to save
     * @return the saved group
     * @throws DuplicateResourceException if the database rejects the write as a duplicate
     */
    private MultisourcingGroup saveOrTranslateConflict(MultisourcingGroup entity) {
        try {
            return groupRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Multisourcing group save rejected by a database constraint for code '{}'", entity.getCode());
            throw new DuplicateResourceException(DUPLICATE_CODE_KEY, ex, entity.getCode());
        }
    }

    /**
     * Inserts the member row, translating the database's refusal of a second membership into the same precise
     * {@link DuplicateResourceException} the {@code requireNotAlreadyGrouped} pre-check raises.
     *
     * <p>
     * This mirrors {@link #saveOrTranslateConflict(MultisourcingGroup)} and exists for the same reason: the pre-check
     * is a check-then-act that nothing serialises, so two concurrent requests for the same raw material — two tabs, or
     * a retry after a client-side timeout — both pass it, and {@code uq_multisourcing_group_member_rawmaterial} is what
     * refuses the loser. Untranslated, that arrives as an opaque 500 carrying no message key, and a client that places
     * this refusal by key can only report an unexpected error.
     *
     * <p>
     * <strong>The flush is inside the try and is not optional.</strong> Without it the violation would be raised at
     * commit, outside this method and outside the transactional proxy, where no catch can reach it.
     *
     * @param group the group gaining a member
     * @param rawMaterialId the joining raw material
     * @throws DuplicateResourceException if the raw material already holds a membership row
     */
    private void saveMemberOrTranslateConflict(MultisourcingGroup group, UUID rawMaterialId) {
        try {
            memberRepository.saveAndFlush(
                    MultisourcingGroupMember.builder().groupId(group.getId()).rawmaterialId(rawMaterialId).build());
        } catch (DataIntegrityViolationException ex) {
            log.warn("Membership of raw material {} rejected by a database constraint; it already belongs to a group",
                    rawMaterialId);
            // The winning transaction's group is unknowable from here - the violation has already doomed this
            // transaction, so no second read is possible - and in the race this refusal actually describes (the same
            // request sent twice) it is this very group. Naming it is both the available answer and the right one.
            throw new DuplicateResourceException(ALREADY_IN_GROUP_KEY, ex, group.getCode());
        }
    }
}
