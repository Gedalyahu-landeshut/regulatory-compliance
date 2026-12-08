package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupMember;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the Multisourcing-group reads against a real database (MP-701).
 *
 * <p>
 * These cover what a Mockito unit test structurally cannot: that the catalog page and the compatibility probe select
 * the <strong>right rows</strong>.
 * <ul>
 * <li><strong>The three-way identity walk</strong> — an identical group, one differing by a single percentage, one
 * carrying an extra allergen — evaluated by the database as two count equalities. This is the feature, and the only way
 * to know the set comparison is a set comparison is to run it.</li>
 * <li><strong>The catalog's order, search and paging</strong>, over more rows than one page holds: the order is part of
 * the client contract, the search spans code, name <em>and</em> comment, and both are applied before the page is cut —
 * all three of which a mocked repository would simply assert back at itself.</li>
 * <li><strong>The member count</strong>, which comes from a subquery in the same statement as the rows rather than from
 * a lazy collection.</li>
 * </ul>
 *
 * <p>
 * <strong>What these tests deliberately do not claim, and where the gap is covered.</strong>
 * {@code uq_multisourcing_group_code_lower} — the functional unique index that makes a Group Code unique in any letter
 * case — is <em>not</em> exercised by anything in this class, on either profile. No test in this repository runs V035:
 * {@code src/test/resources/application.yaml} sets {@code flyway.enabled: false} for the {@code h2} <em>and</em> the
 * {@code postgres} profile, and {@code PostgresApplicationContextInitializer} forces {@code ddl-auto=create}, so both
 * schemas are built from the entity mappings — where a functional unique index is not expressible. What this class
 * asserts is the repository probe the service fronts that index with, {@code existsByCodeIgnoreCase} and its
 * exclude-self twin, which is the half that produces the user-visible refusal and which would pass identically if the
 * index had never been created.
 *
 * <p>
 * The index's own behaviour is covered one level down, in {@code MultisourcingGroupRepositoryPostgresIT}: that subclass
 * creates the real expression index with {@code @Sql} and asserts that a case-different duplicate is rejected by the
 * database. It is PostgreSQL-only because H2 has no functional indexes, and it needs Docker, so it runs on CI and not
 * in a sandbox.
 *
 * @see MultisourcingGroupSpecification
 * @see MultisourcingGroupRepositoryPostgresIT
 * @since 1.0
 */
@Transactional
@DisplayName("Multisourcing group repository Tests")
public abstract class MultisourcingGroupRepositoryIT {

    /**
     * The bound used by the cap test. Deliberately smaller than the service's own {@code CANDIDATE_LIMIT} of 50: what
     * has to be proven is that the fluent {@code limit} really cuts the result after the order is applied, and seeding
     * 51 identity-equal groups to prove the same thing would only make the test slower.
     */
    private static final int TEST_LIMIT = 2;

    private static final Sort BY_CODE_IGNORE_CASE = Sort.by(Sort.Order.asc("code").ignoreCase());

    private static final AtomicInteger UNIQUE_SUFFIX = new AtomicInteger();

    @Autowired
    protected MultisourcingGroupRepository groupRepository;

    @Autowired
    protected MultisourcingGroupMemberRepository memberRepository;

    @Autowired
    protected MultisourcingGroupCompositionRepository identityRepository;

    @Autowired
    protected SubstanceRepository substanceRepository;

    @Autowired
    protected InciRepository inciRepository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    private UUID substanceA;
    private UUID substanceB;
    private UUID substanceC;

    @BeforeEach
    void setUpSubstances() {
        substanceA = newSubstance();
        substanceB = newSubstance();
        substanceC = newSubstance();
    }

    // ========================================================================
    // AC6 - the Group Code probe the service fronts the unique index with
    // ========================================================================

    @Test
    @DisplayName("existsByCodeIgnoreCase finds the holder when the code differs only in letter case")
    void existsByCodeIgnoreCase_findsTheHolder_when_onlyTheLetterCaseDiffers() {
        // Given - the holder is INACTIVE, which must not excuse the clash either
        MultisourcingGroup retired = saveGroup("MSG-1001", null, null, false);

        // When & Then
        assertThat(groupRepository.existsByCodeIgnoreCase("msg-1001")).isTrue();
        assertThat(groupRepository.existsByCodeIgnoreCase("MsG-1001")).isTrue();
        assertThat(groupRepository.existsByCodeIgnoreCase("MSG-1002")).isFalse();

        // ...and the edit probe excludes the edited row, so re-saving its own code is not a clash with itself
        assertThat(groupRepository.existsByCodeIgnoreCaseAndIdNot("msg-1001", retired.getId())).isFalse();
        assertThat(groupRepository.existsByCodeIgnoreCaseAndIdNot("msg-1001", UUID.randomUUID())).isTrue();
    }

    // ========================================================================
    // AC-E4 / AC-E6 - the catalog page
    // ========================================================================

    @Test
    @DisplayName("findCatalogPage orders by LOWER(code) across pages, over more rows than one page holds")
    void findCatalogPage_ordersByLowerCode_when_thePageIsCut() {
        // Given - five groups whose codes interleave the two letter cases
        saveGroup("msg-b", null, null, true);
        saveGroup("MSG-A", null, null, true);
        saveGroup("msg-d", null, null, true);
        saveGroup("MSG-C", null, null, true);
        saveGroup("msg-e", null, null, true);

        // When
        Page<MultisourcingGroupCatalogRow> first = groupRepository.findCatalogPage(null, PageRequest.of(0, 2));
        Page<MultisourcingGroupCatalogRow> second = groupRepository.findCatalogPage(null, PageRequest.of(1, 2));
        Page<MultisourcingGroupCatalogRow> third = groupRepository.findCatalogPage(null, PageRequest.of(2, 2));

        // Then - a case-sensitive order would have put every upper-case code first and shuffled the pages
        assertThat(first.getTotalElements()).isEqualTo(5L);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(codesOf(first)).containsExactly("MSG-A", "msg-b");
        assertThat(codesOf(second)).containsExactly("MSG-C", "msg-d");
        assertThat(codesOf(third)).containsExactly("msg-e");
    }

    @Test
    @DisplayName("findCatalogPage searches code, name AND comment over the whole catalog before the page is cut")
    void findCatalogPage_searchesCodeNameAndComment_when_aTermIsGiven() {
        // Given - one group matches on each of the three columns, and one matches on none
        saveGroup("MSG-GLYCERIN", null, null, true);
        saveGroup("MSG-2001", "Glycerin blend", null, true);
        saveGroup("MSG-2002", null, "Replaces the glycerin range", true);
        saveGroup("MSG-2003", "Sorbitol", "Nothing to do with it", true);

        // When - page one is smaller than the match set, so a term that only narrowed one page would answer wrong
        Page<MultisourcingGroupCatalogRow> page = groupRepository.findCatalogPage("glycerin", PageRequest.of(0, 2));

        // Then
        assertThat(page.getTotalElements()).isEqualTo(3L);
        assertThat(codesOf(page)).containsExactly("MSG-2001", "MSG-2002");
        assertThat(codesOf(groupRepository.findCatalogPage("glycerin", PageRequest.of(1, 2))))
                .containsExactly("MSG-GLYCERIN");
    }

    @Test
    @DisplayName("findCatalogPage treats the search term literally, so a wildcard character matches nothing special")
    void findCatalogPage_treatsTheTermLiterally_when_itHoldsALikeWildcard() {
        // Given
        saveGroup("MSG-3001", "Ninety nine", null, true);
        saveGroup("MSG-3002", "99.5% purity", null, true);

        // When - under LIKE '%_%' this would match both rows
        Page<MultisourcingGroupCatalogRow> page = groupRepository.findCatalogPage("99.5%", PageRequest.of(0, 20));

        // Then
        assertThat(codesOf(page)).containsExactly("MSG-3002");
    }

    @Test
    @DisplayName("findCatalogPage answers empty content with the real totals when the page is out of range")
    void findCatalogPage_answersEmptyContentWithRealTotals_when_thePageIsOutOfRange() {
        // Given
        saveGroup("MSG-4001", null, null, true);
        saveGroup("MSG-4002", null, null, true);

        // When
        Page<MultisourcingGroupCatalogRow> page = groupRepository.findCatalogPage(null, PageRequest.of(9, 2));

        // Then - not the last page that happens to exist; the client is written against exactly this answer
        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isEqualTo(2L);
        assertThat(page.getTotalPages()).isEqualTo(1);
        assertThat(page.getNumber()).isEqualTo(9);
    }

    @Test
    @DisplayName("findCatalogPage lists an inactive member-less group among the active ones, with its member count")
    void findCatalogPage_listsAnInactiveMemberlessGroup_when_theCatalogIsRead() {
        // Given - a retired group that lost every member, and a live one holding two
        saveGroup("MSG-5001", "Retired", null, false);
        MultisourcingGroup live = saveGroup("MSG-5002", "Live", null, true);
        addMember(live, newRawMaterial());
        addMember(live, newRawMaterial());

        // When
        Page<MultisourcingGroupCatalogRow> page = groupRepository.findCatalogPage(null, PageRequest.of(0, 20));

        // Then - the catalog has no activity filter, deliberately: a retired group is still openable and editable
        assertThat(codesOf(page)).containsExactly("MSG-5001", "MSG-5002");
        Map<String, Long> counts = countsByCode(page);
        assertThat(counts).containsEntry("MSG-5001", 0L).containsEntry("MSG-5002", 2L);
        assertThat(page.getContent()).anySatisfy(row -> {
            assertThat(row.code()).isEqualTo("MSG-5001");
            assertThat(row.active()).isFalse();
        });
    }

    // ========================================================================
    // AC4 - the compatibility probe, walked three ways
    // ========================================================================

    @Test
    @DisplayName("identityEqualTo returns only the exactly-identical ACTIVE group a material does not already hold")
    void identityEqualTo_returnsOnlyTheExactIdentityActiveGroup_when_probed() {
        // Given - the probe: substance A at 99.5 and substance B at 0.5, as the merged composition would derive them
        Map<UUID, BigDecimal> probe = Map.of(substanceA, new BigDecimal("99.5"), substanceB, new BigDecimal("0.5"));
        UUID rawMaterialId = newRawMaterial();

        // The identical group - stored in the other order and at the column's six-decimal scale
        MultisourcingGroup same = saveGroup("MSG-SAME", null, null, true);
        addIdentity(same, substanceB, "0.500000");
        addIdentity(same, substanceA, "99.500000");

        // One percentage differs
        MultisourcingGroup differentPercentage = saveGroup("MSG-PCT", null, null, true);
        addIdentity(differentPercentage, substanceA, "100.000000");
        addIdentity(differentPercentage, substanceB, "0.500000");

        // One extra allergen
        MultisourcingGroup extraAllergen = saveGroup("MSG-ALG", null, null, true);
        addIdentity(extraAllergen, substanceA, "99.500000");
        addIdentity(extraAllergen, substanceB, "0.500000");
        addIdentity(extraAllergen, substanceC, "0.100000");

        // The allergen dropped
        MultisourcingGroup missingAllergen = saveGroup("MSG-NOALG", null, null, true);
        addIdentity(missingAllergen, substanceA, "99.500000");

        // Identical, but retired
        MultisourcingGroup retired = saveGroup("MSG-RETIRED", null, null, false);
        addIdentity(retired, substanceA, "99.500000");
        addIdentity(retired, substanceB, "0.500000");

        // Identical, but it already holds this very raw material
        MultisourcingGroup held = saveGroup("MSG-HELD", null, null, true);
        addIdentity(held, substanceA, "99.500000");
        addIdentity(held, substanceB, "0.500000");
        addMember(held, rawMaterialId);

        // When
        List<MultisourcingGroup> candidates = groupRepository.findAll(
                MultisourcingGroupSpecification.identityEqualTo(probe, rawMaterialId, null), BY_CODE_IGNORE_CASE);

        // Then - absent, not flagged: the client must not be able to show an incompatible group
        assertThat(candidates).extracting(MultisourcingGroup::getCode).containsExactly("MSG-SAME")
                .doesNotContain("MSG-PCT", "MSG-ALG", "MSG-NOALG", "MSG-RETIRED", "MSG-HELD");
    }

    @Test
    @DisplayName("the candidate read cuts the result at the caller's limit, in LOWER(code) order")
    void identityEqualTo_cutsAtTheLimit_when_moreGroupsShareTheIdentityThanTheBoundAllows() {
        // Given - three identity-equal, active, joinable groups, and a bound of two. This is the fluent findBy path
        // the service actually issues (sortBy + limit + all), not the findAll the other probes use: the server-side
        // cap on the candidate list is a contract, and nothing else executes the query that enforces it.
        Map<UUID, BigDecimal> probe = Map.of(substanceA, new BigDecimal("42"));
        UUID rawMaterialId = newRawMaterial();

        MultisourcingGroup third = saveGroup("MSG-CAP-C", null, null, true);
        addIdentity(third, substanceA, "42.000000");
        MultisourcingGroup first = saveGroup("msg-cap-a", null, null, true);
        addIdentity(first, substanceA, "42.000000");
        MultisourcingGroup second = saveGroup("MSG-CAP-B", null, null, true);
        addIdentity(second, substanceA, "42.000000");

        // When
        List<MultisourcingGroup> candidates =
                groupRepository.findBy(MultisourcingGroupSpecification.identityEqualTo(probe, rawMaterialId, null),
                        query -> query.sortBy(BY_CODE_IGNORE_CASE).limit(TEST_LIMIT).all());

        // Then - exactly the bound, and the two that survive are the two lowest in LOWER(code) order, so a cap
        // applied before the order (or no cap at all) fails here
        assertThat(candidates).extracting(MultisourcingGroup::getCode).containsExactly("msg-cap-a", "MSG-CAP-B");
        assertThat(candidates).hasSize(TEST_LIMIT);
    }

    @Test
    @DisplayName("identityEqualTo narrows by code and name but never by comment")
    void identityEqualTo_narrowsByCodeAndName_when_aTermIsGiven() {
        // Given - three identical, joinable groups that differ only in where the term appears
        Map<UUID, BigDecimal> probe = Map.of(substanceA, new BigDecimal("10"));
        UUID rawMaterialId = newRawMaterial();

        MultisourcingGroup byCode = saveGroup("MSG-SORBITOL", null, null, true);
        addIdentity(byCode, substanceA, "10.000000");
        MultisourcingGroup byName = saveGroup("MSG-6001", "Sorbitol blend", null, true);
        addIdentity(byName, substanceA, "10.000000");
        MultisourcingGroup byComment = saveGroup("MSG-6002", null, "Sorbitol is in the comment only", true);
        addIdentity(byComment, substanceA, "10.000000");

        // When
        List<MultisourcingGroup> candidates = groupRepository.findAll(
                MultisourcingGroupSpecification.identityEqualTo(probe, rawMaterialId, "sorbitol"), BY_CODE_IGNORE_CASE);

        // Then - the comment is the catalog's wider match, not this one
        assertThat(candidates).extracting(MultisourcingGroup::getCode).containsExactly("MSG-6001", "MSG-SORBITOL");
    }

    @Test
    @DisplayName("identityEqualTo matches no group when the probe is empty")
    void identityEqualTo_matchesNothing_when_theProbeIsEmpty() {
        // Given - an un-groupable composition derives an empty identity, which must offer nothing
        MultisourcingGroup group = saveGroup("MSG-7001", null, null, true);
        addIdentity(group, substanceA, "10.000000");

        // When
        List<MultisourcingGroup> candidates = groupRepository.findAll(
                MultisourcingGroupSpecification.identityEqualTo(Map.of(), newRawMaterial(), null), BY_CODE_IGNORE_CASE);

        // Then
        assertThat(candidates).isEmpty();
    }

    @Test
    @DisplayName("countMembersByGroupIdIn answers one row per group that has members, in a single query")
    void countMembersByGroupIdIn_countsEveryGivenGroup_when_someHaveNoMember() {
        // Given
        MultisourcingGroup withTwo = saveGroup("MSG-8001", null, null, true);
        addMember(withTwo, newRawMaterial());
        addMember(withTwo, newRawMaterial());
        MultisourcingGroup withNone = saveGroup("MSG-8002", null, null, true);

        // When
        List<MultisourcingGroupMemberCountRow> counts =
                memberRepository.countMembersByGroupIdIn(List.of(withTwo.getId(), withNone.getId()));

        // Then - a member-less group is absent, so callers default its count to zero rather than expecting a row
        assertThat(counts).extracting(MultisourcingGroupMemberCountRow::groupId).containsExactly(withTwo.getId());
        assertThat(counts).extracting(MultisourcingGroupMemberCountRow::memberCount).containsExactly(2L);
    }

    // ========================================================================
    // Fixtures
    // ========================================================================

    private MultisourcingGroup saveGroup(String code, String name, String comment, boolean active) {
        return groupRepository.saveAndFlush(
                MultisourcingGroup.builder().code(code).name(name).comment(comment).active(active).build());
    }

    private void addIdentity(MultisourcingGroup group, UUID substanceId, String percentage) {
        identityRepository.saveAndFlush(MultisourcingGroupComposition.builder().groupId(group.getId())
                .substanceId(substanceId).percentage(new BigDecimal(percentage)).build());
    }

    private void addMember(MultisourcingGroup group, UUID rawMaterialId) {
        memberRepository.saveAndFlush(
                MultisourcingGroupMember.builder().groupId(group.getId()).rawmaterialId(rawMaterialId).build());
    }

    private UUID newSubstance() {
        int suffix = UNIQUE_SUFFIX.incrementAndGet();
        Inci euName = inciRepository.saveAndFlush(Inci.builder().name("EU-MSG-" + suffix).build());
        Inci usName = inciRepository.saveAndFlush(Inci.builder().name("US-MSG-" + suffix).build());
        return substanceRepository.saveAndFlush(Substance.builder().euName(euName).usName(usName).build()).getId();
    }

    private UUID newRawMaterial() {
        return rawMaterialRepository.saveAndFlush(
                RawMaterial.builder().commercialName("MSG raw material " + UNIQUE_SUFFIX.incrementAndGet()).build())
                .getId();
    }

    private static List<String> codesOf(Page<MultisourcingGroupCatalogRow> page) {
        return page.getContent().stream().map(MultisourcingGroupCatalogRow::code).toList();
    }

    private static Map<String, Long> countsByCode(Page<MultisourcingGroupCatalogRow> page) {
        return page.getContent().stream().collect(java.util.stream.Collectors.toMap(MultisourcingGroupCatalogRow::code,
                MultisourcingGroupCatalogRow::memberCount));
    }
}
