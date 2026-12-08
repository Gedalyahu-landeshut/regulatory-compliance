package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.FormulaSearchCriteria;
import com.genericsoftware.regplatform.core.dto.formula.FormulaSortKey;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JPA Specifications for dynamic Formula queries (MP-612 §3.1, MP-682, MP-702).
 *
 * @since 1.0
 */
public final class FormulaSpecification {

    private FormulaSpecification() {
    }

    /** Name of the {@link Formula#getVariant()} association, joined by every ancestor-aware filter. */
    private static final String VARIANT = "variant";

    /** Name of the {@link Variant#getProject()} association, reached through {@link #VARIANT}. */
    private static final String PROJECT = "project";

    /** Rank of a formula WITH a creation date in the ascending undated-last term; lower, so it sorts first. */
    private static final int DATED_RANK = 0;

    /** Rank of a formula with NO creation date in the ascending undated-last term; higher, so it sorts last. */
    private static final int UNDATED_RANK = 1;

    /**
     * Builds a dynamic specification from the formulas list filters.
     *
     * <p>
     * A filter the caller omitted contributes no predicate at all, so an absent value never degenerates into a
     * comparison against {@code null}. {@code premixOnly} is asymmetric on purpose: {@code true} restricts to pre-mix
     * formulas while {@code false} imposes no restriction, matching the UI's "Pre-mix only" toggle rather than
     * inverting it into a "non-pre-mix only" filter nothing offers.
     *
     * <p>
     * The free-text term matches the formula's own code, external code and name, the PARENT VARIANT's code, and the
     * GRANDPARENT PROJECT's code and name (§3.1) - the same haystack the client-side list filtered on.
     * {@code projectId} and {@code brandId} walk the same ancestry ({@code formula -> variant -> project -> brand}),
     * because a Formula carries neither a project nor a brand column of its own.
     *
     * <p>
     * All ancestor navigation goes through ONE lazily-created {@code LEFT} join per level, shared by every filter that
     * needs it: a formula is never dropped by the join itself, and a request combining the search term with the project
     * and brand filters still produces a single join to {@code variant} and a single join to {@code project}. A request
     * that needs no ancestor creates no join at all.
     *
     * @param criteria the search criteria
     * @return a specification filtering formulas
     */
    public static Specification<Formula> bySearchCriteria(FormulaSearchCriteria criteria) {
        return bySearchCriteria(criteria, Sort.unsorted());
    }

    /**
     * Builds a dynamic specification from the formulas list filters, and applies the requested sort over the SAME
     * explicit {@code LEFT} joins the filters use.
     *
     * <p>
     * This overload exists because of a specific, silent data-loss bug. Handing an association path such as
     * {@code variant.project.brand.name} to Spring Data through {@code Pageable} makes it resolve the path into an
     * IMPLICIT join, which Hibernate renders as an {@code INNER} join - independently of any explicit {@code LEFT} join
     * this specification already added. A formula whose Project has no Brand would then vanish from the page and shrink
     * {@code totalElements} the moment the user sorted by Brand. Building the {@code ORDER BY} here, over the memoized
     * {@code LEFT} joins, keeps every row: a missing Brand sorts as {@code NULL} instead of disappearing.
     *
     * <p>
     * The caller must therefore strip the sort from the {@code Pageable} it passes to the repository (see
     * {@code FormulaService#search}); leaving it on would reintroduce the implicit inner join alongside this one.
     *
     * <p>
     * The {@code ORDER BY} is skipped when the query's result type is not {@link Formula} - that is Spring Data's
     * separate {@code count} query, which must stay unordered (ordering a {@code count} projection is at best useless
     * and on some databases an error).
     *
     * <p>
     * A creation-time sort is made a deterministic total order - undated formulas last, ties broken by code - so that
     * paging never repeats or skips a row; see {@code applyOrderBy}.
     *
     * @param criteria the search criteria
     * @param sort the requested sort, whose properties are client column ids resolved through {@link FormulaSortKey};
     * an unsortable property is ignored rather than guessed at
     * @return a specification filtering and ordering formulas
     * @see FormulaSortKey
     */
    public static Specification<Formula> bySearchCriteria(FormulaSearchCriteria criteria, Sort sort) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            AncestorJoins ancestors = new AncestorJoins(root);

            criteria.variantId().ifPresent(
                    variantId -> predicates.add(criteriaBuilder.equal(root.get(VARIANT).get("id"), variantId)));

            criteria.projectId().ifPresent(projectId -> predicates
                    .add(criteriaBuilder.equal(ancestors.variant().get(PROJECT).get("id"), projectId)));

            // A Project's brand is nullable, so a formula under a brand-less project matches no brandId - which is the
            // intended behaviour of "filter to this brand", not an oversight.
            criteria.brandId().ifPresent(brandId -> predicates
                    .add(criteriaBuilder.equal(ancestors.project().get("brand").get("id"), brandId)));

            criteria.status().ifPresent(status -> {
                if (!status.isBlank()) {
                    predicates.add(criteriaBuilder.equal(root.get("status").get("code"), status));
                }
            });

            criteria.industrialSiteId()
                    .ifPresent(siteId -> predicates.add(criteriaBuilder.equal(root.get("site").get("id"), siteId)));

            criteria.formulatorId().ifPresent(formulatorId -> predicates
                    .add(criteriaBuilder.equal(root.get("formulator").get("id"), formulatorId)));

            criteria.premixOnly().ifPresent(premixOnly -> {
                if (Boolean.TRUE.equals(premixOnly)) {
                    predicates.add(criteriaBuilder.isTrue(root.get("isPremix")));
                }
            });

            criteria.search().ifPresent(search -> {
                if (!search.isBlank()) {
                    String pattern = "%" + search.toLowerCase() + "%";
                    Join<Variant, Project> project = ancestors.project();
                    predicates.add(
                            criteriaBuilder.or(criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), pattern),
                                    criteriaBuilder.like(criteriaBuilder.lower(root.get("externalCode")), pattern),
                                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern),
                                    criteriaBuilder.like(criteriaBuilder.lower(ancestors.variant().get("code")),
                                            pattern),
                                    criteriaBuilder.like(criteriaBuilder.lower(project.get("code")), pattern),
                                    criteriaBuilder.like(criteriaBuilder.lower(project.get("name")), pattern)));
                }
            });

            applyOrderBy(query, criteriaBuilder, ancestors, sort);

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Applies the requested sort to the query as {@code ORDER BY} clauses resolved over the explicit {@code LEFT}
     * joins.
     *
     * <p>
     * Does nothing for an unsorted request, and nothing for Spring Data's {@code count} query, which is detected by its
     * result type not being {@link Formula}.
     *
     * <p>
     * A creation-time sort ({@link FormulaSortKey#CREATED_AT}) gets two extra terms, so that it is a deterministic
     * total order and matches {@code FormulaRepository#findLatestByVariantIdIn} (MP-702):
     *
     * <ul>
     * <li><b>Undated rows last</b> - immediately before the {@code createdDate} term, an ascending
     * {@code CASE WHEN createdDate IS NULL THEN 1 ELSE 0 END} rank puts every formula without a creation date after
     * every dated one, in BOTH directions. {@code created_date} is nullable by design (system writes leave audit
     * columns NULL), and PostgreSQL's {@code DESC} default is NULLS FIRST, which put undated formulas at the top of the
     * "newest first" page. A {@code CASE} rank rather than a {@code NULLS LAST} clause keeps it portable to H2. For
     * {@code ASC} this is what PostgreSQL already did by default, so the oldest-first order is unchanged there.</li>
     * <li><b>Code tiebreak</b> - appended as the LAST term of the whole {@code ORDER BY}, raw {@code code} (not
     * lower-cased) in the same direction as the {@code createdDate} term: newest first breaks ties highest code first.
     * {@code code} is {@code NOT NULL} and unique ({@code uq_formula_code}), so this makes the order total - equal
     * creation times can no longer swap between calls or between pages - and no further {@code id} tiebreak is needed.
     * Appending it last rather than right after {@code createdDate} leaves any further key the client asked for in
     * charge of its own ties; for the single-key sort every screen sends, the two placements are identical.</li>
     * </ul>
     *
     * <p>
     * With the endpoint's default ({@code createdDate,DESC}) the resulting {@code ORDER BY} is therefore exactly
     * {@code findLatestByVariantIdIn}'s per-Variant order, so the first formula of a Variant on a newest-first page is
     * the one the Variants list reports as its latest. No other sort key gets either term.
     *
     * @param query the criteria query being built
     * @param criteriaBuilder the criteria builder
     * @param ancestors the memoized ancestor joins
     * @param sort the requested sort
     */
    private static void applyOrderBy(jakarta.persistence.criteria.CriteriaQuery<?> query,
            CriteriaBuilder criteriaBuilder, AncestorJoins ancestors, Sort sort) {
        if (sort == null || sort.isUnsorted() || query == null || !Formula.class.equals(query.getResultType())) {
            return;
        }

        List<Order> orders = new ArrayList<>();
        for (Sort.Order order : sort) {
            FormulaSortKey.fromColumnId(order.getProperty()).ifPresent(key -> {
                if (key == FormulaSortKey.CREATED_AT) {
                    orders.add(undatedLast(criteriaBuilder, ancestors));
                }
                orders.add(toOrder(criteriaBuilder, ancestors, key, order));
            });
        }
        creationTimeDirection(sort).map(direction -> codeTiebreak(criteriaBuilder, ancestors, direction))
                .ifPresent(orders::add);

        if (!orders.isEmpty()) {
            query.orderBy(orders);
        }
    }

    /**
     * Returns the direction of the first creation-time term of the sort, if the sort has one.
     *
     * @param sort the requested sort
     * @return the {@code createdDate} direction, or empty when the sort does not order by creation time
     */
    private static Optional<Sort.Direction> creationTimeDirection(Sort sort) {
        return sort.stream()
                .filter(order -> FormulaSortKey.fromColumnId(order.getProperty())
                        .filter(FormulaSortKey.CREATED_AT::equals).isPresent())
                .findFirst().map(Sort.Order::getDirection);
    }

    /**
     * Builds the ascending {@code CASE WHEN createdDate IS NULL THEN 1 ELSE 0 END} rank that orders undated formulas
     * after dated ones, whatever the direction of the {@code createdDate} term that follows it.
     *
     * @param criteriaBuilder the criteria builder
     * @param ancestors the memoized ancestor joins, whose root carries {@code createdDate}
     * @return the ascending rank term
     */
    private static Order undatedLast(CriteriaBuilder criteriaBuilder, AncestorJoins ancestors) {
        Expression<?> createdDate = ancestors.resolve(FormulaSortKey.CREATED_AT.propertyPath());
        Expression<Integer> rank = criteriaBuilder.<Integer>selectCase()
                .when(criteriaBuilder.isNull(createdDate), criteriaBuilder.literal(UNDATED_RANK))
                .otherwise(criteriaBuilder.literal(DATED_RANK));
        return criteriaBuilder.asc(rank);
    }

    /**
     * Builds the final {@code code} term that breaks creation-time ties, in the creation-time direction.
     *
     * @param criteriaBuilder the criteria builder
     * @param ancestors the memoized ancestor joins, whose root carries {@code code}
     * @param direction the direction of the {@code createdDate} term
     * @return the code tiebreak term
     */
    private static Order codeTiebreak(CriteriaBuilder criteriaBuilder, AncestorJoins ancestors,
            Sort.Direction direction) {
        Expression<?> code = ancestors.resolve(FormulaSortKey.CODE.propertyPath());
        return direction.isAscending() ? criteriaBuilder.asc(code) : criteriaBuilder.desc(code);
    }

    /**
     * Builds one {@code ORDER BY} term, honouring the requested direction and case-insensitivity.
     *
     * @param criteriaBuilder the criteria builder
     * @param ancestors the memoized ancestor joins
     * @param key the resolved sort key
     * @param order the requested direction and options
     * @return the criteria order term
     */
    private static Order toOrder(CriteriaBuilder criteriaBuilder, AncestorJoins ancestors, FormulaSortKey key,
            Sort.Order order) {
        Expression<?> expression = ancestors.resolve(key.propertyPath());
        if (order.isIgnoreCase() && String.class.equals(expression.getJavaType())) {
            expression = criteriaBuilder.lower(expression.as(String.class));
        }
        return order.isAscending() ? criteriaBuilder.asc(expression) : criteriaBuilder.desc(expression);
    }

    /**
     * Lazily creates and memoizes the {@code formula -> variant -> project} {@code LEFT} joins, so several filters can
     * navigate the same ancestry without each adding a duplicate join to the query.
     *
     * <p>
     * Not thread-safe and not meant to be: one instance is created per specification invocation and used only while
     * that single query is being built.
     */
    private static final class AncestorJoins {

        private final Root<Formula> root;
        private final Map<String, Join<?, ?>> sortJoins = new HashMap<>();
        private Join<Formula, Variant> variant;
        private Join<Variant, Project> project;

        private AncestorJoins(Root<Formula> root) {
            this.root = root;
        }

        private Join<Formula, Variant> variant() {
            if (variant == null) {
                variant = root.join(VARIANT, JoinType.LEFT);
            }
            return variant;
        }

        private Join<Variant, Project> project() {
            if (project == null) {
                project = variant().join(PROJECT, JoinType.LEFT);
            }
            return project;
        }

        /**
         * Resolves a dot-separated property path to an expression, creating a {@code LEFT} join for every association
         * segment and reading the final segment as an attribute.
         *
         * <p>
         * Every intermediate join is memoized under its full path prefix, and the {@code variant} /
         * {@code variant.project} prefixes reuse the very joins the filters already created. So sorting by Brand while
         * filtering by Project produces exactly one join per level, all {@code LEFT} - which is what keeps a brand-less
         * Project's formulas in the result.
         *
         * @param propertyPath the entity property path, e.g. {@code "variant.project.brand.name"}
         * @return the expression to order by
         */
        private Expression<?> resolve(String propertyPath) {
            String[] segments = propertyPath.split("\\.");
            if (segments.length == 1) {
                return root.get(segments[0]);
            }

            From<?, ?> current = root;
            StringBuilder prefix = new StringBuilder();
            for (int index = 0; index < segments.length - 1; index++) {
                String segment = segments[index];
                if (index > 0) {
                    prefix.append('.');
                }
                prefix.append(segment);
                current = joinFor(prefix.toString(), current, segment);
            }
            return current.get(segments[segments.length - 1]);
        }

        /**
         * Returns the memoized {@code LEFT} join for a path prefix, reusing the filter joins where they overlap.
         *
         * @param pathPrefix the full dot path up to and including this segment
         * @param parent the {@code From} to join from
         * @param segment the association attribute name
         * @return the join for that prefix
         */
        private From<?, ?> joinFor(String pathPrefix, From<?, ?> parent, String segment) {
            if (VARIANT.equals(pathPrefix)) {
                return variant();
            }
            if ((VARIANT + "." + PROJECT).equals(pathPrefix)) {
                return project();
            }
            return sortJoins.computeIfAbsent(pathPrefix, key -> parent.join(segment, JoinType.LEFT));
        }
    }
}
