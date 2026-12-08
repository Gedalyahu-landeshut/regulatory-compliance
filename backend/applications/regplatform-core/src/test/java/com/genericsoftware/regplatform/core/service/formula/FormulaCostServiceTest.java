package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.dto.formula.PremixTreeNodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.repository.formula.FormulaCostLineRow;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostService.CostPerKg;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSiteDataService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * One test per case of the formula editor's cost footer ({@code estimateCost} / {@code premixLinePricePerKg} in
 * {@code composition-math.ts}), each with its expected figure computed by hand in the test's comment.
 *
 * <p>
 * Most cases are built so that getting the exclusion wrong changes the answer - typically an excluded line in another
 * currency that would otherwise flip the majority currency - rather than only asserting a figure that a bug could reach
 * by accident.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FormulaCostService Unit Tests")
class FormulaCostServiceTest {

    private static final UUID FORMULA = UUID.randomUUID();
    private static final UUID SITE = UUID.randomUUID();
    private static final BigDecimal REFERENCE_WEIGHT_G = new BigDecimal("100.000");
    private static final String KG = "kg";

    @Mock
    private FormulaPhaseLineRepository lineRepository;

    @Mock
    private RawMaterialSiteDataService siteDataService;

    @Mock
    private FormulaCompositionService compositionService;

    @InjectMocks
    private FormulaCostService service;

    private final List<RawmaterialSiteDataResponse> siteData = new ArrayList<>();

    // ── builders ───────────────────────────────────────────────────────────────────────────────────────────────────

    private static BigDecimal dec(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    /** A raw-material line of {@link #FORMULA}, registering its site data (code "C") when a price is given. */
    private FormulaCostLineRow rawLine(String percent, String price, String currency, String unit) {
        UUID rawMaterialId = UUID.randomUUID();
        siteData.add(site(rawMaterialId, "C", price, currency, unit));
        return new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, rawMaterialId, null, dec(percent), false);
    }

    private FormulaCostLineRow qspLine(String price, String currency) {
        UUID rawMaterialId = UUID.randomUUID();
        siteData.add(site(rawMaterialId, "C", price, currency, KG));
        return new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, rawMaterialId, null, null, true);
    }

    private static FormulaCostLineRow premixLine(UUID premixId, String percent) {
        return new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, null, premixId, dec(percent), false);
    }

    private static RawmaterialSiteDataResponse site(UUID rawMaterialId, String siteCode, String price, String currency,
            String unit) {
        return new RawmaterialSiteDataResponse(rawMaterialId, "Material", siteCode, true, List.of(), null, null, null,
                null, dec(price), currency, unit, null, null, List.of(), List.of());
    }

    private static PremixTreeNodeResponse leaf(String percent, String price, String currency, String unit) {
        return new PremixTreeNodeResponse(UUID.randomUUID(), 1, UUID.randomUUID(), null, "Leaf", List.of(),
                dec(percent), true, false, "C", dec(price), currency, unit, false, null, List.of());
    }

    private static PremixTreeNodeResponse nested(String percent, PremixTreeNodeResponse... children) {
        return new PremixTreeNodeResponse(UUID.randomUUID(), 1, null, UUID.randomUUID(), "Nested", List.of(),
                dec(percent), true, false, null, null, null, null, false, null, Arrays.asList(children));
    }

    /** Answers the one batched tree read with this pre-mix's first-level nodes at {@link #SITE}. */
    private void stubPremix(UUID premixId, PremixTreeNodeResponse... nodes) {
        when(compositionService.findPremixTreeNodes(Map.of(SITE, Set.of(premixId))))
                .thenReturn(Map.of(SITE, Map.of(premixId, Arrays.asList(nodes))));
    }

    private void stubLines(FormulaCostLineRow... lines) {
        when(lineRepository.findCostLinesByFormulaIdIn(List.of(FORMULA))).thenReturn(Arrays.asList(lines));
    }

    private void stubSiteData() {
        when(siteDataService.findSiteData(anyList(), eq(SITE))).thenReturn(siteData);
    }

    private CostPerKg estimate() {
        return service.estimateCostPerKg(List.of(FORMULA)).get(FORMULA);
    }

    /**
     * The amount is compared by value: it is {@code BigDecimal.valueOf} of the footer's double ({@code 2.0}, not
     * {@code 2.00}), so it has no fixed scale. Exact agreement with the footer is {@link FormulaCostParityTest}'s job.
     */
    private static void assertCost(CostPerKg cost, String amount, String currency) {
        assertThat(cost).isNotNull();
        assertThat(cost.amount()).isEqualByComparingTo(amount);
        assertThat(cost.currencyCode()).isEqualTo(currency);
    }

    // ── cases ──────────────────────────────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("no formula: nothing is queried and nothing is returned")
    void estimate_returnsEmpty_when_noFormula() {
        assertThat(service.estimateCostPerKg(List.of())).isEmpty();
        verify(lineRepository, never()).findCostLinesByFormulaIdIn(anyCollection());
    }

    @Test
    @DisplayName("no filled line: no cost")
    void estimate_returnsNoCost_when_noFilledLine() {
        stubLines();

        assertThat(service.estimateCostPerKg(List.of(FORMULA))).isEmpty();
        verify(siteDataService, never()).findSiteData(anyList(), any(UUID.class));
    }

    @Test
    @DisplayName("every line unpriced (no price, no unit): no cost")
    void estimate_returnsNoCost_when_allLinesUnpriced() {
        stubLines(rawLine("50", null, null, null), rawLine("50", "10", "EUR", null));
        stubSiteData();

        assertThat(estimate()).isNull();
    }

    @Test
    @DisplayName("a 0 % line is excluded: 0.5 x 4 = 2.00 EUR (included, its USD would win the 1-1 tie)")
    void estimate_excludesZeroPercentLine() {
        stubLines(rawLine("0", "10", "USD", KG), rawLine("50", "4", "EUR", KG));
        stubSiteData();

        assertCost(estimate(), "2.00", "EUR");
    }

    @Test
    @DisplayName("a line with no percentage is excluded: 0.5 x 4 = 2.00 EUR")
    void estimate_excludesLineWithoutPercentage() {
        stubLines(rawLine(null, "10", "USD", KG), rawLine("50", "4", "EUR", KG));
        stubSiteData();

        assertCost(estimate(), "2.00", "EUR");
    }

    @Test
    @DisplayName("a negative QSP share is excluded: subtotal 110, QSP -10 -> 0.8 x 10 + 0.3 x 10 = 11.00 EUR")
    void estimate_excludesNegativeQspShare() {
        stubLines(rawLine("80", "10", "EUR", KG), rawLine("30", "10", "EUR", KG), qspLine("100", "EUR"));
        stubSiteData();

        // Included, the QSP line would add -0.10 x 100 = -10 and give 1.00.
        assertCost(estimate(), "11.00", "EUR");
    }

    @Test
    @DisplayName("the QSP line is included at 100 - round2(subtotal): 0.30004 x 10 + 0.70 x 2 = 4.4004 -> 4.40 EUR")
    void estimate_includesQspLineAtDerivedShare() {
        stubLines(rawLine("30.004", "10", "EUR", KG), qspLine("2", "EUR"));
        stubSiteData();

        // subtotal = round2(30.004) = 30.00, so the QSP share is 70.00, not 69.996.
        assertCost(estimate(), "4.40", "EUR");
    }

    @Test
    @DisplayName("a price not per kg is excluded, kg codes are trimmed and case-folded: 0.5 x 4 + 0.1 x 6 = 2.60 EUR")
    void estimate_excludesNonKilogramPrice() {
        stubLines(rawLine("50", "10", "EUR", "L"), rawLine("50", "4", "EUR", "Kilograms"),
                rawLine("10", "6", "EUR", " KG "));
        stubSiteData();

        // Included, the per-litre line would add 0.5 x 10 = 5 and give 7.60.
        assertCost(estimate(), "2.60", "EUR");
    }

    @Test
    @DisplayName("no code for this site (null code, or no site row at all) is excluded: 0.2 x 5 = 1.00 EUR")
    void estimate_excludesLineWithNoSiteCode() {
        UUID noCode = UUID.randomUUID();
        UUID noRow = UUID.randomUUID();
        siteData.add(site(noCode, null, "10", "USD", KG));
        FormulaCostLineRow priced = rawLine("20", "5", "EUR", KG);
        stubLines(new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, noCode, null, dec("40"), false),
                new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, noRow, null, dec("40"), false), priced);
        stubSiteData();

        // Included, the USD line (listed first) would win the 1-1 tie.
        assertCost(estimate(), "1.00", "EUR");
    }

    @Test
    @DisplayName("mixed currencies: the majority wins and the others are left out: 0.2 x 10 + 0.3 x 10 = 5.00 EUR")
    void estimate_usesMajorityCurrency_when_currenciesMixed() {
        stubLines(rawLine("10", "10", "USD", KG), rawLine("20", "10", "EUR", KG), rawLine("30", "10", "EUR", KG));
        stubSiteData();

        assertCost(estimate(), "5.00", "EUR");
    }

    @Test
    @DisplayName("a currency tie goes to the first currency in grid order: USD 2 - EUR 2 -> USD")
    void estimate_usesFirstCurrency_when_currenciesTie() {
        stubLines(rawLine("10", "10", "USD", KG), rawLine("20", "10", "EUR", KG), rawLine("30", "10", "EUR", KG),
                rawLine("40", "10", "USD", KG));
        stubSiteData();

        // USD 2 - EUR 2: the winner only switches on a strictly greater count. 0.1 x 10 + 0.4 x 10 = 5.00 USD.
        assertCost(estimate(), "5.00", "USD");
    }

    @Test
    @DisplayName("a priced pre-mix line enters at its own price: pre-mix 0.6 x 10 + 0.4 x 5 = 8.00; 0.5 x 8 + 0.5 x 2 = 5.00 EUR")
    void estimate_includesPricedPremixLine() {
        UUID premixId = UUID.randomUUID();
        stubLines(premixLine(premixId, "50"), rawLine("50", "2", "EUR", KG));
        stubSiteData();
        stubPremix(premixId, leaf("60", "10", "EUR", KG), leaf("40", "5", "EUR", KG));

        assertCost(estimate(), "5.00", "EUR");
    }

    @Test
    @DisplayName("a pre-mix with an ingredient in another currency is unpriced: only 0.5 x 2 = 1.00 EUR counts")
    void estimate_excludesPremix_when_ingredientInOtherCurrency() {
        UUID premixId = UUID.randomUUID();
        stubLines(premixLine(premixId, "50"), rawLine("50", "2", "EUR", KG));
        stubSiteData();
        stubPremix(premixId, leaf("60", "10", "EUR", KG), leaf("40", "5", "USD", KG));

        assertCost(estimate(), "1.00", "EUR");
    }

    @Test
    @DisplayName("a pre-mix with an ingredient missing its price is unpriced: only 0.5 x 2 = 1.00 EUR counts")
    void estimate_excludesPremix_when_ingredientHasNoPrice() {
        UUID premixId = UUID.randomUUID();
        stubLines(premixLine(premixId, "50"), rawLine("50", "2", "EUR", KG));
        stubSiteData();
        stubPremix(premixId, leaf("60", "10", "EUR", KG), leaf("40", null, "EUR", KG));

        assertCost(estimate(), "1.00", "EUR");
    }

    @Test
    @DisplayName("an empty pre-mix is unpriced")
    void estimate_excludesPremix_when_premixHasNoIngredient() {
        UUID premixId = UUID.randomUUID();
        stubLines(premixLine(premixId, "100"));
        stubPremix(premixId);

        assertThat(estimate()).isNull();
    }

    @Test
    @DisplayName("nested pre-mixes round at each level: inner round2(0.005) = 0.01, outer round2(0.5 x 0.01) = 0.01")
    void estimate_roundsEachPremixLevel_when_premixesNested() {
        UUID premixId = UUID.randomUUID();
        stubLines(premixLine(premixId, "100"));
        stubPremix(premixId, nested("50", leaf("50", "0.01", "EUR", KG), leaf("50", "0", "EUR", KG)),
                leaf("50", "0", "EUR", KG));

        // Without rounding the inner level, the outer level would read 0.5 x 0.005 = 0.0025 -> 0.00.
        assertCost(estimate(), "0.01", "EUR");
    }

    @Test
    @DisplayName("a negative half cent rounds towards +infinity like Math.round: -0.125 -> -0.12")
    void estimate_roundsNegativeHalfLikeJavaScript() {
        UUID premixId = UUID.randomUUID();
        stubLines(premixLine(premixId, "100"));
        stubPremix(premixId, leaf("-12.5", "1", "EUR", KG));

        // HALF_UP would give -0.13; Math.round(-12.5) / 100 is -0.12.
        assertCost(estimate(), "-0.12", "EUR");
    }

    @Test
    @DisplayName("a reference weight of zero or less gives no cost, like the client's batchKg > 0 guard")
    void estimate_returnsNoCost_when_referenceWeightNotPositive() {
        UUID rawMaterialId = UUID.randomUUID();
        siteData.add(site(rawMaterialId, "C", "10", "EUR", KG));
        stubLines(new FormulaCostLineRow(FORMULA, SITE, BigDecimal.ZERO, rawMaterialId, null, dec("50"), false));
        stubSiteData();

        assertThat(estimate()).isNull();
    }

    @Test
    @DisplayName("a page is costed with one line query, one site resolution per site and ONE batched tree read for every pre-mix")
    void estimate_batchesQueries_when_severalFormulas() {
        UUID secondFormula = UUID.randomUUID();
        UUID thirdFormula = UUID.randomUUID();
        UUID otherSite = UUID.randomUUID();
        UUID premixId = UUID.randomUUID();
        UUID material = UUID.randomUUID();
        List<UUID> formulaIds = List.of(FORMULA, secondFormula, thirdFormula);
        List<FormulaCostLineRow> lines = List.of(
                new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, null, premixId, dec("50"), false),
                new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, material, null, dec("50"), false),
                new FormulaCostLineRow(secondFormula, SITE, REFERENCE_WEIGHT_G, null, premixId, dec("100"), false),
                new FormulaCostLineRow(thirdFormula, otherSite, REFERENCE_WEIGHT_G, material, null, dec("100"), false));
        when(lineRepository.findCostLinesByFormulaIdIn(formulaIds)).thenReturn(lines);
        when(siteDataService.findSiteData(List.of(material), SITE))
                .thenReturn(List.of(site(material, "C", "2", "EUR", KG)));
        when(siteDataService.findSiteData(List.of(material), otherSite))
                .thenReturn(List.of(site(material, null, null, null, null)));
        stubPremix(premixId, leaf("100", "8", "EUR", KG));

        Map<UUID, CostPerKg> costs = service.estimateCostPerKg(formulaIds);

        // FORMULA: 0.5 x 8 + 0.5 x 2 = 5.00 EUR. secondFormula: 1.0 x 8 = 8.00 EUR, the same pre-mix at the same site.
        // thirdFormula: the material has no code at the other site, so nothing is priced and it is absent.
        assertCost(costs.get(FORMULA), "5.00", "EUR");
        assertCost(costs.get(secondFormula), "8.00", "EUR");
        assertThat(costs).doesNotContainKey(thirdFormula);
        verify(lineRepository, times(1)).findCostLinesByFormulaIdIn(anyCollection());
        verify(siteDataService, times(2)).findSiteData(anyList(), any(UUID.class));
        verify(compositionService, times(1)).findPremixTreeNodes(Map.of(SITE, Set.of(premixId)));
    }

    @Test
    @DisplayName("the same pre-mix used at two sites is priced at each formula's own site: 8.00 EUR vs 3.00 EUR")
    void estimate_pricesPremixPerSite_when_formulasAtDifferentSitesUseIt() {
        UUID otherFormula = UUID.randomUUID();
        UUID otherSite = UUID.randomUUID();
        UUID premixId = UUID.randomUUID();
        List<UUID> formulaIds = List.of(FORMULA, otherFormula);
        when(lineRepository.findCostLinesByFormulaIdIn(formulaIds)).thenReturn(
                List.of(new FormulaCostLineRow(FORMULA, SITE, REFERENCE_WEIGHT_G, null, premixId, dec("100"), false),
                        new FormulaCostLineRow(otherFormula, otherSite, REFERENCE_WEIGHT_G, null, premixId, dec("100"),
                                false)));
        when(compositionService.findPremixTreeNodes(Map.of(SITE, Set.of(premixId), otherSite, Set.of(premixId))))
                .thenReturn(Map.of(SITE, Map.of(premixId, List.of(leaf("100", "8", "EUR", KG))), otherSite,
                        Map.of(premixId, List.of(leaf("100", "3", "EUR", KG)))));

        Map<UUID, CostPerKg> costs = service.estimateCostPerKg(formulaIds);

        // One batched read for both sites; a price keyed by pre-mix alone would give both formulas the same figure.
        assertCost(costs.get(FORMULA), "8.00", "EUR");
        assertCost(costs.get(otherFormula), "3.00", "EUR");
    }
}
