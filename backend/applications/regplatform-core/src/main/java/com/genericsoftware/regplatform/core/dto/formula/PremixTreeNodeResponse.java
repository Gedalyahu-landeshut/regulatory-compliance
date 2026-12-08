package com.genericsoftware.regplatform.core.dto.formula;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * One ingredient inside a pre-mix, as the (+) detail view and the pre-mix line's price resolution see it (MP-691 AC8,
 * AC-E1, AC-E2).
 *
 * <p>
 * <strong>What a node is, is its reference fields - there is no discriminator.</strong> {@code rawMaterialId} on a
 * leaf, {@code premixFormulaId} on a nested pre-mix, exactly as on a composition line. A node is never both and never
 * neither: an empty line of the pre-mix contributes no node at all, because it is not an ingredient.
 *
 * <p>
 * <strong>The server serves figures, not verdicts.</strong> The price triple is reported as it is stored at the
 * requested site and nothing here is weighted, summed or refused: the em dash with its reason, the excluded count in
 * the cost footer and the "total is not 100 %" warning are produced by the client-side cost calculation that owns
 * MP-690's exclusion reasons. Its arithmetic has one server copy, {@code FormulaCostMath}, which prices the variant's
 * estimated cost per kg (MP-729 AC4) from this same tree; the two must change together. A nested pre-mix node therefore
 * carries {@code null} in all three price fields - its children's share-weighted sum is computed by whoever prices the
 * tree - and an empty {@code inciNames}, because no combined INCI list is computed at any level (AC9).
 *
 * <p>
 * The site fields are resolved for the EDITING formula's industrial site, not for the pre-mix's own: the same pre-mix
 * priced at another site is a different tree, which is what AC3 asks for.
 *
 * <p>
 * <strong>{@code rawMaterialSiteCode} is what separates AC4's two silences.</strong> "No code for this site" - no
 * {@code rawmaterial_site} row at all - and "a code but no price yet" are different facts with different fixes, and the
 * price triple alone cannot tell them apart because both read as three {@code null}s. A leaf with no association
 * answers one row whose site fields are ALL null, so "all four null" is "not referenced at this site" and "a code with
 * a null price" is "referenced, price not filled in". Without this component a (+) detail row would contradict the
 * raw-material row above it, which carries the same value under the same name.
 *
 * <p>
 * <strong>{@code percentageTyped} and {@code qspLine} are stored facts, not verdicts (AC15).</strong> They exist
 * because {@code percentInPremix} cannot carry them: an empty percentage cell and a typed {@code 0 %} both read
 * {@code 0}, and a QSP line completing an exactly-filled pre-mix reads {@code 0} too. The client's pre-mix line warning
 * ("an ingredient has no percentage typed, or the pre-mix is over-filled") reads these two flags and decides; nothing
 * here warns or refuses.
 *
 * @param nodeId the id of the composition LINE this node comes from - stable and unique within the tree, which is why
 * the client uses it as its expansion-path key
 * @param depth the nesting level, {@code 1} for a direct ingredient of the pre-mix the tree was read for
 * @param rawMaterialId the raw material this node is, or {@code null} when it is a nested pre-mix
 * @param premixFormulaId the nested pre-mix this node is, or {@code null} when it is a raw material
 * @param name the raw material's commercial name, or the nested pre-mix's name falling back to its code so a level is
 * always identifiable (AC-E1)
 * @param inciNames the leaf's EU INCI names, most concentrated substance first; always empty for a nested pre-mix
 * @param percentInPremix the share inside its OWN pre-mix, as entered - {@code 0} on a line with no percentage typed,
 * and the derived {@code 100 - } (sum of the others) on the pre-mix's QSP line, which may be negative when the pre-mix
 * is over-filled
 * @param percentageTyped whether this ingredient's percentage is KNOWN rather than left empty - {@code true} when a
 * percentage is stored on the line, a typed {@code 0} included, and {@code false} only for an empty percentage cell.
 * Always {@code true} on the QSP line, whose percentage is never missing: it is derived as {@code 100 - } (sum of the
 * others), and whatever value the column holds on that line is ignored. Never {@code null}
 * @param qspLine whether this line is its OWN pre-mix's QSP line - at most one node per sibling set. Never {@code null}
 * @param rawMaterialSiteCode the RAW MATERIAL's own code at the requested site
 * ({@code rawmaterial_site.rawmaterial_code}), NOT the site's code - the name follows
 * {@code RawmaterialSiteDataResponse#rawMaterialSiteCode}, whose value it carries. {@code null} means the material has
 * no row at that site, which is AC4's "no code for this site"; always {@code null} on a nested pre-mix node, which is
 * not a raw material and has no site row
 * @param pricePerKg the raw material's price at the requested site, {@code null} when it has none
 * @param currencyCode the price's currency at the requested site, {@code null} when it has none
 * @param unitCode the price's unit at the requested site, {@code null} when it has none
 * @param notIncluded whether this ingredient is marked excluded IN ITS OWN PRE-MIX (AC-E2)
 * @param notIncludedLevel that exclusion's level as its CODE - {@code "THIS_PREMIX"}, {@code "FINAL_FORMULA"} or
 * {@code null}
 * @param children the node's own ingredients, nested; empty for a leaf and for a pre-mix node at the depth limit
 * @since 1.0
 */
public record PremixTreeNodeResponse(UUID nodeId, Integer depth, UUID rawMaterialId, UUID premixFormulaId, String name,
        List<String> inciNames, BigDecimal percentInPremix, Boolean percentageTyped, Boolean qspLine,
        String rawMaterialSiteCode, BigDecimal pricePerKg, String currencyCode, String unitCode, Boolean notIncluded,
        String notIncludedLevel, List<PremixTreeNodeResponse> children) {
}
