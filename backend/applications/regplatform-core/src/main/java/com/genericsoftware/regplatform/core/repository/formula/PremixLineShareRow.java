package com.genericsoftware.regplatform.core.repository.formula;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Flat projection of one FILLED composition line, carrying only what the MP-691 share arithmetic needs: which formula
 * it belongs to, whether it is that formula's QSP line, and its typed percentage.
 *
 * <p>
 * "Filled" means exactly one reference is set, so the query behind this projection never returns an empty line - an
 * empty line is not an ingredient and must contribute neither a node nor a percentage. The arithmetic itself lives in
 * {@code PremixCompositionMath}, so the pre-mix total served by the candidate search and the shares served by the tree
 * walk cannot disagree.
 *
 * @param formulaId the formula the line belongs to
 * @param isQsp whether the line is its formula's QSP line
 * @param percentage the typed percentage, {@code null} when none was typed
 * @since 1.0
 */
public record PremixLineShareRow(UUID formulaId, Boolean isQsp, BigDecimal percentage) {
}
