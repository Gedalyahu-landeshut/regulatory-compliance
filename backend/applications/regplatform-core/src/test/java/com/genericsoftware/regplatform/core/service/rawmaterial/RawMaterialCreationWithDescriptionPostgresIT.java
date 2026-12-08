package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;

/**
 * PostgreSQL implementation of RawMaterial creation with description integration tests.
 *
 * <p>
 * Runs all tests from {@link RawMaterialCreationWithDescriptionAbstractIT} against PostgreSQL TestContainer. Provides
 * production-like environment testing with real PostgreSQL behavior.
 *
 * @since 1.0
 * @see RawMaterialCreationWithDescriptionAbstractIT
 * @see RawMaterialCreationWithDescriptionH2IT
 */
@PostgresIntegrationTest
class RawMaterialCreationWithDescriptionPostgresIT extends RawMaterialCreationWithDescriptionAbstractIT {
    // All tests inherited from abstract base class
    // This concrete class only provides PostgreSQL-specific configuration via annotation
}
