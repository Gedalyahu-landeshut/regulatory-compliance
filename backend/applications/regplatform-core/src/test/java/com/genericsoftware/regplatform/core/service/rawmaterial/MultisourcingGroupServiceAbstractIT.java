package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupMember;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.JoinMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateMultisourcingGroupIdentityRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AllergenCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupMemberRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import com.genericsoftware.regplatform.core.service.i18n.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for {@link MultisourcingGroupService}'s <strong>write</strong> paths against a real Spring context
 * and a real database (MP-701).
 *
 * <p>
 * No mocking: real beans, real repositories, real SQL. {@code @Transactional} rolls each test back.
 *
 * <p>
 * The repository-level IT covers the reads; this class exists because nothing executed covered a write. Create, join,
 * leave and the identity edit were verified only against mocks, so none of the following was being checked by anything
 * that runs:
 * <ul>
 * <li>the group row, the member row and the identity rows landing in <strong>one</strong> transaction;</li>
 * <li>the {@code flush()}-then-{@code COUNT} ordering the AC8 deactivation depends on;</li>
 * <li>the {@code NUMERIC(10,6)} round trip of a percentage summed across the ingredient and the allergen list;</li>
 * <li>the {@code SELECT … FOR UPDATE} read that serialises membership against the {@code active} flag — real SQL that a
 * mock cannot execute and a wrong JPQL would hide.</li>
 * </ul>
 *
 * <p>
 * <strong>On concurrency.</strong> The lock exists for interleavings that only two simultaneous transactions can
 * produce, and a genuinely concurrent test is not attempted here: a second transaction cannot be driven from inside a
 * {@code @Transactional} test method without either suspending the test transaction (at which point the fixture is
 * invisible to it) or sleeping, and a sleeping test is a flaky test. What is asserted instead is everything that can be
 * asserted deterministically — that the locking read is real and executes, and that the end-state invariants the lock
 * protects hold when the same operations are driven in sequence: a group is never left active with zero members, and
 * never left inactive while a member lives.
 *
 * <p>
 * These tests assert <em>service</em> rules, never database {@code CHECK} constraints or expression indexes: both test
 * profiles set {@code flyway.enabled: false} and build the schema from the entity mappings, so V035's constraints exist
 * in no test database here.
 *
 * <p>
 * Concrete implementations:
 * <ul>
 * <li>{@code MultisourcingGroupServiceH2IT} — H2 in-memory database</li>
 * <li>{@code MultisourcingGroupServicePostgresIT} — PostgreSQL TestContainer</li>
 * </ul>
 *
 * @see MultisourcingGroupService
 * @since 1.0
 */
@DisplayName("MultisourcingGroup Service Integration Tests")
@Transactional
public abstract class MultisourcingGroupServiceAbstractIT {

    private static final AtomicInteger UNIQUE_SUFFIX = new AtomicInteger();

    /** The ingredient percentage both probe materials carry for substance A. */
    private static final String INGREDIENT_PERCENTAGE = "99.400000";

    /** The ingredient percentage both probe materials carry for substance B. */
    private static final String INGREDIENT_B_PERCENTAGE = "0.300000";

    /** The allergen percentage both probe materials carry for substance B; it sums with the line above. */
    private static final String ALLERGEN_B_PERCENTAGE = "0.200000";

    /** Substance B's percentage in the group identity: the two lines above, summed. */
    private static final String SUMMED_B_PERCENTAGE = "0.5";

    /**
     * Every message key this service can refuse with. The i18n contract is that each resolves in both bundles, and the
     * client places its field errors by matching the key — so a rename in one bundle has to fail a test.
     */
    private static final List<String> REFUSAL_MESSAGE_KEYS = List.of(
            "exception.multisourcing.group.active.composition.required",
            "exception.multisourcing.group.composition.empty", "exception.multisourcing.group.percentage.required",
            "exception.multisourcing.group.manufacturer.required", "exception.duplicate.multisourcing.group.code",
            "exception.multisourcing.group.incompatible.composition", "exception.multisourcing.group.inactive",
            "exception.multisourcing.group.rawmaterial.already.member", "exception.multisourcing.group.not.found.by.id",
            "exception.multisourcing.group.not.found.for.rawmaterial", "validation.multisourcing.group.code.required",
            "validation.multisourcing.group.code.size", "validation.multisourcing.group.name.size",
            "validation.multisourcing.group.comment.size");

    @Autowired
    protected MultisourcingGroupService service;

    @Autowired
    protected MultisourcingGroupRepository groupRepository;

    @Autowired
    protected MultisourcingGroupMemberRepository memberRepository;

    @Autowired
    protected MultisourcingGroupCompositionRepository identityRepository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected RawMaterialCompositionRepository compositionRepository;

    @Autowired
    protected IngredientCompositionRepository ingredientCompositionRepository;

    @Autowired
    protected AllergenCompositionRepository allergenCompositionRepository;

    @Autowired
    protected RawmaterialManufacturerRepository manufacturerRepository;

    @Autowired
    protected SubstanceRepository substanceRepository;

    @Autowired
    protected InciRepository inciRepository;

    @Autowired
    protected CompanyRepository companyRepository;

    @Autowired
    protected MessageService messageService;

    private UUID substanceA;
    private UUID substanceB;
    private UUID substanceC;

    @BeforeEach
    void seedSubstances() {
        substanceA = newSubstance();
        substanceB = newSubstance();
        substanceC = newSubstance();
    }

    // ========================================================================
    // Create - the three tables, written in one transaction
    // ========================================================================

    @Test
    @DisplayName("createGroup writes the group, its member and one summed identity row per substance")
    void createGroup_writesAllThreeTables_when_theCompositionIsGroupable() {
        // Given - substance B appears in both lists, so the identity must hold ONE row for it at the sum
        UUID rawMaterialId = newGroupableRawMaterial();

        // When
        MultisourcingGroupResponse response =
                service.createGroup(new CreateMultisourcingGroupRequest(rawMaterialId, "MSG-IT-1", "Glycerin", null));

        // Then - the group row
        assertThat(response.memberCount()).isEqualTo(1L);
        assertThat(response.active()).isTrue();
        MultisourcingGroup stored = groupRepository.findById(response.id()).orElseThrow();
        assertThat(stored.getCode()).isEqualTo("MSG-IT-1");
        assertThat(stored.getName()).isEqualTo("Glycerin");
        assertThat(stored.getComment()).isNull();

        // ...the member row
        assertThat(memberRepository.findByRawmaterialId(rawMaterialId)).get()
                .extracting(MultisourcingGroupMember::getGroupId).isEqualTo(response.id());
        assertThat(memberRepository.countByGroupId(response.id())).isEqualTo(1L);

        // ...and the identity rows, round-tripped through NUMERIC(10,6). compareTo, never equals: the column's
        // scale is the database's, so 0.5 and 0.500000 are the same quantity at two scales.
        List<MultisourcingGroupComposition> identity = identityRepository.findByGroupId(response.id());
        assertThat(identity).hasSize(2);
        assertThat(percentageOf(identity, substanceA)).isEqualByComparingTo(INGREDIENT_PERCENTAGE);
        assertThat(percentageOf(identity, substanceB)).isEqualByComparingTo(SUMMED_B_PERCENTAGE);
    }

    // ========================================================================
    // AC4 / AC8 - the whole write path: create, candidates, join, leave
    // ========================================================================

    @Test
    @DisplayName("create, candidates, join then leave: the member count tracks, the group deactivates at zero and "
            + "its identity rows survive")
    void writePath_tracksMembershipAndKeepsTheIdentity_when_walkedEndToEnd() {
        // Given - two raw materials with the same composition
        UUID founder = newGroupableRawMaterial();
        UUID joiner = newGroupableRawMaterial();
        MultisourcingGroupResponse created =
                service.createGroup(new CreateMultisourcingGroupRequest(founder, "MSG-IT-2", null, null));
        UUID groupId = created.id();

        // When - the joiner sees exactly this group as a candidate
        List<MultisourcingGroupSummaryResponse> candidates = service.listCompatibleGroups(joiner, null);

        // Then
        assertThat(candidates).extracting(MultisourcingGroupSummaryResponse::id).containsExactly(groupId);
        assertThat(candidates).extracting(MultisourcingGroupSummaryResponse::memberCount).containsExactly(1L);

        // When - it joins
        MultisourcingGroupResponse joined = service.joinGroup(joiner, new JoinMultisourcingGroupRequest(groupId));

        // Then
        assertThat(joined.memberCount()).isEqualTo(2L);
        assertThat(joined.active()).isTrue();
        assertThat(service.listCompatibleGroups(joiner, null)).isEmpty();

        // When - the first of the two leaves
        service.leaveGroup(joiner);

        // Then - still active, one member left
        assertThat(memberRepository.countByGroupId(groupId)).isEqualTo(1L);
        assertThat(groupRepository.findById(groupId).orElseThrow().getActive()).isTrue();

        // When - the last member leaves
        service.leaveGroup(founder);

        // Then - the group is deactivated and kept, not deleted, and it still carries the composition that defines
        // it: that is what the identity table exists for, and it is why a retired group can still be read and
        // edited from the catalog.
        assertThat(memberRepository.countByGroupId(groupId)).isZero();
        MultisourcingGroup retired = groupRepository.findById(groupId).orElseThrow();
        assertThat(retired.getActive()).isFalse();
        assertThat(retired.getCode()).isEqualTo("MSG-IT-2");
        assertThat(identityRepository.findByGroupId(groupId)).hasSize(2);
    }

    // ========================================================================
    // F1 - the lock, and the two end-state invariants it protects
    // ========================================================================

    @Test
    @DisplayName("findByIdForUpdate executes its SELECT ... FOR UPDATE and returns the group row")
    void findByIdForUpdate_returnsTheLockedRow_when_theGroupExists() {
        // Given - a real group row. The point of this test is that the locking read is REAL SQL: a mock cannot
        // execute 'for update', and a malformed JPQL or an unsupported lock mode fails here and nowhere else.
        UUID rawMaterialId = newGroupableRawMaterial();
        UUID groupId =
                service.createGroup(new CreateMultisourcingGroupRequest(rawMaterialId, "MSG-IT-3", null, null)).id();

        // When
        Optional<MultisourcingGroup> locked = groupRepository.findByIdForUpdate(groupId);

        // Then
        assertThat(locked).get().extracting(MultisourcingGroup::getCode).isEqualTo("MSG-IT-3");
        assertThat(groupRepository.findByIdForUpdate(UUID.fromString("00000000-0000-0000-0000-000000000000")))
                .isEmpty();
    }

    @Test
    @DisplayName("two leaves on a two-member group end with the group inactive and holding zero members")
    void removeMembership_endsInactiveWithZeroMembers_when_bothMembersLeave() {
        // Given
        UUID founder = newGroupableRawMaterial();
        UUID joiner = newGroupableRawMaterial();
        UUID groupId = service.createGroup(new CreateMultisourcingGroupRequest(founder, "MSG-IT-4", null, null)).id();
        service.joinGroup(joiner, new JoinMultisourcingGroupRequest(groupId));

        // When - the two leaves the lock serialises, driven one after the other
        service.leaveGroup(founder);
        service.leaveGroup(joiner);

        // Then - the state the unlocked read could produce, and which the schema's contract declares impossible, is
        // active = TRUE with zero members. It is not reachable on this path.
        assertThat(memberRepository.countByGroupId(groupId)).isZero();
        assertThat(groupRepository.findById(groupId).orElseThrow().getActive()).isFalse();
    }

    @Test
    @DisplayName("a join ordered before the last leaves keeps the group active with its live member")
    void joinGroup_keepsTheGroupActive_when_itIsOrderedBeforeTheOtherMembersLeave() {
        // Given - two members, then a third joins
        UUID founder = newGroupableRawMaterial();
        UUID second = newGroupableRawMaterial();
        UUID third = newGroupableRawMaterial();
        UUID groupId = service.createGroup(new CreateMultisourcingGroupRequest(founder, "MSG-IT-5", null, null)).id();
        service.joinGroup(second, new JoinMultisourcingGroupRequest(groupId));
        service.joinGroup(third, new JoinMultisourcingGroupRequest(groupId));

        // When - both original members leave
        service.leaveGroup(founder);
        service.leaveGroup(second);

        // Then - the mirror invariant: never inactive while a member lives. Unserialised, the second leave's COUNT
        // could miss the joiner and retire a group nothing can ever reactivate.
        assertThat(memberRepository.countByGroupId(groupId)).isEqualTo(1L);
        assertThat(memberRepository.findByRawmaterialId(third)).isPresent();
        assertThat(groupRepository.findById(groupId).orElseThrow().getActive()).isTrue();
    }

    @Test
    @DisplayName("joining a group that went inactive is refused and leaves it retired with zero members")
    void joinGroup_refusesAndLeavesTheGroupRetired_when_theLastMemberAlreadyLeft() {
        // Given - a group whose only member left, which is the normal way a group becomes inactive
        UUID founder = newGroupableRawMaterial();
        UUID latecomer = newGroupableRawMaterial();
        UUID groupId = service.createGroup(new CreateMultisourcingGroupRequest(founder, "MSG-IT-6", null, null)).id();
        service.leaveGroup(founder);

        // When & Then - a retired group is never resurrected under its historical Group Code...
        assertThatThrownBy(() -> service.joinGroup(latecomer, new JoinMultisourcingGroupRequest(groupId)))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.multisourcing.group.inactive"));

        // ...and it is not offered as a candidate either
        assertThat(service.listCompatibleGroups(latecomer, null)).isEmpty();
        assertThat(memberRepository.countByGroupId(groupId)).isZero();
        assertThat(groupRepository.findById(groupId).orElseThrow().getActive()).isFalse();
    }

    // ========================================================================
    // F8 - the identity rule has two implementations; they must agree
    // ========================================================================

    @Test
    @DisplayName("the candidate read and the join write reach the same verdict on one shared identity fixture")
    void identityRule_agreesBetweenTheReadAndTheWrite_when_drivenFromOneFixture() {
        // Given - one probe composition and five groups around it. The rule is decided twice in this codebase: in
        // SQL, as two count equalities on the candidate read, and in Java, as a size comparison plus
        // BigDecimal.compareTo on the join. A divergence would present as a dead-end UI rather than as an error,
        // so both implementations are driven from this one fixture.
        UUID probe = newGroupableRawMaterial();
        UUID otherProbe = newGroupableRawMaterial();

        UUID identical = newGroupWithIdentity("MSG-IT-SAME",
                Map.of(substanceA, INGREDIENT_PERCENTAGE, substanceB, SUMMED_B_PERCENTAGE));
        UUID onePercentageDiffers =
                newGroupWithIdentity("MSG-IT-PCT", Map.of(substanceA, "100.000000", substanceB, SUMMED_B_PERCENTAGE));
        UUID oneSubstanceDiffers = newGroupWithIdentity("MSG-IT-ALG",
                Map.of(substanceA, INGREDIENT_PERCENTAGE, substanceC, SUMMED_B_PERCENTAGE));
        UUID strictSubset = newGroupWithIdentity("MSG-IT-SUB", Map.of(substanceA, INGREDIENT_PERCENTAGE));
        UUID strictSuperset = newGroupWithIdentity("MSG-IT-SUP",
                Map.of(substanceA, INGREDIENT_PERCENTAGE, substanceB, SUMMED_B_PERCENTAGE, substanceC, "0.100000"));

        // When & Then - the READ's verdict: only the identical group is offered
        assertThat(service.listCompatibleGroups(probe, null)).extracting(MultisourcingGroupSummaryResponse::id)
                .containsExactly(identical);
        assertThat(service.listCompatibleGroups(otherProbe, null)).extracting(MultisourcingGroupSummaryResponse::id)
                .containsExactly(identical);

        // ...and the WRITE's verdict on the same five groups, starting with the one both must accept
        assertThat(service.joinGroup(probe, new JoinMultisourcingGroupRequest(identical)).memberCount()).isEqualTo(1L);
        assertRefusedAsIncompatible(otherProbe, onePercentageDiffers);
        assertRefusedAsIncompatible(otherProbe, oneSubstanceDiffers);
        assertRefusedAsIncompatible(otherProbe, strictSubset);
        assertRefusedAsIncompatible(otherProbe, strictSuperset);
    }

    // ========================================================================
    // AC-E1 / AC-E3 - the identity edit, against a real database
    // ========================================================================

    @Test
    @DisplayName("updateIdentity stores NULL for a cleared name and comment and touches nothing else")
    void updateIdentity_clearsNameAndComment_when_theyAreBlank() {
        // Given
        UUID rawMaterialId = newGroupableRawMaterial();
        UUID groupId = service
                .createGroup(new CreateMultisourcingGroupRequest(rawMaterialId, "MSG-IT-7", "Glycerin", "Checked"))
                .id();

        // When - an explicit null clears the name, a blank string clears the comment
        MultisourcingGroupResponse edited =
                service.updateIdentity(groupId, new UpdateMultisourcingGroupIdentityRequest("MSG-IT-7-BIS", null, " "));

        // Then
        assertThat(edited.code()).isEqualTo("MSG-IT-7-BIS");
        assertThat(edited.name()).isNull();
        assertThat(edited.comment()).isNull();

        MultisourcingGroup stored = groupRepository.findById(groupId).orElseThrow();
        assertThat(stored.getName()).isNull();
        assertThat(stored.getComment()).isNull();

        // ...and the edit is an edit of the label only: membership, the active flag and the identity rows that
        // decide who may join are all untouched.
        assertThat(stored.getActive()).isTrue();
        assertThat(memberRepository.countByGroupId(groupId)).isEqualTo(1L);
        assertThat(identityRepository.findByGroupId(groupId)).hasSize(2);
    }

    // ========================================================================
    // i18n - every refusal key must resolve in BOTH bundles
    // ========================================================================

    @Test
    @DisplayName("every Multisourcing refusal key resolves to a real sentence in English and in French")
    void refusalMessageKeys_resolveInBothBundles_when_lookedUp() {
        // Given - the client places its field errors by matching problemDetail.messageKey, so renaming a key in
        // messages.properties breaks the Group Code field error with no other test noticing. MessageService
        // answers the key itself when the key is missing, which is exactly what this asserts against.
        for (String key : REFUSAL_MESSAGE_KEYS) {
            String english = messageService.getMessage(key, Locale.ENGLISH, "A", "B");
            String french = messageService.getMessage(key, Locale.FRENCH, "A", "B");

            assertThat(english).as("English message for %s", key).isNotEqualTo(key).isNotBlank();
            assertThat(french).as("French message for %s", key).isNotEqualTo(key).isNotBlank();
            assertThat(french).as("French message for %s must be a translation, not the English one", key)
                    .isNotEqualTo(english);
        }
    }

    // ========================================================================
    // Fixtures
    // ========================================================================

    private void assertRefusedAsIncompatible(UUID rawMaterialId, UUID groupId) {
        assertThatThrownBy(() -> service.joinGroup(rawMaterialId, new JoinMultisourcingGroupRequest(groupId)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.incompatible.composition"));
    }

    /**
     * A raw material that satisfies both grouping preconditions: an ACTIVE composition carrying substance A as an
     * ingredient and substance B in <em>both</em> lists — so the derived identity has to sum B — and a manufacturer
     * assignment row.
     */
    private UUID newGroupableRawMaterial() {
        int suffix = UNIQUE_SUFFIX.incrementAndGet();
        RawMaterial rawMaterial = rawMaterialRepository
                .saveAndFlush(RawMaterial.builder().commercialName("MSG IT material " + suffix).build());

        RawMaterialComposition composition = compositionRepository.saveAndFlush(RawMaterialComposition.builder()
                .rawMaterial(rawMaterial).versionNumber(1).effectiveDate(LocalDate.of(2026, 1, 1))
                .versionComment("MP-701 fixture").status(CompositionStatus.ACTIVE).build());

        ingredientCompositionRepository.saveAndFlush(IngredientComposition.builder().composition(composition)
                .substance(substanceRepository.getReferenceById(substanceA))
                .percentageUsed(new BigDecimal(INGREDIENT_PERCENTAGE)).build());
        ingredientCompositionRepository.saveAndFlush(IngredientComposition.builder().composition(composition)
                .substance(substanceRepository.getReferenceById(substanceB))
                .percentageUsed(new BigDecimal(INGREDIENT_B_PERCENTAGE)).build());
        allergenCompositionRepository.saveAndFlush(AllergenComposition.builder().composition(composition)
                .substance(substanceRepository.getReferenceById(substanceB))
                .percentageUsed(new BigDecimal(ALLERGEN_B_PERCENTAGE)).build());

        Company manufacturer =
                companyRepository.saveAndFlush(Company.builder().name("MSG IT manufacturer " + suffix).build());
        manufacturerRepository.saveAndFlush(RawmaterialManufacturer.builder().rawmaterialId(rawMaterial.getId())
                .manufacturerCompanyId(manufacturer.getId()).build());

        return rawMaterial.getId();
    }

    /**
     * A group written directly, with the given {substance, percentage} identity and no member — the shape the candidate
     * read and the join write both evaluate.
     */
    private UUID newGroupWithIdentity(String code, Map<UUID, String> identity) {
        MultisourcingGroup group =
                groupRepository.saveAndFlush(MultisourcingGroup.builder().code(code).active(true).build());
        identity.forEach((substanceId, percentage) -> identityRepository
                .saveAndFlush(MultisourcingGroupComposition.builder().groupId(group.getId()).substanceId(substanceId)
                        .percentage(new BigDecimal(percentage)).build()));
        return group.getId();
    }

    private UUID newSubstance() {
        int suffix = UNIQUE_SUFFIX.incrementAndGet();
        Inci euName = inciRepository.saveAndFlush(Inci.builder().name("EU-MSG-IT-" + suffix).build());
        Inci usName = inciRepository.saveAndFlush(Inci.builder().name("US-MSG-IT-" + suffix).build());
        return substanceRepository.saveAndFlush(Substance.builder().euName(euName).usName(usName).build()).getId();
    }

    private static BigDecimal percentageOf(List<MultisourcingGroupComposition> rows, UUID substanceId) {
        return rows.stream().filter(row -> substanceId.equals(row.getSubstanceId()))
                .map(MultisourcingGroupComposition::getPercentage).findFirst().orElseThrow();
    }
}
