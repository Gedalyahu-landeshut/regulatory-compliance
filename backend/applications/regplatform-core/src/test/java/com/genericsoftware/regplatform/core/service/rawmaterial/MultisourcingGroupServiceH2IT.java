package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;

/**
 * Multisourcing group service integration tests running against the H2 in-memory database (MP-701).
 *
 * <p>
 * Concrete implementation of {@link MultisourcingGroupServiceAbstractIT}; all test logic is inherited.
 *
 * @since 1.0
 */
@H2IntegrationTest
class MultisourcingGroupServiceH2IT extends MultisourcingGroupServiceAbstractIT {
    // All tests inherited from MultisourcingGroupServiceAbstractIT.
    // This class exists only to provide the H2 test configuration.
}
