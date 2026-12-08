package com.genericsoftware.regplatform.core.mapper.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.formula.PremixTreeNodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.InciEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the pre-mix tree mapping (MP-691 AC8), with NO database and no Spring context: the mapper is a pure
 * static utility over lines, site data and shares the caller already resolved, which is the point of it living in the
 * mapper layer rather than inside the service.
 *
 * <p>
 * The case this class exists for is {@link #toNodes_buildsEachSubtreeOnce_when_theHierarchyIsWide()}: a WIDE hierarchy,
 * where several lines of each level name the same sub-pre-mix. The records BUILT must be bounded by the distinct
 * {@code (formula, depth)} pairs rather than by the product of the per-level fan-out, while the tree the client
 * receives stays exactly the same shape - so the test asserts both figures, and the second one is what proves the
 * memoisation did not change the response.
 *
 * @see PremixTreeMapper
 * @since 1.0
 */
@DisplayName("PremixTreeMapper Unit Tests")
class PremixTreeMapperTest {

    /** The service's own ceiling, passed in rather than imported, exactly as the service passes it. */
    private static final int MAX_DEPTH = 5;

    /** Lines per formula AND sub-pre-mixes per level in the wide hierarchy - the fan-out F of the finding. */
    private static final int FAN_OUT = 5;

    private final Map<UUID, List<FormulaPhaseLine>> ingredientLines = new HashMap<>();
    private final Map<UUID, RawmaterialSiteDataResponse> siteDataByMaterial = new HashMap<>();
    private final Map<UUID, BigDecimal> shareByLineId = new HashMap<>();

    @Test
    @DisplayName("a leaf carries its material, its share, its site figures, its INCI names and its exclusion level")
    void toNodes_mapsALeaf_when_theLineReferencesARawMaterial() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        RawMaterial oil = material("Cheap oil");
        FormulaPhaseLine line = materialLine(base, oil, "60");
        line.setNotIncluded(true);
        line.setNotIncludedLevel(NotIncludedLevel.FINAL_FORMULA);
        givenSiteData(oil, "RM-1", "2.00", "EUR", "kg", "Olea Europaea Oil");

        List<PremixTreeNodeResponse> nodes = map(base);

        assertThat(nodes).hasSize(1);
        PremixTreeNodeResponse leaf = nodes.get(0);
        assertThat(leaf.nodeId()).isEqualTo(line.getId());
        assertThat(leaf.depth()).isEqualTo(1);
        assertThat(leaf.rawMaterialId()).isEqualTo(oil.getId());
        assertThat(leaf.premixFormulaId()).isNull();
        assertThat(leaf.name()).isEqualTo("Cheap oil");
        assertThat(leaf.inciNames()).containsExactly("Olea Europaea Oil");
        assertThat(leaf.percentInPremix()).isEqualByComparingTo("60");
        assertThat(leaf.rawMaterialSiteCode()).isEqualTo("RM-1");
        assertThat(leaf.pricePerKg()).isEqualByComparingTo("2.00");
        assertThat(leaf.currencyCode()).isEqualTo("EUR");
        assertThat(leaf.unitCode()).isEqualTo("kg");
        assertThat(leaf.notIncluded()).isTrue();
        assertThat(leaf.notIncludedLevel()).isEqualTo("FINAL_FORMULA");
        assertThat(leaf.children()).isEmpty();
    }

    @Test
    @DisplayName("a leaf with no row at the requested site carries four nulls and no INCI name")
    void toNodes_carriesNulls_when_theLeafHasNoSiteRow() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        materialLine(base, material("Unpriced wax"), null);

        PremixTreeNodeResponse leaf = map(base).get(0);

        assertThat(leaf.rawMaterialSiteCode()).isNull();
        assertThat(leaf.pricePerKg()).isNull();
        assertThat(leaf.currencyCode()).isNull();
        assertThat(leaf.unitCode()).isNull();
        assertThat(leaf.inciNames()).isEmpty();
        assertThat(leaf.notIncludedLevel()).isNull();
    }

    @Test
    @DisplayName("a nested pre-mix node carries no price and no INCI, and falls back to its CODE when it has no name")
    void toNodes_namesTheLevelByItsCode_when_theNestedPremixHasNoName() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        Formula nameless = premix("PMX-NESTED", null);
        premixLine(base, nameless, "40");
        materialLine(nameless, material("Dear extract"), "100");

        PremixTreeNodeResponse nested = map(base).get(0);

        assertThat(nested.premixFormulaId()).isEqualTo(nameless.getId());
        assertThat(nested.rawMaterialId()).isNull();
        assertThat(nested.name()).isEqualTo("PMX-NESTED");
        assertThat(nested.inciNames()).isEmpty();
        assertThat(nested.pricePerKg()).isNull();
        assertThat(nested.children()).hasSize(1);
        assertThat(nested.children().get(0).depth()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC15: a line with a stored percentage is served as typed and not as the QSP line")
    void toNodes_servesPercentageTyped_when_aPercentageIsStored() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        materialLine(base, material("Cheap oil"), "60");

        PremixTreeNodeResponse leaf = map(base).get(0);

        assertThat(leaf.percentageTyped()).isTrue();
        assertThat(leaf.qspLine()).isFalse();
        assertThat(leaf.percentInPremix()).isEqualByComparingTo("60");
    }

    @Test
    @DisplayName("AC15: a typed 0 % is served as typed, not as missing, while its share still reads 0")
    void toNodes_servesATypedZeroAsTyped_when_theStoredPercentageIsZero() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        materialLine(base, material("Trace fragrance"), "0");

        PremixTreeNodeResponse leaf = map(base).get(0);

        assertThat(leaf.percentageTyped()).isTrue();
        assertThat(leaf.percentInPremix()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("AC15: an empty percentage cell is served as not typed, with the same 0 share as a typed 0 %")
    void toNodes_servesNotTyped_when_theLineHasNoPercentage() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        materialLine(base, material("Forgotten wax"), null);

        PremixTreeNodeResponse leaf = map(base).get(0);

        assertThat(leaf.percentageTyped()).isFalse();
        assertThat(leaf.qspLine()).isFalse();
        assertThat(leaf.percentInPremix()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("AC15: the QSP line is served as the QSP line and as typed, whatever its stored percentage")
    void toNodes_flagsTheQspLine_when_theLineIsItsPremixsQspLine() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        materialLine(base, material("Cheap oil"), "60");
        FormulaPhaseLine qsp = qspLine(base, material("Aqua"), "40");

        List<PremixTreeNodeResponse> nodes = map(base);

        assertThat(nodes).extracting(PremixTreeNodeResponse::qspLine).containsExactly(false, true);
        assertThat(nodes.get(1).nodeId()).isEqualTo(qsp.getId());
        assertThat(nodes.get(1).percentageTyped()).isTrue();
        assertThat(nodes.get(1).percentInPremix()).isEqualByComparingTo("40");
    }

    @Test
    @DisplayName("AC15: the flags are read per line at every level, a nested pre-mix node included")
    void toNodes_servesTheFlagsAtEveryLevel_when_thePremixIsNested() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        Formula middle = premix("PMX-MIDDLE", "Middle");
        Formula inner = premix("PMX-INNER", "Inner");
        premixLine(base, middle, null);
        premixLine(middle, inner, "0");
        materialLine(middle, material("Untyped extract"), null);
        materialLine(inner, material("Typed zero"), "0");
        qspLine(inner, material("Aqua"), "100");

        PremixTreeNodeResponse middleNode = map(base).get(0);
        List<PremixTreeNodeResponse> depthTwo = middleNode.children();
        List<PremixTreeNodeResponse> depthThree = depthTwo.get(0).children();

        assertThat(middleNode.percentageTyped()).isFalse();
        assertThat(middleNode.qspLine()).isFalse();
        assertThat(depthTwo).extracting(PremixTreeNodeResponse::depth).containsOnly(2);
        assertThat(depthTwo).extracting(PremixTreeNodeResponse::percentageTyped).containsExactly(true, false);
        assertThat(depthTwo).extracting(PremixTreeNodeResponse::qspLine).containsExactly(false, false);
        assertThat(depthThree).extracting(PremixTreeNodeResponse::depth).containsOnly(3);
        assertThat(depthThree).extracting(PremixTreeNodeResponse::percentageTyped).containsExactly(true, true);
        assertThat(depthThree).extracting(PremixTreeNodeResponse::qspLine).containsExactly(false, true);
    }

    @Test
    @DisplayName("the walk stops at the depth limit: the node at the last level is served with no children")
    void toNodes_stopsAtTheDepthLimit_when_theDataNestsDeeper() {
        List<Formula> chain = new ArrayList<>();
        for (int level = 0; level <= MAX_DEPTH; level++) {
            chain.add(premix("PMX-LEVEL-" + level, "Level " + level));
        }
        for (int level = 0; level < MAX_DEPTH; level++) {
            premixLine(chain.get(level), chain.get(level + 1), "100");
        }

        List<PremixTreeNodeResponse> nodes = map(chain.get(0));

        PremixTreeNodeResponse deepest = deepestNode(nodes);
        assertThat(deepest.depth()).isEqualTo(MAX_DEPTH);
        assertThat(deepest.premixFormulaId()).isEqualTo(chain.get(MAX_DEPTH).getId());
        assertThat(deepest.children()).isEmpty();
    }

    @Test
    @DisplayName("a pre-mix met again ON ITS OWN PATH is served with no children, so data holding a loop still renders")
    void toNodes_expandsNothingTwiceOnOnePath_when_theDataHoldsALoop() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        Formula nested = premix("PMX-NESTED", "Nested");
        premixLine(base, nested, "100");
        premixLine(nested, base, "100");

        List<PremixTreeNodeResponse> nodes = map(base);

        PremixTreeNodeResponse nestedNode = nodes.get(0);
        assertThat(nestedNode.premixFormulaId()).isEqualTo(nested.getId());
        PremixTreeNodeResponse loopBack = nestedNode.children().get(0);
        assertThat(loopBack.premixFormulaId()).isEqualTo(base.getId());
        assertThat(loopBack.children()).isEmpty();
    }

    @Test
    @DisplayName("two lines naming the SAME pre-mix share one built subtree, with identical content")
    void toNodes_sharesTheSubtree_when_twoLinesNameTheSamePremix() {
        Formula base = premix("PMX-BASE-01", "Preservative base");
        Formula shared = premix("PMX-SHARED", "Shared base");
        premixLine(base, shared, "30");
        premixLine(base, shared, "20");
        materialLine(shared, material("Dear extract"), "100");

        List<PremixTreeNodeResponse> nodes = map(base);

        assertThat(nodes).hasSize(2);
        // The SAME list, not an equal copy: that is what bounds the records built, and the two nodes still differ in
        // their own share, which is what the client renders.
        assertThat(nodes.get(0).children()).isSameAs(nodes.get(1).children());
        assertThat(nodes.get(0).children().get(0).name()).isEqualTo("Dear extract");
        assertThat(nodes.get(0).percentInPremix()).isEqualByComparingTo("30");
        assertThat(nodes.get(1).percentInPremix()).isEqualByComparingTo("20");
    }

    @Test
    @DisplayName("F2: a WIDE hierarchy builds one subtree per (pre-mix, depth) pair, not one per referencing line")
    void toNodes_buildsEachSubtreeOnce_when_theHierarchyIsWide() {
        Formula root = premix("PMX-ROOT", "Root");
        List<Formula> second = premixLevel("B");
        List<Formula> third = premixLevel("C");
        List<Formula> fourth = premixLevel("D");
        linkEveryLineOf(List.of(root), second);
        linkEveryLineOf(second, third);
        linkEveryLineOf(third, fourth);
        fourth.forEach(formula -> {
            for (int line = 0; line < FAN_OUT; line++) {
                materialLine(formula, material("Leaf " + line), "20");
            }
        });

        List<PremixTreeNodeResponse> nodes = map(root);

        // The tree the client receives is unchanged - the product of the fan-out over four levels...
        int squared = FAN_OUT * FAN_OUT;
        assertThat(walkedNodes(nodes)).isEqualTo(FAN_OUT + squared + squared * FAN_OUT + squared * squared);
        // ...while the records BUILT are the lines of each distinct (formula, depth) pair: the root plus three levels
        // of FAN_OUT pre-mixes, FAN_OUT lines each. Without the memo this is the walked figure above.
        assertThat(distinctNodeInstances(nodes)).isEqualTo(FAN_OUT + 3 * squared);
        assertThat(ingredientLines).hasSize(1 + 3 * FAN_OUT);
    }

    // -----------------------------------------------------------------
    // Fixtures
    // -----------------------------------------------------------------

    private List<PremixTreeNodeResponse> map(Formula premix) {
        return PremixTreeMapper.toNodes(premix.getId(), ingredientLines, siteDataByMaterial, shareByLineId, MAX_DEPTH);
    }

    private List<Formula> premixLevel(String prefix) {
        List<Formula> level = new ArrayList<>();
        for (int index = 0; index < FAN_OUT; index++) {
            level.add(premix("PMX-" + prefix + index, prefix + index));
        }
        return level;
    }

    /** Gives every formula of {@code owners} one line per formula of {@code referenced} - the diamonds of the test. */
    private void linkEveryLineOf(List<Formula> owners, List<Formula> referenced) {
        owners.forEach(owner -> referenced.forEach(nested -> premixLine(owner, nested, "20")));
    }

    private static Formula premix(String code, String name) {
        return Formula.builder().id(UUID.randomUUID()).code(code).name(name).isPremix(true).build();
    }

    private static RawMaterial material(String commercialName) {
        return RawMaterial.builder().id(UUID.randomUUID()).commercialName(commercialName).build();
    }

    private FormulaPhaseLine materialLine(Formula owner, RawMaterial material, String share) {
        return addLine(owner, FormulaPhaseLine.builder().id(UUID.randomUUID()).formulaId(owner.getId())
                .rawMaterial(material).isQsp(false).notIncluded(false).build(), share);
    }

    private FormulaPhaseLine premixLine(Formula owner, Formula nested, String share) {
        return addLine(owner, FormulaPhaseLine.builder().id(UUID.randomUUID()).formulaId(owner.getId())
                .premixFormula(nested).isQsp(false).notIncluded(false).build(), share);
    }

    /**
     * The owner's QSP line. Its stored percentage is left {@code null}, as the grid leaves it, and {@code share} is the
     * {@code 100 - S} the service would have derived.
     */
    private FormulaPhaseLine qspLine(Formula owner, RawMaterial material, String share) {
        FormulaPhaseLine line = FormulaPhaseLine.builder().id(UUID.randomUUID()).formulaId(owner.getId())
                .rawMaterial(material).isQsp(true).notIncluded(false).build();
        ingredientLines.computeIfAbsent(owner.getId(), id -> new ArrayList<>()).add(line);
        shareByLineId.put(line.getId(), new BigDecimal(share));
        return line;
    }

    /**
     * Registers an ordinary line the way the service sees it: its stored percentage is {@code share}, {@code null} for
     * an empty cell, and the share map carries the figure {@code PremixCompositionMath} derives from it - the typed
     * value, or {@code 0} for an empty cell.
     */
    private FormulaPhaseLine addLine(Formula owner, FormulaPhaseLine line, String share) {
        line.setPercentage(share == null ? null : new BigDecimal(share));
        ingredientLines.computeIfAbsent(owner.getId(), id -> new ArrayList<>()).add(line);
        shareByLineId.put(line.getId(), share == null ? BigDecimal.ZERO : new BigDecimal(share));
        return line;
    }

    private void givenSiteData(RawMaterial material, String siteCode, String price, String currency, String unit,
            String... inciNames) {
        List<InciEntryResponse> inci = new ArrayList<>();
        for (String inciName : inciNames) {
            inci.add(new InciEntryResponse(UUID.randomUUID(), inciName, Map.of(), null));
        }
        siteDataByMaterial.put(material.getId(),
                new RawmaterialSiteDataResponse(material.getId(), material.getCommercialName(), siteCode, true, inci,
                        null, null, "ACTIVE", "#22C55E", price == null ? null : new BigDecimal(price), currency, unit,
                        null, null, List.of(), List.of()));
    }

    // -----------------------------------------------------------------
    // Assertions over the built tree
    // -----------------------------------------------------------------

    /** Every node the client sees, counting a shared subtree once per place it appears - the serialised figure. */
    private static int walkedNodes(List<PremixTreeNodeResponse> nodes) {
        return nodes.stream().mapToInt(node -> 1 + walkedNodes(node.children())).sum();
    }

    /** Every node OBJECT built, counting a shared subtree once - identity, because the record's equals is by value. */
    private static int distinctNodeInstances(List<PremixTreeNodeResponse> nodes) {
        Set<PremixTreeNodeResponse> built = Collections.newSetFromMap(new IdentityHashMap<>());
        collectInstances(nodes, built);
        return built.size();
    }

    private static void collectInstances(List<PremixTreeNodeResponse> nodes, Set<PremixTreeNodeResponse> built) {
        nodes.stream().filter(built::add).forEach(node -> collectInstances(node.children(), built));
    }

    private static PremixTreeNodeResponse deepestNode(List<PremixTreeNodeResponse> nodes) {
        PremixTreeNodeResponse node = nodes.get(0);
        return node.children().isEmpty() ? node : deepestNode(node.children());
    }
}
