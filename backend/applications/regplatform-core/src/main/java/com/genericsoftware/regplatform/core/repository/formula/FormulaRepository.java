package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Formula entities (MP-612).
 *
 * <p>
 * Extends {@link JpaSpecificationExecutor} because the formulas list is a genuine dynamic search: §3.1 offers eight
 * independent filters that combine freely - three of which navigate the {@code formula -> variant -> project -> brand}
 * ancestry - which a fixed set of derived query methods cannot express.
 *
 * @since 1.0
 */
@Repository
public interface FormulaRepository extends JpaRepository<Formula, UUID>, JpaSpecificationExecutor<Formula> {

    /**
     * The escape character the pre-mix candidate search's {@code LIKE} patterns declare.
     *
     * <p>
     * It is {@code !} rather than a backslash because a backslash would have to be escaped again in the JPQL string
     * literal and in every test that writes the pattern by hand. The value is duplicated as a literal inside
     * {@link #findPremixCandidates(String, String, Pageable)} - a {@code @Query} string must be a compile-time constant
     * and cannot read this field - so the two are kept in step by {@code FormulaPremixQueryRepositoryIT}'s wildcard
     * cases.
     *
     * @since 1.0
     */
    String LIKE_ESCAPE_CHARACTER = "!";

    /**
     * Finds a formula by its globally unique code, case-insensitively.
     *
     * <p>
     * This is an exact single-row lookup, deliberately distinct from the paginated search: using a filtered page to
     * answer "does this code already exist" would report a false negative once the table outgrows one page.
     *
     * @param code the formula code
     * @return the formula, if one exists with that code
     */
    Optional<Formula> findByCodeIgnoreCase(String code);

    /**
     * Loads a formula with its status in ONE query, for the composition writes (MP-690) that must read the status's
     * {@code locksComposition} flag before anything else. The site stays a lazy reference: those writes only need its
     * id, which reading does not initialise.
     *
     * @param id the formula id
     * @return the formula with its status initialised, if it exists
     */
    @Query("SELECT f FROM Formula f JOIN FETCH f.status WHERE f.id = :id")
    Optional<Formula> findWithStatusById(@Param("id") UUID id);

    /**
     * Reads ONLY the pre-mix flag of one formula (MP-691 AC6).
     *
     * <p>
     * Backs the upward half of the nesting ceiling, which has to know whether the top of the chain is itself a pre-mix
     * - a pre-mix nobody consumes is a level of its own, an ordinary final formula is not. Projected to the one column
     * rather than loading the entity, because that is all the answer needs and the walk may ask it once per branch.
     *
     * @param id the formula id
     * @return the flag, or empty when no formula has that id
     */
    @Query("SELECT f.isPremix FROM Formula f WHERE f.id = :id")
    Optional<Boolean> findIsPremixById(@Param("id") UUID id);

    /**
     * Checks whether a formula with the given code exists, case-insensitively.
     *
     * @param code the formula code
     * @return true if a formula with that code exists
     */
    boolean existsByCodeIgnoreCase(String code);

    /**
     * Checks whether a formula with the given code exists, excluding one id. Used for duplicate validation on update.
     *
     * @param code the formula code
     * @param id the id to exclude
     * @return true if another formula already uses that code
     */
    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    /**
     * Finds the formula currently holding a given status within a Variant, excluding one id.
     *
     * <p>
     * Backs the §4.1 invariant that only one formula per Variant may hold {@code VALIDATED_ACTIVE}: the transition
     * looks up the incumbent so it can archive it in the same transaction.
     *
     * @param variantId the parent Variant
     * @param statusCode the status code to match
     * @param excludedId the formula being transitioned, excluded from the search
     * @return the incumbent formula, if there is one
     */
    Optional<Formula> findFirstByVariant_IdAndStatus_CodeAndIdNot(UUID variantId, String statusCode, UUID excludedId);

    /**
     * Returns the codes of every formula whose code starts with the given prefix (case-insensitive).
     *
     * <p>
     * Backs the {@code [VariantCode].[NN]} suggestion: the next free suffix has to be computed over EVERY existing code
     * sharing the prefix, so this reads the whole matching set rather than a page of it. Only the {@code code} column
     * is selected, so the result stays a list of short strings even on a large variant.
     *
     * @param codePrefix the code prefix to match, e.g. {@code "PRJ5234MA-1."}
     * @return the matching codes, in no particular order
     */
    @Query("select f.code from Formula f where upper(f.code) like upper(concat(:codePrefix, '%'))")
    List<String> findCodesByCodeStartingWithIgnoreCase(@Param("codePrefix") String codePrefix);

    /**
     * Searches the pre-mix formulas a composition line may reference (MP-691 AC1), ranked the way the raw-material
     * candidate search ranks its own results so the grid can merge the two lists.
     *
     * <p>
     * <strong>No status filter, deliberately.</strong> AC1 offers pre-mixes WHATEVER THEIR STATUS, Development
     * included: the status is carried for display and gates nothing. The only condition is {@code is_premix}.
     *
     * <p>
     * Ranked by the query, mirroring {@code RawMaterialRepository#findFormulaCandidates}: exact match, then starts with
     * the term, then contains it - code before name within each tier. Ties break on the code and then the id, so the
     * order is stable; the code rather than the name because the code is what this picker renders first and is never
     * null.
     *
     * <p>
     * <strong>Two parameters, because a LIKE pattern and an exact comparison are not the same string.</strong>
     * {@code pattern} is {@code term} with {@code %}, {@code _} and the escape character itself escaped
     * ({@link #LIKE_ESCAPE_CHARACTER}) so a typed wildcard matches literally - {@code q=%} used to match every pre-mix
     * in the tenant, and every match is then summed line by line - while {@code term} stays raw for the two exact-match
     * tiers, where escaping it would stop a code containing {@code _} from ranking first. {@code
     * FormulaService#searchPremixCandidates} builds both.
     *
     * <p>
     * <strong>The result is CAPPED by the caller's {@link Pageable}</strong>, which the picker renders a short list
     * from in any case: the candidates' own totals are read in one further query over the ids returned here, so an
     * unbounded result would read and sum every filled line of every matching pre-mix on each debounced keystroke.
     *
     * @param term the lower-cased, trimmed search term, e.g. {@code pmx-base}
     * @param pattern the same term with its LIKE wildcards escaped
     * @param pageable the cap - the first page only; the ranking is the query's own, not the pageable's
     * @return the matching pre-mix formulas with their status, best match first, at most one page of them
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.formula.PremixCandidateRow(
                   f.id,
                   f.code,
                   f.name,
                   st.code,
                   st.label,
                   st.color)
            FROM Formula f
            JOIN f.status st
            WHERE f.isPremix = true
              AND (LOWER(f.code) LIKE CONCAT('%', :pattern, '%') ESCAPE '!'
                   OR LOWER(f.name) LIKE CONCAT('%', :pattern, '%') ESCAPE '!')
            ORDER BY
                CASE
                    WHEN LOWER(f.code) = :term THEN 0
                    WHEN LOWER(f.name) = :term THEN 1
                    WHEN LOWER(f.code) LIKE CONCAT(:pattern, '%') ESCAPE '!' THEN 2
                    WHEN LOWER(f.name) LIKE CONCAT(:pattern, '%') ESCAPE '!' THEN 3
                    WHEN LOWER(f.code) LIKE CONCAT('%', :pattern, '%') ESCAPE '!' THEN 4
                    ELSE 5
                END,
                LOWER(f.code),
                f.id
            """)
    List<PremixCandidateRow> findPremixCandidates(@Param("term") String term, @Param("pattern") String pattern,
            Pageable pageable);

    /**
     * Counts the formulas referencing a given status, so a status still in use is not deleted.
     *
     * @param statusId the status id
     * @return the number of formulas in that status
     */
    long countByStatus_Id(UUID statusId);

    /**
     * Counts the formulas of the given Variant. Backs {@code VariantService}'s delete guard, which must refuse to
     * remove a Variant that still has formulas before the {@code fk_formula_variant ... ON DELETE RESTRICT} constraint
     * surfaces the same refusal as an opaque integrity error.
     *
     * @param variantId the parent Variant id
     * @return the number of formulas under that Variant
     */
    long countByVariant_Id(UUID variantId);

    /**
     * Counts the formulas of every Variant of the given Project. Backs {@code ProjectService}'s delete guard: deleting
     * a project cascades to its variants, which {@code fk_formula_variant ... ON DELETE RESTRICT} refuses while any of
     * them still has a formula.
     *
     * @param projectId the Project id
     * @return the number of formulas under that Project's variants
     */
    long countByVariant_Project_Id(UUID projectId);

    /**
     * Counts the formulas of every given Variant in ONE grouped query, so a page of Variants costs one roundtrip rather
     * than one per row (MP-693 &sect;10.1(a)).
     *
     * <p>
     * Variants with no formulas produce <em>no row</em>, not a zero: {@code GROUP BY} has nothing to group. Callers
     * must therefore read the result through {@code Map#getOrDefault(id, 0)} rather than assume a key per Variant.
     *
     * <p>
     * Unlike the client-side join it replaces, this has no page to truncate - the count is exact whatever the size of
     * the {@code formula} table.
     *
     * @param variantIds the Variant ids of the current page; an empty collection is never passed - callers early-return
     * on an empty page
     * @return one row per Variant that has at least one formula
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.formula.VariantFormulaCount(
                   f.variant.id,
                   count(f))
            FROM Formula f
            WHERE f.variant.id IN :variantIds
            GROUP BY f.variant.id
            """)
    List<VariantFormulaCount> countByVariantIdIn(@Param("variantIds") Collection<UUID> variantIds);

    /**
     * Returns every formula of the given Variants as a flat projection, ordered so that the FIRST row seen for a
     * Variant is its latest formula (MP-693 &sect;10).
     *
     * <p>
     * Ordering, in full: {@code createdDate DESC, code DESC}, with NULL {@code createdDate} ranked <em>last</em>.
     *
     * <ul>
     * <li><b>{@code createdDate DESC}</b> - "latest" is purely chronological. A {@code VALIDATED_ACTIVE} formula never
     * outranks a newer {@code DEVELOPMENT} one (MP-693 AC5); status is carried, never ranked on.</li>
     * <li><b>{@code code DESC}</b> - two formulas of one Variant can share a {@code created_date}, and the frontend
     * stand-in this replaces broke that tie on code descending. Matching it keeps a Variant resolving to the same
     * formula before and after the flip.</li>
     * <li><b>NULLs last</b> - {@code created_date} is nullable by design ({@code AuditableEntity} plus the system-aware
     * listener leave audit columns NULL for system and bulk writes). PostgreSQL's {@code DESC} default is NULLS FIRST,
     * which would let an undated system-written formula outrank every real one, so the rank is made explicit with a
     * {@code CASE} expression rather than left to the dialect - this is also portable JPQL, unlike a {@code NULLS LAST}
     * clause.</li>
     * </ul>
     *
     * <p>
     * One query for the whole page: the caller groups by {@code variantId} and keeps the first row of each group, so
     * there is no per-Variant query and no page cap.
     *
     * <p>
     * The formulas search sorted by {@code createdDate} newest first uses this same order (MP-702), so that a Variant's
     * first search result is the formula reported here as its latest; {@code FormulaSpecificationTest} fails if the two
     * drift apart.
     *
     * @param variantIds the Variant ids of the current page; an empty collection is never passed - callers early-return
     * on an empty page
     * @return every formula of those Variants, ordered latest-first within each Variant
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.formula.VariantFormulaSummary(
                   f.variant.id,
                   f.id,
                   f.code,
                   f.name,
                   f.status.code,
                   f.createdDate)
            FROM Formula f
            WHERE f.variant.id IN :variantIds
            ORDER BY f.variant.id,
                     CASE WHEN f.createdDate IS NULL THEN 1 ELSE 0 END,
                     f.createdDate DESC,
                     f.code DESC
            """)
    List<VariantFormulaSummary> findLatestByVariantIdIn(@Param("variantIds") Collection<UUID> variantIds);
}
