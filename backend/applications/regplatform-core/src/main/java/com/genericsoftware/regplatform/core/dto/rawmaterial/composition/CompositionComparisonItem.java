package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import java.math.BigDecimal;

/**
 * Helper record for comparing composition changes between versions.
 *
 * <p>
 * Represents a single comparison item showing what changed between two composition versions. Used in version comparison
 * responses.
 *
 * @param inciNameEu EU INCI name of the substance
 * @param changeType type of change (ADDED, REMOVED, MODIFIED, UNCHANGED)
 * @param percentageV1 percentage in first version (null if ADDED)
 * @param percentageV2 percentage in second version (null if REMOVED)
 * @since 1.0
 */
public record CompositionComparisonItem(String inciNameEu, String changeType, BigDecimal percentageV1,
        BigDecimal percentageV2) {
}
