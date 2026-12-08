package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * H2 Integration tests for DocumentStatusCalculatorService.
 *
 * <p>
 * Tests with in-memory H2 database to verify status calculation with real date comparisons. All test logic is inherited
 * from {@link DocumentStatusCalculatorServiceAbstractIT}.
 * </p>
 *
 * @since 1.0
 */
@H2IntegrationTest
@DisplayName("DocumentStatusCalculatorService (H2 Integration)")
class DocumentStatusCalculatorServiceH2IT extends DocumentStatusCalculatorServiceAbstractIT {
    // All test methods inherited from abstract base class
}
