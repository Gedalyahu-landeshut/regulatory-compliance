package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.service.formula.FormulaScreeningAggregator.ScreenedRawMaterial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FormulaScreeningAggregator} - the MP-727 aggregation rules, ported from the frontend's
 * {@code screening-aggregation.ts}.
 *
 * <p>
 * The input is derived exactly as the service derives it - {@link FormulaCompositionService#ingredientLinesByFormula}
 * then {@link FormulaCompositionService#sharesByLine} - so empty lines and QSP shares go through the real arithmetic.
 */
@DisplayName("FormulaScreeningAggregator Unit Tests")
class FormulaScreeningAggregatorTest {

    private static final int MAX_DEPTH = FormulaCompositionService.MAX_PREMIX_DEPTH;

    private final Map<UUID, List<FormulaPhaseLine>> linesByFormula = new HashMap<>();
    private UUID rootId;
    private RawMaterial water;
    private RawMaterial oil;
    private RawMaterial glycerin;

    @BeforeEach
    void setUp() {
        rootId = UUID.randomUUID();
        water = material("Aqua");
        oil = material("Olive oil");
        glycerin = material("Glycerin");
    }

    // ---------------------------------------------------------------- fixtures

    private static RawMaterial material(String name) {
        return RawMaterial.builder().id(UUID.randomUUID()).commercialName(name).build();
    }

    private static Formula premix(String code) {
        return Formula.builder().id(UUID.randomUUID()).code(code).isPremix(true).build();
    }

    private static FormulaPhase phase(UUID owner, String label) {
        return FormulaPhase.builder().id(UUID.randomUUID()).formulaId(owner).label(label).sortOrder(0).build();
    }

    private static FormulaPhaseLine materialLine(UUID owner, String phaseLabel, RawMaterial material,
            String percentage) {
        return FormulaPhaseLine.builder().id(UUID.randomUUID()).formulaId(owner).phase(phase(owner, phaseLabel))
                .rawMaterial(material).percentage(percentage == null ? null : new BigDecimal(percentage)).isQsp(false)
                .notIncluded(false).sortOrder(0).build();
    }

    private static FormulaPhaseLine qspLine(UUID owner, String phaseLabel, RawMaterial material) {
        FormulaPhaseLine line = materialLine(owner, phaseLabel, material, null);
        line.setIsQsp(true);
        return line;
    }

    private static FormulaPhaseLine premixLine(UUID owner, String phaseLabel, Formula premix, String percentage) {
        return FormulaPhaseLine.builder().id(UUID.randomUUID()).formulaId(owner).phase(phase(owner, phaseLabel))
                .premixFormula(premix).percentage(new BigDecimal(percentage)).isQsp(false).notIncluded(false)
                .sortOrder(0).build();
    }

    /** A line created but never filled: no raw material, no pre-mix - possibly with a percentage typed. */
    private static FormulaPhaseLine emptyLine(UUID owner, String percentage) {
        return materialLine(owner, "A", null, percentage);
    }

    /** Marks a line "Not included" at the given level ({@code null} = ticked with no level). */
    private static FormulaPhaseLine notIncluded(FormulaPhaseLine line, NotIncludedLevel level) {
        line.setNotIncluded(true);
        line.setNotIncludedLevel(level);
        return line;
    }

    private void compose(UUID owner, FormulaPhaseLine... lines) {
        linesByFormula.put(owner, List.of(lines));
    }

    private List<ScreenedRawMaterial> aggregate(boolean isPremix) {
        Map<UUID, List<FormulaPhaseLine>> ingredients =
                FormulaCompositionService.ingredientLinesByFormula(linesByFormula);
        return FormulaScreeningAggregator.aggregate(rootId, ingredients,
                FormulaCompositionService.sharesByLine(ingredients), isPremix, MAX_DEPTH);
    }

    private static ScreenedRawMaterial rowOf(List<ScreenedRawMaterial> rows, RawMaterial material) {
        return rows.stream().filter(row -> row.rawMaterialId().equals(material.getId())).findFirst().orElseThrow();
    }

    private static List<String> names(List<ScreenedRawMaterial> rows) {
        return rows.stream().map(ScreenedRawMaterial::commercialName).toList();
    }

    // ---------------------------------------------------------------- tests

    @Nested
    @DisplayName("expansion and merge")
    class ExpansionAndMerge {

        @Test
        @DisplayName("AC2/AC3: a material used directly and inside a pre-mix is ONE row, its shares summed")
        void aggregate_mergesDirectAndViaPremix_when_aMaterialIsUsedBothWays() {
            Formula emulse = premix("PX-EMULSE");
            compose(rootId, materialLine(rootId, "A", water, "60"), premixLine(rootId, "B", emulse, "40"));
            compose(emulse.getId(), materialLine(emulse.getId(), "A", water, "50"),
                    materialLine(emulse.getId(), "A", oil, "50"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).hasSize(2);
            ScreenedRawMaterial waterRow = rows.get(0);
            assertThat(waterRow.rawMaterialId()).isEqualTo(water.getId());
            assertThat(waterRow.commercialName()).isEqualTo("Aqua");
            assertThat(waterRow.totalPercentage()).isEqualTo(new BigDecimal("80.00"));
            assertThat(waterRow.phases()).containsExactly("A", "B");
            assertThat(waterRow.viaPremixCodes()).containsExactly("PX-EMULSE");
            ScreenedRawMaterial oilRow = rows.get(1);
            assertThat(oilRow.totalPercentage()).isEqualTo(new BigDecimal("20.00"));
            assertThat(oilRow.phases()).containsExactly("B");
            assertThat(oilRow.viaPremixCodes()).containsExactly("PX-EMULSE");
        }

        @Test
        @DisplayName("AC3: a material two levels down carries the whole route, outermost first, and parent% x child%/100")
        void aggregate_carriesTheFullRoute_when_premixesNest() {
            Formula outer = premix("PX-OUTER");
            Formula inner = premix("PX-INNER");
            compose(rootId, materialLine(rootId, "A", water, "50"), premixLine(rootId, "B", outer, "50"));
            compose(outer.getId(), materialLine(outer.getId(), "C", glycerin, "60"),
                    premixLine(outer.getId(), "C", inner, "40"));
            compose(inner.getId(), materialLine(inner.getId(), "D", oil, "100"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rowOf(rows, glycerin).totalPercentage()).isEqualByComparingTo("30");
            assertThat(rowOf(rows, glycerin).viaPremixCodes()).containsExactly("PX-OUTER");
            assertThat(rowOf(rows, oil).totalPercentage()).isEqualByComparingTo("20");
            assertThat(rowOf(rows, oil).viaPremixCodes()).containsExactly("PX-OUTER", "PX-INNER");
            assertThat(rowOf(rows, water).viaPremixCodes()).isEmpty();
        }

        @Test
        @DisplayName("C1: a material reached through pre-mixes takes the TOP-LEVEL line's phase, never an inner one")
        void aggregate_usesTheTopLevelPhase_when_aMaterialIsReachedThroughPremixes() {
            Formula outer = premix("PX-OUTER");
            Formula inner = premix("PX-INNER");
            compose(rootId, premixLine(rootId, "B", outer, "100"));
            compose(outer.getId(), premixLine(outer.getId(), "C", inner, "100"));
            compose(inner.getId(), materialLine(inner.getId(), "D", oil, "100"));

            assertThat(aggregate(false).get(0).phases()).containsExactly("B");
        }

        @Test
        @DisplayName("an empty phase label is omitted, and an inner phase never stands in for an empty top-level one")
        void aggregate_omitsTheEmptyPhase_when_theTopLevelLineHasNoPhase() {
            Formula px = premix("PX-1");
            compose(rootId, materialLine(rootId, "", water, "50"), premixLine(rootId, "", px, "50"));
            compose(px.getId(), materialLine(px.getId(), "A", oil, "100"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rowOf(rows, water).phases()).isEmpty();
            assertThat(rowOf(rows, oil).phases()).isEmpty();
        }

        @Test
        @DisplayName("a pre-mix shared by two pre-mixes (a diamond) is expanded on both paths - it is not a cycle")
        void aggregate_expandsBothPaths_when_aPremixIsSharedByTwoPremixes() {
            Formula left = premix("PX-LEFT");
            Formula right = premix("PX-RIGHT");
            Formula base = premix("PX-BASE");
            compose(rootId, premixLine(rootId, "A", left, "50"), premixLine(rootId, "B", right, "50"));
            compose(left.getId(), premixLine(left.getId(), "A", base, "100"));
            compose(right.getId(), premixLine(right.getId(), "A", base, "100"));
            compose(base.getId(), materialLine(base.getId(), "A", oil, "100"));

            ScreenedRawMaterial row = aggregate(false).get(0);

            assertThat(row.totalPercentage()).isEqualByComparingTo("100");
            assertThat(row.phases()).containsExactly("A", "B");
            assertThat(row.viaPremixCodes()).containsExactly("PX-LEFT", "PX-BASE", "PX-RIGHT");
        }

        @Test
        @DisplayName("AC2: an empty line is ignored, including a percentage typed into it, and does not move the QSP")
        void aggregate_ignoresEmptyLines_when_oneCarriesAPercentage() {
            compose(rootId, materialLine(rootId, "A", water, "50"), emptyLine(rootId, "30"), qspLine(rootId, "A", oil));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).hasSize(2);
            assertThat(rowOf(rows, water).totalPercentage()).isEqualByComparingTo("50");
            assertThat(rowOf(rows, oil).totalPercentage()).isEqualByComparingTo("50");
        }
    }

    @Nested
    @DisplayName("QSP")
    class Qsp {

        @Test
        @DisplayName("AC2: the QSP line counts as 100 - the other lines, at the top level and inside a pre-mix")
        void aggregate_derivesQspPerLevel_when_bothLevelsHaveOne() {
            RawMaterial aqua = material("Aqua pura");
            Formula px = premix("PX-1");
            compose(rootId, materialLine(rootId, "A", oil, "30"), premixLine(rootId, "B", px, "20"),
                    qspLine(rootId, "A", water));
            compose(px.getId(), materialLine(px.getId(), "A", glycerin, "40"), qspLine(px.getId(), "A", aqua));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(names(rows)).containsExactly("Aqua", "Olive oil", "Aqua pura", "Glycerin");
            assertThat(rowOf(rows, water).totalPercentage()).isEqualByComparingTo("50");
            assertThat(rowOf(rows, oil).totalPercentage()).isEqualByComparingTo("30");
            assertThat(rowOf(rows, aqua).totalPercentage()).isEqualByComparingTo("12");
            assertThat(rowOf(rows, glycerin).totalPercentage()).isEqualByComparingTo("8");
        }
    }

    @Nested
    @DisplayName("Not included")
    class NotIncluded {

        @Test
        @DisplayName("AC4: a pre-mix line marked Not included hides everything inside it")
        void aggregate_hidesThePremixContents_when_thePremixLineIsNotIncluded() {
            Formula px = premix("PX-1");
            compose(rootId, materialLine(rootId, "A", water, "90"),
                    notIncluded(premixLine(rootId, "B", px, "10"), null));
            compose(px.getId(), materialLine(px.getId(), "A", oil, "100"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).hasSize(1);
            assertThat(rows.get(0).rawMaterialId()).isEqualTo(water.getId());
            assertThat(rows.get(0).totalPercentage()).isEqualByComparingTo("100");
        }

        @Test
        @DisplayName("AC4: a FINAL_FORMULA line is kept when the screened formula is a pre-mix")
        void aggregate_keepsFinalFormulaLines_when_theFormulaIsAPremix() {
            compose(rootId, materialLine(rootId, "A", water, "80"),
                    notIncluded(materialLine(rootId, "A", oil, "20"), NotIncludedLevel.FINAL_FORMULA));

            List<ScreenedRawMaterial> rows = aggregate(true);

            assertThat(rows).hasSize(2);
            assertThat(rowOf(rows, oil).totalPercentage()).isEqualByComparingTo("20");
        }

        @Test
        @DisplayName("AC4: a FINAL_FORMULA line is dropped when the screened formula is not a pre-mix")
        void aggregate_dropsFinalFormulaLines_when_theFormulaIsNotAPremix() {
            compose(rootId, materialLine(rootId, "A", water, "80"),
                    notIncluded(materialLine(rootId, "A", oil, "20"), NotIncludedLevel.FINAL_FORMULA));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).extracting(ScreenedRawMaterial::rawMaterialId).containsExactly(water.getId());
            assertThat(rows.get(0).totalPercentage()).isEqualByComparingTo("100");
        }

        @Test
        @DisplayName("AC4: a FINAL_FORMULA line inside a used pre-mix is dropped from an ordinary formula, at any depth")
        void aggregate_dropsANestedFinalFormulaLine_when_theFormulaIsNotAPremix() {
            Formula px = premix("PX-1");
            compose(rootId, materialLine(rootId, "A", water, "50"), premixLine(rootId, "B", px, "50"));
            compose(px.getId(), materialLine(px.getId(), "A", glycerin, "50"),
                    notIncluded(materialLine(px.getId(), "A", oil, "50"), NotIncludedLevel.FINAL_FORMULA));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).extracting(ScreenedRawMaterial::rawMaterialId).containsExactly(water.getId(),
                    glycerin.getId());
        }

        @Test
        @DisplayName("strictest wins: a FINAL_FORMULA line inside a THIS_PREMIX pre-mix is dropped from a pre-mix formula")
        void aggregate_inheritsTheStricterMarker_when_aContainingPremixIsThisPremix() {
            Formula px = premix("PX-1");
            compose(rootId, materialLine(rootId, "A", water, "50"),
                    notIncluded(premixLine(rootId, "B", px, "50"), NotIncludedLevel.THIS_PREMIX));
            compose(px.getId(), notIncluded(materialLine(px.getId(), "A", oil, "100"), NotIncludedLevel.FINAL_FORMULA));

            List<ScreenedRawMaterial> rows = aggregate(true);

            assertThat(rows).extracting(ScreenedRawMaterial::rawMaterialId).containsExactly(water.getId());
        }

        @Test
        @DisplayName("a line marked Not included with no level counts as THIS_PREMIX, so a pre-mix formula drops it too")
        void aggregate_treatsANullLevelAsThisPremix_when_theFormulaIsAPremix() {
            compose(rootId, materialLine(rootId, "A", water, "80"),
                    notIncluded(materialLine(rootId, "A", oil, "20"), null));

            List<ScreenedRawMaterial> rows = aggregate(true);

            assertThat(rows).extracting(ScreenedRawMaterial::rawMaterialId).containsExactly(water.getId());
        }
    }

    @Nested
    @DisplayName("renormalisation, rounding and order")
    class RenormalisationAndOrder {

        @Test
        @DisplayName("AC4: the survivors are renormalised to 100")
        void aggregate_renormalisesTheSurvivors_when_aLineIsExcluded() {
            compose(rootId, materialLine(rootId, "A", water, "60"),
                    notIncluded(materialLine(rootId, "A", oil, "20"), null), materialLine(rootId, "A", glycerin, "20"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rowOf(rows, water).totalPercentage()).isEqualByComparingTo("75");
            assertThat(rowOf(rows, glycerin).totalPercentage()).isEqualByComparingTo("25");
        }

        @Test
        @DisplayName("every line excluded yields no row at all, rather than rows of zero")
        void aggregate_returnsNoRow_when_everythingIsExcluded() {
            compose(rootId, notIncluded(materialLine(rootId, "A", water, "100"), null));

            assertThat(aggregate(false)).isEmpty();
        }

        @Test
        @DisplayName("a surviving total of 0 yields no row, never a division by zero")
        void aggregate_returnsNoRow_when_theSurvivingTotalIsZero() {
            compose(rootId, materialLine(rootId, "A", water, null), materialLine(rootId, "A", oil, "0"));

            assertThat(aggregate(false)).isEmpty();
        }

        @Test
        @DisplayName("a formula with no line yields no row")
        void aggregate_returnsNoRow_when_theFormulaHasNoLines() {
            assertThat(aggregate(false)).isEmpty();
        }

        @Test
        @DisplayName("each merged total is rounded to 2 decimals HALF_UP, independently of the others")
        void aggregate_roundsHalfUp_when_aTotalEndsInFive() {
            compose(rootId, materialLine(rootId, "A", water, "12.345"), materialLine(rootId, "A", oil, "87.655"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rowOf(rows, water).totalPercentage()).isEqualTo(new BigDecimal("12.35"));
            assertThat(rowOf(rows, oil).totalPercentage()).isEqualTo(new BigDecimal("87.66"));
        }

        @Test
        @DisplayName("a merged row is rounded once, on its unrounded sum")
        void aggregate_roundsTheMergedSum_when_aMaterialHasSeveralContributions() {
            Formula px = premix("PX-1");
            // Water: 10.004 directly + 50 % x 20.008 = 10.004 through the pre-mix. Rounding each contribution first
            // would give 10.00 + 10.00 = 20.00; rounding the sum 20.008 gives 20.01.
            compose(rootId, materialLine(rootId, "A", water, "10.004"), premixLine(rootId, "A", px, "50"),
                    materialLine(rootId, "A", oil, "39.996"));
            compose(px.getId(), materialLine(px.getId(), "A", water, "20.008"),
                    materialLine(px.getId(), "A", glycerin, "79.992"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rowOf(rows, water).totalPercentage()).isEqualTo(new BigDecimal("20.01"));
            assertThat(rowOf(rows, oil).totalPercentage()).isEqualTo(new BigDecimal("40.00"));
            assertThat(rowOf(rows, glycerin).totalPercentage()).isEqualTo(new BigDecimal("40.00"));
        }

        @Test
        @DisplayName("AC2: rows are sorted by total descending, ties broken on the commercial name ignoring case")
        void aggregate_sortsByTotalThenName_when_twoRowsTie() {
            RawMaterial beta = material("Beta");
            RawMaterial alpha = material("alpha");
            compose(rootId, materialLine(rootId, "A", beta, "25"), materialLine(rootId, "A", water, "50"),
                    materialLine(rootId, "A", alpha, "25"));

            assertThat(names(aggregate(false))).containsExactly("Aqua", "alpha", "Beta");
        }
    }

    @Nested
    @DisplayName("walk guards")
    class WalkGuards {

        @Test
        @DisplayName("a chain MAX_PREMIX_DEPTH pre-mixes deep below the screened formula is expanded to its deepest level")
        void aggregate_reachesTheDeepestLevel_when_theChainIsAtTheCap() {
            UUID owner = rootId;
            List<Formula> chain = new ArrayList<>();
            for (int level = 1; level <= MAX_DEPTH; level++) {
                Formula px = premix("PX-" + level);
                compose(owner, premixLine(owner, "A", px, "100"));
                chain.add(px);
                owner = px.getId();
            }
            compose(owner, materialLine(owner, "A", oil, "100"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).extracting(ScreenedRawMaterial::rawMaterialId).containsExactly(oil.getId());
            assertThat(rows.get(0).viaPremixCodes()).hasSize(MAX_DEPTH);
        }

        @Test
        @DisplayName("a pre-mix beyond the cap is not expanded and contributes no row; nothing is refused")
        void aggregate_stopsAtTheCap_when_theDataNestsDeeper() {
            UUID owner = rootId;
            for (int level = 1; level <= MAX_DEPTH + 1; level++) {
                Formula px = premix("PX-" + level);
                compose(owner, materialLine(owner, "A", water, "50"), premixLine(owner, "A", px, "50"));
                owner = px.getId();
            }
            compose(owner, materialLine(owner, "A", oil, "100"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).extracting(ScreenedRawMaterial::rawMaterialId).containsExactly(water.getId());
        }

        @Test
        @DisplayName("a pre-mix met again on its own path is not expanded, so a cycle in the data terminates")
        void aggregate_terminates_when_theDataHoldsACycle() {
            Formula px = premix("PX-LOOP");
            compose(rootId, premixLine(rootId, "A", px, "100"));
            compose(px.getId(), materialLine(px.getId(), "A", oil, "50"), premixLine(px.getId(), "A", px, "50"));

            List<ScreenedRawMaterial> rows = aggregate(false);

            assertThat(rows).extracting(ScreenedRawMaterial::rawMaterialId).containsExactly(oil.getId());
            assertThat(rows.get(0).totalPercentage()).isEqualByComparingTo("100");
        }
    }
}
