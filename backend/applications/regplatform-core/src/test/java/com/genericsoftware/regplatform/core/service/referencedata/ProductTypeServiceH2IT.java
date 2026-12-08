package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;

/**
 * ProductType Service integration tests running against H2 in-memory database.
 *
 * <p>
 * Concrete implementation of ProductTypeServiceAbstractIT that uses H2 database for fast test execution. All test logic
 * is inherited from the abstract base class.
 * </p>
 *
 * @since 1.0
 */
@H2IntegrationTest
class ProductTypeServiceH2IT extends ProductTypeServiceAbstractIT {
    // All tests inherited from ProductTypeServiceAbstractIT
    // This class exists only to provide the H2 test configuration
}
