package com.genericsoftware.regplatform.core.repository.variant;

import java.util.UUID;

/**
 * One row of the grouped "how many variants does each Project have" aggregate, backing
 * {@code ProjectSummaryResponse#variantsCount}.
 *
 * <p>
 * Returned by {@code VariantRepository#countByProjectIdIn}, which answers the question for a whole page of Projects in
 * a single query rather than one query per Project.
 *
 * @param projectId the parent Project id
 * @param variantCount the number of variants belonging to that Project, always at least 1 - Projects with no variants
 * produce no row at all, so callers must default a missing key to zero
 * @since 1.0
 */
public record ProjectVariantCount(UUID projectId, long variantCount) {
}
