package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL Integration tests for DocumentStatusCalculatorService.
 *
 * <p>
 * Tests with real PostgreSQL database via TestContainers to verify status calculation with actual date comparisons in
 * production environment. All test logic is inherited from {@link DocumentStatusCalculatorServiceAbstractIT}.
 * </p>
 *
 * @since 1.0
 */
@PostgresIntegrationTest
@DisplayName("DocumentStatusCalculatorService (PostgreSQL Integration)")
class DocumentStatusCalculatorServicePostgresIT extends DocumentStatusCalculatorServiceAbstractIT {
    // All test methods inherited from abstract base class
}
