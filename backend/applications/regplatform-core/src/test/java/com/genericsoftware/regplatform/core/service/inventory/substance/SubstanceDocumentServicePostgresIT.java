package com.genericsoftware.regplatform.core.service.inventory;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL Integration tests for SubstanceDocumentService.
 *
 * <p>
 * Tests with real PostgreSQL database via TestContainers to verify substance document operations in production
 * environment. All test logic is inherited from {@link SubstanceDocumentServiceAbstractIT}.
 * </p>
 *
 * @since 1.0
 */
@PostgresIntegrationTest
@DisplayName("SubstanceDocumentService (PostgreSQL Integration)")
class SubstanceDocumentServicePostgresIT extends SubstanceDocumentServiceAbstractIT {
    // All test methods inherited from abstract base class
}
