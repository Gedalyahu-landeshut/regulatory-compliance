package com.genericsoftware.regplatform.core.repository.rawmaterial;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Flat projection of one entry (ingredient or allergen) of a raw material's composition, with its substance's EU and US
 * INCI names (MP-690 AC17).
 *
 * @param rawMaterialId the raw material owning the composition
 * @param substanceId the substance
 * @param euName the substance's EU INCI name
 * @param usName the substance's US INCI name
 * @param percentageUsed the entry's concentration, the sort key; may be {@code null}
 * @since 1.0
 */
public record CompositionInciRow(UUID rawMaterialId, UUID substanceId, String euName, String usName,
        BigDecimal percentageUsed) {
}
