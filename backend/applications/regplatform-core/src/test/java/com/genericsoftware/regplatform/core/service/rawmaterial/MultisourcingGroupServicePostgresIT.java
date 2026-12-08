package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;

/**
 * Multisourcing group service integration tests running against a real PostgreSQL container (MP-701).
 *
 * <p>
 * Concrete implementation of {@link MultisourcingGroupServiceAbstractIT}; all test logic is inherited. This is the
 * profile where the {@code SELECT … FOR UPDATE} of {@code MultisourcingGroupRepository.findByIdForUpdate} runs against
 * the engine that will actually serve it in production. Requires Docker, so it runs on CI and not in an agent sandbox.
 *
 * @since 1.0
 */
@PostgresIntegrationTest
class MultisourcingGroupServicePostgresIT extends MultisourcingGroupServiceAbstractIT {
    // All tests inherited from MultisourcingGroupServiceAbstractIT.
    // This class exists only to provide the PostgreSQL test configuration.
}
