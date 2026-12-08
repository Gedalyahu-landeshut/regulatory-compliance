package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;

/**
 * BatchAnalysis service integration tests running against a PostgreSQL 17 TestContainer (MP-689).
 *
 * <p>
 * Concrete implementation of {@link BatchAnalysisServiceAbstractIT}; all test logic is inherited. Needs Docker, so it
 * runs on CI rather than in an agent sandbox.
 * </p>
 *
 * @since 4.5
 */
@PostgresIntegrationTest
class BatchAnalysisServicePostgresIT extends BatchAnalysisServiceAbstractIT {
    // All tests inherited from BatchAnalysisServiceAbstractIT
    // This class exists only to provide the PostgreSQL test configuration
}
