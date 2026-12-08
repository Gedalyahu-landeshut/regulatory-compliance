package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * H2 in-memory database implementation of SubstanceRestrictionRepository integration tests.
 *
 * <p>
 * Uses H2 database for fast execution. Inherits all test logic from abstract base class. H2 provides quick feedback
 * during development and CI/CD pipelines. Includes TestSecurityConfig to enable audit field population with a mock
 * authenticated user.
 *
 * @since 1.0
 */
@H2IntegrationTest
@DisplayName("SubstanceRestrictionRepository H2 Integration Tests")
class SubstanceRestrictionRepositoryH2IT extends SubstanceRestrictionRepositoryIT {
    // All test logic inherited from abstract base class
    // H2 profile configuration applied automatically
}
