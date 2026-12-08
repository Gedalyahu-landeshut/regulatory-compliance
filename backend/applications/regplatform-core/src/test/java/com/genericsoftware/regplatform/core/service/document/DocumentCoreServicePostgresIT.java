package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL Integration tests for DocumentCoreService.
 *
 * <p>
 * Tests with real PostgreSQL database via TestContainers to verify file persistence, checksum calculation, and metadata
 * handling in production environment. All test logic is inherited from {@link DocumentCoreServiceAbstractIT}.
 * </p>
 *
 * @since 1.0
 */
@PostgresIntegrationTest
@DisplayName("DocumentCoreService (PostgreSQL Integration)")
class DocumentCoreServicePostgresIT extends DocumentCoreServiceAbstractIT {
    // All test methods inherited from abstract base class
}
