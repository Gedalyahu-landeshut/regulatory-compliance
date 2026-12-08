package com.genericsoftware.regplatform.core.service.referencedata.shared;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;

/**
 * MainOrigin Service integration tests running against H2 in-memory database.
 *
 * <p>
 * Concrete implementation of MainOriginServiceAbstractIT that uses H2 database for fast test execution.
 * </p>
 *
 * @since 4.1.1
 */
@H2IntegrationTest
class MainOriginServiceH2IT extends MainOriginServiceAbstractIT {
    // All tests inherited from MainOriginServiceAbstractIT
}
