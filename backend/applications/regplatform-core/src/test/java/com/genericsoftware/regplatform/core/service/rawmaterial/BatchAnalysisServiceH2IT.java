package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;

/**
 * BatchAnalysis service integration tests running against H2 in-memory database (MP-689).
 *
 * <p>
 * Concrete implementation of {@link BatchAnalysisServiceAbstractIT}; all test logic is inherited.
 * </p>
 *
 * @since 4.5
 */
@H2IntegrationTest
class BatchAnalysisServiceH2IT extends BatchAnalysisServiceAbstractIT {
    // All tests inherited from BatchAnalysisServiceAbstractIT
    // This class exists only to provide the H2 test configuration
}
