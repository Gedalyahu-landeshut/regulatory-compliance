package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.repository.formula.FormulaCostLineRow;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostMath.Price;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostMath.PricedLine;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSiteDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Estimates formulas' cost per kilogram, as the formula editor's cost footer does, for the variant's
 * {@code estCostPerKg} / {@code estCostCurrencyCode} (MP-729 AC4, design doc §6). Derived on every read, never stored.
 *
 * <p>
 * <b>The rules are the footer's</b> ({@code estimateCost} in {@code composition-math.ts}; arithmetic in
 * {@link FormulaCostMath}). Only FILLED lines count, in grid order. A line is excluded, first match wins, when its
 * effective percentage (the derived remainder on the QSP line) is missing, zero or negative; when it is a pre-mix that
 * cannot be priced; when its raw material has no code at the formula's site, no price, currency or unit, or a price
 * that is not per kilogram. The currency is the one most priced lines use (tie: first in grid order), lines in another
 * currency are left out, and nothing is converted. A pre-mix line is priced from its own ingredients at the formula's
 * site, level by level. The "Not included" flag is not an input, as in the footer. The arithmetic is the browser's own
 * {@code double} arithmetic, in the same order, so the two figures are identical (see {@link FormulaCostMath}).
 *
 * <p>
 * <b>Statement count</b> is fixed, whatever the number of formulas and of distinct pre-mixes they use:
 *
 * <pre>
 * formula lines         1 query, every formula's filled lines
 * raw-material prices   1 {@link RawMaterialSiteDataService#findSiteData(List, UUID)} resolution per DISTINCT site
 * pre-mix trees         1 line query per tree GENERATION (at most {@link FormulaCompositionService#MAX_PREMIX_DEPTH}),
 *                       then 1 findSiteData resolution per DISTINCT site for their leaves
 * </pre>
 *
 * <p>
 * Every pre-mix of every formula is read in that one batch ({@link FormulaCompositionService#findPremixTreeNodes}), and
 * priced from the same nodes {@link FormulaCompositionService#getPremixTree(UUID, UUID)} serves the editor - the same
 * price path the grid uses.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class FormulaCostService {

    private final FormulaPhaseLineRepository lineRepository;
    private final RawMaterialSiteDataService siteDataService;
    private final FormulaCompositionService compositionService;

    /**
     * A formula's estimated cost per kilogram.
     *
     * @param amount the cost per kilogram: {@code BigDecimal.valueOf} of the double {@link FormulaCostMath} computed,
     * so its JSON number is the figure the formula editor's cost footer shows (no fixed scale - {@code 1.0}, not
     * {@code 1.00})
     * @param currencyCode the currency of {@code amount}
     */
    public record CostPerKg(BigDecimal amount, String currencyCode) {
    }

    /**
     * Estimates the cost per kilogram of each given formula.
     *
     * @param formulaIds the formulas to cost; may be empty
     * @return the estimate by formula id; a formula with no filled line, or none that can be priced, is absent
     */
    public Map<UUID, CostPerKg> estimateCostPerKg(Collection<UUID> formulaIds) {
        if (formulaIds.isEmpty()) {
            return Map.of();
        }
        List<FormulaCostLineRow> lines = lineRepository.findCostLinesByFormulaIdIn(formulaIds);
        if (lines.isEmpty()) {
            return Map.of();
        }
        Map<UUID, List<FormulaCostLineRow>> linesByFormula = lines.stream()
                .collect(Collectors.groupingBy(FormulaCostLineRow::formulaId, LinkedHashMap::new, Collectors.toList()));
        Map<UUID, Map<UUID, RawmaterialSiteDataResponse>> siteDataBySite = resolveSiteData(lines);
        Map<UUID, Map<UUID, Price>> premixPrices = priceUsedPremixes(lines);

        Map<UUID, CostPerKg> costs = new HashMap<>();
        linesByFormula.forEach((formulaId, formulaLines) -> {
            Price cost = estimate(formulaLines, siteDataBySite, premixPrices);
            if (cost != null) {
                costs.put(formulaId, new CostPerKg(BigDecimal.valueOf(cost.pricePerKg()), cost.currencyCode()));
            }
        });
        log.debug("Estimated the cost of {} of {} formula(s)", costs.size(), formulaIds.size());
        return costs;
    }

    /**
     * One formula's cost per kg from its filled lines (grid order), or {@code null} when nothing can be priced.
     */
    private Price estimate(List<FormulaCostLineRow> lines,
            Map<UUID, Map<UUID, RawmaterialSiteDataResponse>> siteDataBySite,
            Map<UUID, Map<UUID, Price>> premixPrices) {
        FormulaCostLineRow first = lines.get(0);
        Map<UUID, RawmaterialSiteDataResponse> siteData = siteDataBySite.getOrDefault(first.siteId(), Map.of());
        Double qspPercent = FormulaCostMath.qspPercent(lines);
        List<PricedLine> priced = new ArrayList<>();
        for (FormulaCostLineRow line : lines) {
            Double percent = effectivePercent(line, qspPercent);
            if (percent == null || percent <= 0) {
                continue;
            }
            priceOf(line, siteData, premixPrices).ifPresent(price -> priced.add(new PricedLine(percent, price)));
        }
        return FormulaCostMath.costPerKg(priced, first.referenceWeightG());
    }

    /**
     * A line's effective percentage ({@code effectivePercent}): the derived remainder on the QSP line, else the typed
     * percentage as the browser holds it, or {@code null} when none was typed.
     */
    private static Double effectivePercent(FormulaCostLineRow line, Double qspPercent) {
        if (Boolean.TRUE.equals(line.isQsp())) {
            return qspPercent;
        }
        return line.percentage() == null ? null : FormulaCostMath.toDouble(line.percentage());
    }

    /**
     * A line's price per kg: a pre-mix line's price at the formula's site when it could be priced, else its raw
     * material's site price when it has a code at the site, a full price triple and a per-kilogram unit.
     */
    private Optional<Price> priceOf(FormulaCostLineRow line, Map<UUID, RawmaterialSiteDataResponse> siteData,
            Map<UUID, Map<UUID, Price>> premixPrices) {
        if (line.premixFormulaId() != null) {
            return Optional.ofNullable(premixPrices.getOrDefault(line.siteId(), Map.of()).get(line.premixFormulaId()));
        }
        RawmaterialSiteDataResponse site = siteData.get(line.rawMaterialId());
        if (site == null || site.rawMaterialSiteCode() == null || site.pricePerUnit() == null
                || site.currencyCode() == null || site.unitCode() == null
                || !FormulaCostMath.isPerKilogram(site.unitCode())) {
            return Optional.empty();
        }
        return Optional.of(new Price(FormulaCostMath.toDouble(site.pricePerUnit()), site.currencyCode()));
    }

    /**
     * Resolves every raw material of the lines at its formula's site: one batched resolution per distinct site.
     *
     * @param lines every filled line
     * @return site data by site id, then by raw material id
     */
    private Map<UUID, Map<UUID, RawmaterialSiteDataResponse>> resolveSiteData(List<FormulaCostLineRow> lines) {
        Map<UUID, List<UUID>> materialsBySite = lines.stream().filter(line -> line.rawMaterialId() != null)
                .collect(Collectors.groupingBy(FormulaCostLineRow::siteId,
                        Collectors.mapping(FormulaCostLineRow::rawMaterialId, Collectors.toList())));
        Map<UUID, Map<UUID, RawmaterialSiteDataResponse>> bySite = new HashMap<>();
        materialsBySite.forEach((siteId, materialIds) -> bySite.put(siteId,
                siteDataService.findSiteData(materialIds.stream().distinct().toList(), siteId).stream()
                        .collect(Collectors.toMap(RawmaterialSiteDataResponse::rawMaterialId, Function.identity()))));
        return bySite;
    }

    /**
     * Prices every pre-mix the lines use, at the site of the formula using it, from ONE batched tree read.
     *
     * <p>
     * The same pre-mix at another site is a different price, so prices are keyed by site first. A pre-mix that cannot
     * be priced ({@link FormulaCostMath#premixPricePerKg(List)} answers {@code null}) is simply absent, which
     * {@link #priceOf} reads as "excluded".
     *
     * @param lines every filled line
     * @return price by site id, then by pre-mix id
     */
    private Map<UUID, Map<UUID, Price>> priceUsedPremixes(List<FormulaCostLineRow> lines) {
        Map<UUID, Set<UUID>> premixIdsBySite = lines.stream().filter(line -> line.premixFormulaId() != null)
                .collect(Collectors.groupingBy(FormulaCostLineRow::siteId,
                        Collectors.mapping(FormulaCostLineRow::premixFormulaId, Collectors.toSet())));
        if (premixIdsBySite.isEmpty()) {
            return Map.of();
        }
        Map<UUID, Map<UUID, Price>> pricesBySite = new HashMap<>();
        compositionService.findPremixTreeNodes(premixIdsBySite).forEach((siteId, nodesByPremix) -> {
            Map<UUID, Price> prices = new HashMap<>();
            nodesByPremix.forEach((premixId, nodes) -> {
                Price price = FormulaCostMath.premixPricePerKg(nodes);
                if (price != null) {
                    prices.put(premixId, price);
                }
            });
            pricesBySite.put(siteId, prices);
        });
        return pricesBySite;
    }
}
