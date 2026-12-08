package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.springframework.transaction.annotation.Transactional;

/**
 * PostgreSQL-specific tests for SubstanceRestrictionRepository.
 *
 * <p>
 * Extends the abstract SubstanceRestrictionRepositoryIT class to run all repository tests against a PostgreSQL 17
 * database using TestContainers.
 *
 * <p>
 * This ensures the repository works correctly with PostgreSQL-specific features and SQL dialects.
 *
 * @since 1.0
 */
@DisplayName("Postgres SubstanceRestrictionRepository Tests")
@PostgresIntegrationTest
@Transactional
class SubstanceRestrictionRepositoryPostgresIT extends SubstanceRestrictionRepositoryIT {
    // All test methods are inherited from SubstanceRestrictionRepositoryIT
    // PostgreSQL-specific configuration is provided by @PostgresIntegrationTest
}
