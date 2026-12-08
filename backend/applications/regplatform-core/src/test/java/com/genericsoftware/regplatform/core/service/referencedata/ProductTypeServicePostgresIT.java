package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * ProductType Service integration tests running against PostgreSQL via TestContainers.
 *
 * <p>
 * Concrete implementation of ProductTypeServiceAbstractIT that uses a real PostgreSQL database to verify audit trail
 * behavior in a production-like environment. All test logic is inherited from the abstract base class.
 * </p>
 *
 * @since 1.0
 */
@PostgresIntegrationTest
@DisplayName("ProductType Service (PostgreSQL Integration) - Audit Trail")
class ProductTypeServicePostgresIT extends ProductTypeServiceAbstractIT {
    // All tests inherited from ProductTypeServiceAbstractIT
    // This class exists only to provide the PostgreSQL test configuration
}
