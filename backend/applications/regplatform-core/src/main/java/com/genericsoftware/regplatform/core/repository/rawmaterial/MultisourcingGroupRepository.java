package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link MultisourcingGroup} entities.
 *
 * <p>
 * Carries four reads:
 * <ul>
 * <li>the two Group Code duplicate probes, case-insensitive and spanning active <em>and</em> inactive groups;</li>
 * <li>the All groups catalog page, ordered and searched in the query and before the page is cut;</li>
 * <li>{@link #findByIdForUpdate(UUID)}, the serialisation point for the membership/{@code active} pair;</li>
 * <li>{@link JpaSpecificationExecutor}, for the composition-identity candidate probe built in
 * {@link MultisourcingGroupSpecification} — the one read here whose predicate is dynamic, because the number of
 * {substance, percentage} pairs it compares is the size of the calling material's composition.</li>
 * </ul>
 *
 * @see MultisourcingGroupSpecification
 * @since 1.0
 */
@Repository
public interface MultisourcingGroupRepository
        extends JpaRepository<MultisourcingGroup, UUID>, JpaSpecificationExecutor<MultisourcingGroup> {

    /**
     * Reads one group under a <strong>pessimistic write lock</strong> on its row, blocking any concurrent transaction
     * that asks for the same lock until this one commits or rolls back.
     *
     * <p>
     * <strong>This is the only lock in this backend, and it exists for one invariant:</strong> a group is active if and
     * only if it has at least one member. That pair is written by two separate statements — a member row is
     * inserted/deleted, then {@code active} is decided from a {@code COUNT} — and under PostgreSQL's default
     * {@code READ COMMITTED} two transactions touching different member rows never block each other, so each can
     * observe the other's uncommitted sibling and both reach the wrong decision. Two interleavings are reachable
     * without this lock:
     * <ol>
     * <li>two members leaving at once: each {@code COUNT} still sees the other's not-yet-deleted row, so neither
     * deactivates and the group is left <em>active with zero members</em> — a state the schema's contract declares
     * impossible, and which the candidate query would then offer as a join target;</li>
     * <li>a join racing the last member's leave: the leave's {@code COUNT} cannot see the join's uncommitted insert, so
     * it deactivates a group that has a live member — and because nothing in the application ever writes
     * {@code active = true}, that is unrecoverable through the API.</li>
     * </ol>
     *
     * <p>
     * Taking this lock <em>before</em> the membership write and the {@code active} decision makes the pair atomic with
     * respect to any other caller that does the same. The scope is deliberately one row: no other table is locked, and
     * creating a group needs no lock at all, because it writes the group row itself.
     *
     * <p>
     * <strong>Why the lock clause is written out instead of declared with
     * {@code @Lock(LockModeType.PESSIMISTIC_WRITE)}.</strong> Every profile in this project — production, the
     * PostgreSQL test container <em>and</em> H2 — is configured with {@code org.hibernate.dialect.PostgreSQLDialect},
     * which renders JPA's {@code PESSIMISTIC_WRITE} as {@code for no key update}. H2 cannot parse that clause, so the
     * annotated form throws a syntax error on the one profile that runs without Docker, and the lock would be shipped
     * with no executed test behind it. Plain {@code FOR UPDATE} is accepted by both engines and is the
     * <em>stronger</em> of the two modes on PostgreSQL: it conflicts with the {@code FOR KEY SHARE} that inserting a
     * referencing {@code multisourcing_group_member} row takes, which is precisely the concurrent write this lock has
     * to exclude.
     *
     * <p>
     * The table name is unqualified, as every name in {@code V035} is: tenancy is schema-based and the routing
     * datasource sets the connection's {@code search_path}, so a qualified name would read the wrong tenant's schema.
     *
     * <p>
     * Usage example:
     *
     * <pre>
     * MultisourcingGroup group = groupRepository.findByIdForUpdate(groupId).orElseThrow();
     * // ... membership write and the active decision, serialised against any concurrent caller
     * </pre>
     *
     * @param id the group ID
     * @return the locked group, or empty when no group has that ID
     * @see com.genericsoftware.regplatform.core.service.rawmaterial.MultisourcingGroupService
     */
    @Query(value = "SELECT * FROM multisourcing_group WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<MultisourcingGroup> findByIdForUpdate(@Param("id") UUID id);

    /**
     * Whether any group already holds this Group Code, compared ignoring letter case.
     *
     * <p>
     * Spans active and inactive groups alike: a retired group keeps its Group Code, so a new group cannot take it. The
     * service trims the parameter before calling, and {@code chk_multisourcing_group_code_trimmed} guarantees the
     * stored side is trimmed, which is what makes a bare case-insensitive comparison equivalent to the
     * trim-and-lower-case rule the clients apply.
     *
     * @param code the trimmed Group Code to probe
     * @return true if a group already holds it in any letter case
     */
    boolean existsByCodeIgnoreCase(String code);

    /**
     * Whether any group <em>other than the given one</em> already holds this Group Code, ignoring letter case.
     *
     * <p>
     * The exclusion is what makes the probe usable on an identity edit: re-saving a group without touching its code
     * must not refuse it for clashing with itself.
     *
     * @param code the trimmed Group Code to probe
     * @param id the group being edited, excluded from the comparison
     * @return true if another group already holds it in any letter case
     */
    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    /**
     * One page of the All groups catalog: <strong>every</strong> group, active and inactive, with members or none.
     *
     * <p>
     * This is not the join-candidate list and must never become one. It applies no compatibility, activity or
     * membership filter — a group being listed or editable here never makes it joinable.
     *
     * <p>
     * Three properties of this query are part of the client contract:
     * <ul>
     * <li><strong>The order is {@code LOWER(code)} ascending</strong>, spelled literally here rather than left to the
     * caller's {@code Sort}. It is the identical expression to {@code uq_multisourcing_group_code_lower}, so that index
     * serves the order; and because the code is unique under it, the order is total and the same data always lists in
     * the same order. An unspecified order would let a row appear on two pages and another on none.</li>
     * <li><strong>The search is literal containment, case-insensitive, over one space-joined haystack</strong> of
     * {@code code}, {@code name} and {@code comment}. {@code LOCATE} rather than {@code LIKE '%…%'} is deliberate:
     * {@code %} and {@code _} in the term stay ordinary characters, so a term of {@code _} does not match every group.
     * Concatenating the three columns rather than OR-ing three containments is also deliberate: a term spanning a field
     * boundary matches, exactly as the approved client does it.</li>
     * <li><strong>The search narrows the whole catalog before the page is cut</strong>, which is the difference between
     * searching the catalog and searching page one of it.</li>
     * </ul>
     *
     * <p>
     * {@code memberCount} comes from a grouped subquery in this same query — never {@code members.size()} on a lazy
     * collection, and the member list is not fetch-joined. The count query is spelled out rather than derived, because
     * the select clause carries a subquery.
     *
     * @param search optional case-insensitive substring; null returns the whole catalog
     * @param pageable the page to cut; its {@code Sort} is ignored, the order above is pinned
     * @return one page of catalog rows, each carrying its member count
     */
    @Query(value = """
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCatalogRow(
                   g.id, g.code, g.name, g.comment, g.active,
                   g.createdDate, g.modifiedDate, g.createdBy, g.modifiedBy,
                   (SELECT COUNT(m.id) FROM MultisourcingGroupMember m WHERE m.groupId = g.id))
            FROM MultisourcingGroup g
            WHERE CAST(:search AS string) IS NULL
               OR LOCATE(LOWER(CAST(:search AS string)),
                         LOWER(CONCAT(g.code, ' ', COALESCE(g.name, ''), ' ', COALESCE(g.comment, '')))) > 0
            ORDER BY LOWER(g.code)
            """, countQuery = """
            SELECT COUNT(g.id)
            FROM MultisourcingGroup g
            WHERE CAST(:search AS string) IS NULL
               OR LOCATE(LOWER(CAST(:search AS string)),
                         LOWER(CONCAT(g.code, ' ', COALESCE(g.name, ''), ' ', COALESCE(g.comment, '')))) > 0
            """)
    Page<MultisourcingGroupCatalogRow> findCatalogPage(@Param("search") String search, Pageable pageable);
}
