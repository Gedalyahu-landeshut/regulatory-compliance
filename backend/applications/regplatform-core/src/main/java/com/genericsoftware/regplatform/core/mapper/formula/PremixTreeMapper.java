package com.genericsoftware.regplatform.core.mapper.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.formula.PremixTreeNodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.InciEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Static utility mapper for a pre-mix's ingredient tree (MP-691 AC8, AC9, AC-E1, AC-E2): {@link FormulaPhaseLine} to
 * {@link PremixTreeNodeResponse}, nested level by level.
 *
 * <p>
 * It is a mapper rather than a private method of the service because this is domain-to-DTO work, which is where this
 * codebase puts it - the same entity's {@code FormulaLineResponse} mapping sits next door in
 * {@link FormulaCompositionMapper}, the exclusion level's code comes from {@link FormulaCompositionMapper#toLevelCode}
 * rather than being written a second time, and being a pure static utility makes the whole tree unit-testable with no
 * database.
 *
 * <p>
 * <strong>It reads only what the caller hands it, and loads nothing.</strong> The lines of every formula the tree may
 * render, the leaves' site data and each line's share are resolved by the service in a bounded number of queries; this
 * class performs no lookup, no arithmetic and no refusal. The two AC15 flags, {@code percentageTyped} and
 * {@code qspLine}, are read straight off each line's own stored columns. The lines it is given are the INGREDIENT lines
 * only - an empty line is not an ingredient and contributes no node, which the service filters out before calling.
 *
 * <p>
 * <strong>A repeated reference is built ONCE.</strong> A sub-pre-mix named by several lines - "one preservative base
 * reused by two sub-pre-mixes is the normal case in this domain" - used to be re-expanded in full for every referencing
 * line, so the number of records built was the product of the per-level fan-out (roughly 111,000 at ten pre-mix lines
 * over four levels). The subtree of each distinct {@code (formula, depth)} pair is therefore memoised for the duration
 * of one call and shared by every node that references it, which bounds the records BUILT by the number of distinct
 * pairs. The served JSON is byte-identical: the same subtree is serialised once per referencing node either way, and
 * the client's node identity is path-based.
 *
 * <p>
 * Two guards survive the memo, and neither refuses anything - the depth and cycle rules are WRITE rules
 * ({@code FormulaCompositionService}): the walk stops at {@code maxDepth} levels, and a pre-mix met again on its own
 * path is served with no children so that pre-existing data holding a loop still renders. With such a loop the subtree
 * a pair expands to is the first one the walk met, which is a complete and finite rendering rather than the deepest
 * possible one; on the acyclic data the write rules allow, the memo changes nothing at all.
 *
 * @see FormulaCompositionMapper
 * @see PremixTreeNodeResponse
 * @since 1.0
 */
public final class PremixTreeMapper {

    /** The depth of the nodes that are the tree's own first level. */
    private static final int FIRST_DEPTH = 1;

    private PremixTreeMapper() {
    }

    /**
     * Maps a pre-mix's ingredient lines to the tree's nodes, each carrying its own nested children.
     *
     * <p>
     * The order is the composition's own - phase, then position - because that is the order the lines arrive in.
     *
     * <pre>
     * List&lt;PremixTreeNodeResponse&gt; nodes = PremixTreeMapper.toNodes(premixId, ingredientLines, siteData, shares, 5);
     * </pre>
     *
     * @param premixFormulaId the pre-mix the tree is read for; its own lines become the first level
     * @param ingredientLinesByFormula the INGREDIENT lines of every formula the tree may render, keyed by formula id
     * and in display order; empty lines must already be excluded
     * @param siteDataByMaterial each leaf raw material's data at the requested site, keyed by raw material id; a
     * material absent from it has no row at that site
     * @param shareByLineId each ingredient line's effective share inside its own pre-mix, keyed by LINE id - the
     * service's {@code PremixCompositionMath} figure, so a node's share can never contradict the total served beside it
     * @param maxDepth how many levels the walk may expand, the service's {@code MAX_PREMIX_DEPTH}
     * @return the first level's nodes, nested; empty when the pre-mix has no ingredient line
     */
    public static List<PremixTreeNodeResponse> toNodes(UUID premixFormulaId,
            Map<UUID, List<FormulaPhaseLine>> ingredientLinesByFormula,
            Map<UUID, RawmaterialSiteDataResponse> siteDataByMaterial, Map<UUID, BigDecimal> shareByLineId,
            int maxDepth) {
        TreeSource source =
                new TreeSource(ingredientLinesByFormula, siteDataByMaterial, shareByLineId, maxDepth, new HashMap<>());
        Set<UUID> onPath = new HashSet<>();
        onPath.add(premixFormulaId);
        return toNodes(premixFormulaId, FIRST_DEPTH, onPath, source);
    }

    /**
     * Builds one level, answering the memoised subtree when this {@code (formula, depth)} pair has already been built
     * in this call.
     */
    private static List<PremixTreeNodeResponse> toNodes(UUID formulaId, int depth, Set<UUID> onPath,
            TreeSource source) {
        SubtreeKey key = new SubtreeKey(formulaId, depth);
        List<PremixTreeNodeResponse> memoised = source.expanded().get(key);
        if (memoised != null) {
            return memoised;
        }
        List<PremixTreeNodeResponse> nodes = source.ingredientLinesByFormula().getOrDefault(formulaId, List.of())
                .stream().map(line -> toNode(line, depth, onPath, source)).toList();
        source.expanded().put(key, nodes);
        return nodes;
    }

    /** Builds one node: a raw-material leaf with its site figures, or a nested pre-mix with its own children. */
    private static PremixTreeNodeResponse toNode(FormulaPhaseLine line, int depth, Set<UUID> onPath,
            TreeSource source) {
        Formula premix = line.getPremixFormula();
        BigDecimal share = source.shareByLineId().get(line.getId());
        String levelCode = FormulaCompositionMapper.toLevelCode(line.getNotIncludedLevel());
        boolean qspLine = isQspLine(line);
        boolean percentageTyped = isPercentageTyped(line, qspLine);

        if (premix == null) {
            RawMaterial material = line.getRawMaterial();
            RawmaterialSiteDataResponse siteData = source.siteDataByMaterial().get(material.getId());
            return new PremixTreeNodeResponse(line.getId(), depth, material.getId(), null, material.getCommercialName(),
                    inciNames(siteData), share, percentageTyped, qspLine,
                    siteData == null ? null : siteData.rawMaterialSiteCode(),
                    siteData == null ? null : siteData.pricePerUnit(),
                    siteData == null ? null : siteData.currencyCode(), siteData == null ? null : siteData.unitCode(),
                    line.getNotIncluded(), levelCode, List.of());
        }
        return new PremixTreeNodeResponse(line.getId(), depth, null, premix.getId(), premixNodeName(premix), List.of(),
                share, percentageTyped, qspLine, null, null, null, null, line.getNotIncluded(), levelCode,
                childrenOf(premix.getId(), depth, onPath, source));
    }

    /** Whether the line is its own formula's QSP line; a {@code null} flag reads as an ordinary line. */
    private static boolean isQspLine(FormulaPhaseLine line) {
        return Boolean.TRUE.equals(line.getIsQsp());
    }

    /**
     * Whether the line's percentage is known rather than left empty (MP-691 AC15).
     *
     * <p>
     * An ordinary line answers from the stored column alone, so a typed {@code 0} is typed and only an empty cell is
     * not. The QSP line answers {@code true} whatever the column holds: its percentage is derived as {@code 100 - }
     * (sum of the others), the stored value is ignored on that line, and it is never "missing" - the over-filled case
     * is read from {@code percentInPremix}, not from this flag.
     */
    private static boolean isPercentageTyped(FormulaPhaseLine line, boolean qspLine) {
        return qspLine || line.getPercentage() != null;
    }

    /**
     * A nested pre-mix's own ingredients, or no children at all for a node at the depth limit and for a pre-mix already
     * on its own path. Neither case measures or refuses anything here.
     */
    private static List<PremixTreeNodeResponse> childrenOf(UUID premixFormulaId, int depth, Set<UUID> onPath,
            TreeSource source) {
        if (depth >= source.maxDepth() || onPath.contains(premixFormulaId)) {
            return List.of();
        }
        onPath.add(premixFormulaId);
        List<PremixTreeNodeResponse> children = toNodes(premixFormulaId, depth + 1, onPath, source);
        onPath.remove(premixFormulaId);
        return children;
    }

    /**
     * A nested pre-mix node's name: its own name, falling back to its CODE (design section 2.1 case 3).
     *
     * <p>
     * {@code formula.name} is nullable and a node carries no code of its own, so without the fallback a nested level
     * could render as nothing at all - and AC-E1 asks the reader to tell which level an ingredient belongs to. The
     * fallback is scoped to the NODE: {@code PremixTreeResponse.name} answers {@link FormulaMapper#NO_FORMULA_NAME}
     * like every other formula name this codebase serves, because that shape renders the code beside the name already.
     */
    private static String premixNodeName(Formula premix) {
        return premix.getName() == null || premix.getName().isBlank() ? premix.getCode() : premix.getName();
    }

    /**
     * A leaf's INCI names: the EU name of each substance of its ACTIVE composition, most concentrated first, flattened
     * to strings (design section 2.1 case 3).
     *
     * <p>
     * The order is the one {@code RawMaterialSiteDataService} already applies, so a (+) detail row and the raw-material
     * row above it list the same substances in the same order. There is no name-type parameter on the tree endpoint: a
     * nested pre-mix node is always {@code []}, because no combined INCI list is computed at any level (AC9).
     */
    private static List<String> inciNames(RawmaterialSiteDataResponse siteData) {
        return siteData == null ? List.of() : siteData.inci().stream().map(InciEntryResponse::euName).toList();
    }

    /**
     * Everything one {@code toNodes} call reads, carried together so the recursion stays readable.
     *
     * @param ingredientLinesByFormula the ingredient lines of every formula the tree may render
     * @param siteDataByMaterial the leaves' site data
     * @param shareByLineId each ingredient line's share inside its own pre-mix
     * @param maxDepth how many levels the walk may expand
     * @param expanded the call's ONE mutable member: the subtree already built for each {@code (formula, depth)} pair,
     * so a pre-mix referenced by several lines is built once and shared
     */
    private record TreeSource(Map<UUID, List<FormulaPhaseLine>> ingredientLinesByFormula,
            Map<UUID, RawmaterialSiteDataResponse> siteDataByMaterial, Map<UUID, BigDecimal> shareByLineId,
            int maxDepth, Map<SubtreeKey, List<PremixTreeNodeResponse>> expanded) {
    }

    /**
     * What identifies a subtree: the formula whose lines it holds and the depth it sits at. The depth is part of the
     * key because it is served on every node, so the same pre-mix reached at two depths is two different subtrees.
     *
     * @param formulaId the formula whose ingredient lines the subtree holds
     * @param depth the level those lines sit at
     */
    private record SubtreeKey(UUID formulaId, int depth) {
    }
}
