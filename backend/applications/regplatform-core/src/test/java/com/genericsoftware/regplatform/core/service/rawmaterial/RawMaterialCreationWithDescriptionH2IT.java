package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;

/**
 * H2 implementation of RawMaterial creation with description integration tests.
 *
 * <p>
 * Runs all tests from {@link RawMaterialCreationWithDescriptionAbstractIT} against H2 in-memory database. Fast
 * execution suitable for local development and CI pipelines.
 *
 * @since 1.0
 * @see RawMaterialCreationWithDescriptionAbstractIT
 * @see RawMaterialCreationWithDescriptionPostgresIT
 */
@H2IntegrationTest
class RawMaterialCreationWithDescriptionH2IT extends RawMaterialCreationWithDescriptionAbstractIT {
    // All tests inherited from abstract base class
    // This concrete class only provides H2-specific configuration via annotation
}
