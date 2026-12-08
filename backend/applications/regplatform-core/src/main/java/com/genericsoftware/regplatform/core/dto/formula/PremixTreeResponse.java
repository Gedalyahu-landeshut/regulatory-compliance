package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * A pre-mix's ingredients, priced for ONE industrial site (MP-691 AC2, AC3, AC8), served by
 * {@code GET /v1/formulas/&#123;formulaId&#125;/premix-tree?siteId=...}.
 *
 * <p>
 * The site is the site of the formula BEING EDITED, not the pre-mix's own, because that is where the product is made.
 * The pre-mix itself is site-independent, which is why the same pre-mix read for two different sites answers with two
 * differently priced trees and nothing else differs.
 *
 * <p>
 * {@code totalPercent} is carried AS ENTERED and is never normalised to 100: a pre-mix does not have to total 100 %,
 * its proportions are used as they are, and the client's cost calculation warns when it does not (AC5).
 *
 * @param premixFormulaId the pre-mix formula whose ingredients these are
 * @param code the pre-mix's formula code
 * @param name the pre-mix's name, {@code ""} when it has none - unlike a nested pre-mix NODE, this shape renders the
 * code beside the name, so falling back to the code here would print it twice
 * @param industrialSiteId the site the prices were resolved for
 * @param totalPercent the pre-mix's own total, as entered
 * @param depth how many levels of nesting this tree carries, {@code 0} when the pre-mix has no ingredients; at most
 * five levels are walked
 * @param nodes the direct ingredients, each carrying its own nested {@code children}
 * @since 1.0
 */
public record PremixTreeResponse(UUID premixFormulaId, String code, String name, UUID industrialSiteId,
        BigDecimal totalPercent, Integer depth, List<PremixTreeNodeResponse> nodes) {
}
