package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * The aggregated raw-material list of a screened formula (MP-727 AC2-AC4): one row per raw material, pre-mixes expanded
 * at every nesting level, "Not included" contributions removed, the survivors renormalised to 100.
 *
 * <p>
 * Pure and database-free: it reads only the lines and shares it is handed, which
 * {@link FormulaCompositionService#getScreeningRawMaterials(java.util.UUID)} loads and derives exactly as the pre-mix
 * tree does. The rules, applied in this order:
 *
 * <ol>
 * <li>Empty lines (neither a raw material nor a pre-mix) contribute nothing - they are absent from the ingredient lines
 * handed in.</li>
 * <li>Each line's share inside its own formula is its {@link PremixCompositionMath#effectiveShare effective share}: the
 * typed percentage, {@code 0} when none is typed, and {@code 100 - S} on the QSP line, not floored.</li>
 * <li>A pre-mix line is expanded recursively; a material inside it contributes {@code parent % x child % / 100} and
 * carries the codes of the pre-mixes it came through, outermost first.</li>
 * <li>A contribution's phase is its own line's phase when used directly, and the phase of the TOP-LEVEL line of the
 * screened formula when reached through a pre-mix, at any depth (PO decision C1).</li>
 * <li>"Not included" is inherited downwards and the strictest marker wins: {@code THIS_PREMIX} is stricter than
 * {@code FINAL_FORMULA}, which is stricter than included. A line marked with no level counts as {@code THIS_PREMIX}.
 * Exclusion is applied after expansion: an ordinary formula drops every marked contribution, a formula that is itself a
 * pre-mix drops only the {@code THIS_PREMIX} ones.</li>
 * <li>The survivors are renormalised: {@code contribution / survivingTotal x 100}. A surviving total of {@code 0} or
 * less yields no row at all.</li>
 * <li>Contributions of the same raw material are merged: shares summed unrounded, phases and pre-mix codes unioned in
 * first-appearance order. Each merged total is then rounded to 2 decimals HALF_UP, and rows are sorted by total
 * descending, then by commercial name ignoring case.</li>
 * </ol>
 *
 * <p>
 * Two guards bound the walk, and neither refuses anything - the depth and cycle rules are WRITE rules: a pre-mix is not
 * expanded beyond {@code maxPremixDepth} levels below the screened formula, nor when it is met again on its own path.
 * Such a pre-mix line contributes no row.
 *
 * @see FormulaCompositionService#getScreeningRawMaterials(java.util.UUID)
 * @see PremixCompositionMath
 * @since 1.0
 */
final class FormulaScreeningAggregator {

    /** The total the surviving contributions are renormalised to, and the percentage a whole formula represents. */
    private static final BigDecimal WHOLE = new BigDecimal("100");

    /** Decimals a row's total percentage is served with. */
    static final int TOTAL_SCALE = 2;

    /** Precision of the renormalisation division, far beyond the 2 decimals served. */
    private static final MathContext DIVISION = MathContext.DECIMAL128;

    /** Places a percentage is shifted by to become a fraction: {@code x % of y} is {@code x * y} shifted by 2. */
    private static final int PERCENT_PLACES = 2;

    /** A phase label that names no phase; omitted from a row's phases. */
    private static final String NO_PHASE = "";

    /** Commercial name served for a raw material whose name is not stored. */
    private static final String NO_COMMERCIAL_NAME = "";

    private FormulaScreeningAggregator() {
    }

    /**
     * One raw material of the screened formula, all its contributions merged.
     *
     * @param rawMaterialId the raw material
     * @param commercialName its commercial name, from its first contribution
     * @param totalPercentage its renormalised share, rounded to {@link #TOTAL_SCALE} decimals HALF_UP
     * @param phases its distinct non-empty phase labels, first-appearance order
     * @param viaPremixCodes the distinct pre-mix codes it came through, first-appearance order
     */
    record ScreenedRawMaterial(UUID rawMaterialId, String commercialName, BigDecimal totalPercentage,
            List<String> phases, List<String> viaPremixCodes) {
    }

    /**
     * Aggregates the screened formula's raw materials.
     *
     * @param formulaId the screened formula
     * @param ingredientLinesByFormula the FILLED lines of the screened formula and of every pre-mix the walk may
     * expand, keyed by formula id, each in display order; a formula absent from the map has no ingredient
     * @param shareByLineId each ingredient line's effective share inside its own formula, keyed by line id
     * @param isPremix whether the screened formula is itself a pre-mix
     * @param maxPremixDepth how many levels of pre-mix below the screened formula the walk may expand
     * @return one row per raw material, sorted by total descending then by commercial name; empty when nothing survives
     */
    static List<ScreenedRawMaterial> aggregate(UUID formulaId,
            Map<UUID, List<FormulaPhaseLine>> ingredientLinesByFormula, Map<UUID, BigDecimal> shareByLineId,
            boolean isPremix, int maxPremixDepth) {
        Set<UUID> onPath = new HashSet<>();
        onPath.add(formulaId);
        Walk walk = new Walk(ingredientLinesByFormula, shareByLineId, maxPremixDepth, onPath, new ArrayList<>());
        collect(walk, formulaId, Level.TOP);

        List<Contribution> kept = walk.into().stream().filter(contribution -> isKept(contribution, isPremix)).toList();
        BigDecimal survivingTotal = kept.stream().map(Contribution::share).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (survivingTotal.signum() <= 0) {
            return List.of();
        }
        return merge(kept).values().stream().map(row -> row.toRow(survivingTotal))
                .sorted(Comparator.comparing(ScreenedRawMaterial::totalPercentage).reversed()
                        .thenComparing(ScreenedRawMaterial::commercialName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /** Flattens one formula's ingredient lines into contributions, recursing into its pre-mix lines. */
    private static void collect(Walk walk, UUID formulaId, Level level) {
        for (FormulaPhaseLine line : walk.ingredientLinesByFormula().getOrDefault(formulaId, List.of())) {
            BigDecimal share = shareOfWhole(walk.shareByLineId().get(line.getId()), level.percentOfWhole());
            NotIncludedLevel exclusion = strictest(level.exclusion(), ownExclusion(line));
            String phase = level.topPhase() == null ? phaseLabel(line.getPhase()) : level.topPhase();
            Formula premix = line.getPremixFormula();
            if (premix != null) {
                expand(walk, premix, new Level(share, appended(level.route(), premix.getCode()), phase, exclusion,
                        level.depth() + 1));
            } else {
                RawMaterial material = line.getRawMaterial();
                walk.into().add(new Contribution(material.getId(), commercialName(material), share, phase,
                        level.route(), exclusion));
            }
        }
    }

    /** Expands a pre-mix line's own composition, unless the depth cap or the cycle guard stops it. */
    private static void expand(Walk walk, Formula premix, Level level) {
        if (level.depth() > walk.maxPremixDepth() || walk.onPath().contains(premix.getId())) {
            return;
        }
        walk.onPath().add(premix.getId());
        collect(walk, premix.getId(), level);
        walk.onPath().remove(premix.getId());
    }

    /** Merges contributions per raw material, in first-appearance order. */
    private static Map<UUID, MergedRow> merge(List<Contribution> kept) {
        Map<UUID, MergedRow> rows = new LinkedHashMap<>();
        kept.forEach(contribution -> rows
                .computeIfAbsent(contribution.rawMaterialId(), id -> new MergedRow(id, contribution.commercialName()))
                .add(contribution));
        return rows;
    }

    /**
     * Whether a contribution survives the "Not included" rule: on a pre-mix every contribution but the
     * {@code THIS_PREMIX} ones, on an ordinary formula only the unmarked ones.
     */
    private static boolean isKept(Contribution contribution, boolean isPremix) {
        return isPremix ? contribution.exclusion() != NotIncludedLevel.THIS_PREMIX : contribution.exclusion() == null;
    }

    /**
     * A line's own exclusion: {@code null} when included, its level when marked, and {@code THIS_PREMIX} - the
     * strictest - when marked with no level, which only legacy data holds.
     */
    private static NotIncludedLevel ownExclusion(FormulaPhaseLine line) {
        if (!Boolean.TRUE.equals(line.getNotIncluded())) {
            return null;
        }
        return line.getNotIncludedLevel() == null ? NotIncludedLevel.THIS_PREMIX : line.getNotIncludedLevel();
    }

    /** The stricter of two exclusions; {@code null} means included and is the weakest. */
    private static NotIncludedLevel strictest(NotIncludedLevel inherited, NotIncludedLevel own) {
        if (inherited == NotIncludedLevel.THIS_PREMIX || own == NotIncludedLevel.THIS_PREMIX) {
            return NotIncludedLevel.THIS_PREMIX;
        }
        return inherited != null ? inherited : own;
    }

    /** {@code shareInOwnFormula %} of a level that is itself {@code percentOfWhole %} of the screened formula. */
    private static BigDecimal shareOfWhole(BigDecimal shareInOwnFormula, BigDecimal percentOfWhole) {
        return shareInOwnFormula.multiply(percentOfWhole).movePointLeft(PERCENT_PLACES);
    }

    private static List<String> appended(List<String> route, String code) {
        return Stream.concat(route.stream(), Stream.of(code)).toList();
    }

    private static String phaseLabel(FormulaPhase phase) {
        return phase == null || phase.getLabel() == null ? NO_PHASE : phase.getLabel();
    }

    private static String commercialName(RawMaterial material) {
        return material.getCommercialName() == null ? NO_COMMERCIAL_NAME : material.getCommercialName();
    }

    /**
     * Where the walk stands: the level's share of the screened formula as a percentage, the pre-mix route to it, the
     * top-level line's phase ({@code null} at the top level, where each line speaks for itself), the exclusion
     * inherited from the containing pre-mixes ({@code null} when included) and how many pre-mix levels deep it is.
     */
    private record Level(BigDecimal percentOfWhole, List<String> route, String topPhase, NotIncludedLevel exclusion,
            int depth) {

        /** The screened formula itself. */
        static final Level TOP = new Level(WHOLE, List.of(), null, null, 0);
    }

    /**
     * What one aggregation reads, plus its two mutable members: the formulas on the current path (the cycle guard) and
     * the contributions collected so far.
     */
    private record Walk(Map<UUID, List<FormulaPhaseLine>> ingredientLinesByFormula, Map<UUID, BigDecimal> shareByLineId,
            int maxPremixDepth, Set<UUID> onPath, List<Contribution> into) {
    }

    /** One raw material's contribution from one line, before merging; {@code share} is a percentage of the whole. */
    private record Contribution(UUID rawMaterialId, String commercialName, BigDecimal share, String phase,
            List<String> viaPremixCodes, NotIncludedLevel exclusion) {
    }

    /** One raw material's contributions being merged: the unrounded sum and the ordered unions. */
    private static final class MergedRow {

        private final UUID rawMaterialId;
        private final String commercialName;
        private final Set<String> phases = new LinkedHashSet<>();
        private final Set<String> viaPremixCodes = new LinkedHashSet<>();
        private BigDecimal sum = BigDecimal.ZERO;

        private MergedRow(UUID rawMaterialId, String commercialName) {
            this.rawMaterialId = rawMaterialId;
            this.commercialName = commercialName;
        }

        private MergedRow add(Contribution contribution) {
            sum = sum.add(contribution.share());
            if (!NO_PHASE.equals(contribution.phase())) {
                phases.add(contribution.phase());
            }
            viaPremixCodes.addAll(contribution.viaPremixCodes());
            return this;
        }

        private ScreenedRawMaterial toRow(BigDecimal survivingTotal) {
            BigDecimal total =
                    sum.multiply(WHOLE).divide(survivingTotal, DIVISION).setScale(TOTAL_SCALE, RoundingMode.HALF_UP);
            return new ScreenedRawMaterial(rawMaterialId, commercialName, total, List.copyOf(phases),
                    List.copyOf(viaPremixCodes));
        }
    }
}
