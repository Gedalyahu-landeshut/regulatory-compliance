package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupMember;
import jakarta.persistence.criteria.CommonAbstractCriteria;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Specifications over {@link MultisourcingGroup}.
 *
 * <p>
 * Holds the Multisourcing compatibility rule (MP-701 AC4), which is the feature's whole point: a group may be joined
 * when its stored composition identity is <strong>exactly</strong> the calling raw material's — the same substances at
 * the same percentages, ingredients and allergens taken together, order irrelevant.
 *
 * <p>
 * This is a {@code Specification} rather than a {@code @Query} because the predicate is genuinely dynamic: the number
 * of {substance, percentage} pairs it compares is the size of the calling material's composition. Expressing it in
 * Criteria keeps it out of native SQL, which matters here — the H2 integration profile approximates PostgreSQL, and a
 * native set-comparison would be the kind of query where that approximation diverges.
 *
 * @see MultisourcingGroupRepository
 * @since 1.0
 */
public final class MultisourcingGroupSpecification {

    private MultisourcingGroupSpecification() {
        // Utility class
    }

    /**
     * The groups a raw material may join: identity-equal, active, and not already holding it.
     *
     * <p>
     * <strong>Set equality is two count equalities</strong>, which is exact because
     * {@code uq_multisourcing_group_composition_substance} admits one identity row per substance per group — so each
     * side is a set rather than a bag:
     * <ol>
     * <li>the group has exactly as many identity rows as the probe has pairs; and</li>
     * <li>exactly as many of the group's identity rows match one of the probe's pairs.</li>
     * </ol>
     * Together these mean every pair of the probe is in the group and every row of the group is in the probe. A group
     * differing by a single percentage fails (2), and one carrying one extra allergen fails (1). Order-independence is
     * free: the match is on the pair, so nothing depends on how either side is ordered.
     *
     * <p>
     * The percentage comparison happens in SQL, on {@code NUMERIC}, so {@code 100} and {@code 100.000000} are the same
     * value — unlike {@link BigDecimal#equals}, which compares scale too and would report two identical quantities as
     * different.
     *
     * <p>
     * An <strong>empty probe matches nothing</strong>, by the predicate's shape rather than by a guard: a composition
     * the server does not consider groupable yields an empty candidate list, never an error.
     *
     * <p>
     * The optional search term matches the group's <strong>code and name only</strong> — the comment is the catalog's
     * wider match, not this one — as literal, case-insensitive containment over the two columns joined by a space, so a
     * term may span the code/name boundary and {@code %} or {@code _} in it stay ordinary characters. It is applied to
     * the whole candidate set, before the caller bounds the rows.
     *
     * @param probe the calling material's composition identity: percentage by substance id, summed across ingredients
     * and allergens. Empty means "not groupable", and matches no group
     * @param rawMaterialId the calling raw material, excluded from its own candidate list
     * @param search optional case-insensitive substring matched against code and name; null or blank matches every
     * candidate
     * @return a specification selecting exactly the joinable groups
     */
    public static Specification<MultisourcingGroup> identityEqualTo(Map<UUID, BigDecimal> probe, UUID rawMaterialId,
            String search) {
        return (root, query, builder) -> {
            if (probe.isEmpty()) {
                return builder.disjunction();
            }

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.isTrue(root.get("active")));
            predicates.add(builder.equal(identityRowCount(root, query, builder), (long) probe.size()));
            predicates.add(builder.equal(matchingIdentityRowCount(root, query, builder, probe), (long) probe.size()));
            predicates.add(builder.not(builder.exists(membership(root, query, builder, rawMaterialId))));
            Optional.ofNullable(search).filter(term -> !term.isBlank())
                    .ifPresent(term -> predicates.add(containsInCodeOrName(root, builder, term)));

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * How many identity rows the group has. Half of the set equality.
     */
    private static Subquery<Long> identityRowCount(Root<MultisourcingGroup> root, CommonAbstractCriteria query,
            CriteriaBuilder builder) {
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<MultisourcingGroupComposition> identity = subquery.from(MultisourcingGroupComposition.class);
        return subquery.select(builder.count(identity.get("id")))
                .where(builder.equal(identity.get("groupId"), root.get("id")));
    }

    /**
     * How many of the group's identity rows are one of the probe's {substance, percentage} pairs. The other half of the
     * set equality.
     */
    private static Subquery<Long> matchingIdentityRowCount(Root<MultisourcingGroup> root, CommonAbstractCriteria query,
            CriteriaBuilder builder, Map<UUID, BigDecimal> probe) {
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<MultisourcingGroupComposition> identity = subquery.from(MultisourcingGroupComposition.class);

        Predicate[] pairs = probe.entrySet().stream()
                .map(pair -> builder.and(builder.equal(identity.get("substanceId"), pair.getKey()),
                        builder.equal(identity.get("percentage"), pair.getValue())))
                .toArray(Predicate[]::new);

        return subquery.select(builder.count(identity.get("id")))
                .where(builder.equal(identity.get("groupId"), root.get("id")), builder.or(pairs));
    }

    /**
     * The calling material's membership of the group, if any — negated by the caller.
     */
    private static Subquery<UUID> membership(Root<MultisourcingGroup> root, CommonAbstractCriteria query,
            CriteriaBuilder builder, UUID rawMaterialId) {
        Subquery<UUID> subquery = query.subquery(UUID.class);
        Root<MultisourcingGroupMember> member = subquery.from(MultisourcingGroupMember.class);
        return subquery.select(member.get("id")).where(builder.equal(member.get("groupId"), root.get("id")),
                builder.equal(member.get("rawmaterialId"), rawMaterialId));
    }

    /**
     * Literal, case-insensitive containment over {@code code} and {@code name} joined by a space.
     */
    private static Predicate containsInCodeOrName(Root<MultisourcingGroup> root, CriteriaBuilder builder,
            String search) {
        Expression<String> haystack = builder.lower(builder.concat(builder.concat(root.<String>get("code"), " "),
                builder.coalesce(root.<String>get("name"), "")));
        return builder.greaterThan(builder.locate(haystack, builder.lower(builder.literal(search))), 0);
    }
}
