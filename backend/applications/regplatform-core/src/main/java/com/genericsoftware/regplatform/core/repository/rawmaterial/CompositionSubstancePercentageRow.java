package com.genericsoftware.regplatform.core.repository.rawmaterial;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Flat projection of one composition entry reduced to the only two facts that decide interchangeability (MP-701 AC4):
 * the substance and its recorded percentage.
 *
 * <p>
 * The substance is identified by <strong>id</strong>. A substance carries several editable names (EU INCI, US INCI,
 * alias types), so comparing names would give a different answer depending on which one you looked at, and would change
 * answer when someone renames a substance.
 *
 * <p>
 * {@code percentageUsed} is <strong>nullable</strong>: {@code percentage_used} has been optional since
 * {@code V004__Make_Percentage_Used_Optional.sql}, so "no percentage recorded" is a real state and is not the same fact
 * as 0%. The null is projected rather than filtered or coalesced on purpose — the caller has to be able to refuse such
 * a composition, and a SQL {@code SUM} would silently ignore it.
 *
 * @param substanceId the substance
 * @param percentageUsed the recorded percentage, or null when none is recorded
 * @since 1.0
 */
public record CompositionSubstancePercentageRow(UUID substanceId, BigDecimal percentageUsed) {
}
