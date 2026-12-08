package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import java.util.List;

/**
 * Response DTO for comparing two composition versions.
 *
 * <p>
 * Provides a side-by-side comparison of composition changes, showing:
 * <ul>
 * <li>Metadata of both compared versions</li>
 * <li>List of ingredient changes (ADDED, REMOVED, MODIFIED, UNCHANGED)</li>
 * <li>List of allergen changes</li>
 * </ul>
 *
 * @param version1Info metadata of the first composition version
 * @param version2Info metadata of the second composition version
 * @param ingredientChanges list of ingredient composition changes
 * @param allergenChanges list of allergen composition changes
 * @since 1.0
 */
public record CompositionComparisonResponse(CompositionVersionHistoryResponse version1Info,
        CompositionVersionHistoryResponse version2Info, List<CompositionComparisonItem> ingredientChanges,
        List<CompositionComparisonItem> allergenChanges) {
}
