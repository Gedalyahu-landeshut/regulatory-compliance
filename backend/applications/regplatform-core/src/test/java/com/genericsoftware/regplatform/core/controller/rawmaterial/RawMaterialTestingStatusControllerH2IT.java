package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

/**
 * H2 integration tests for RawMaterialTestingStatusController.
 *
 * <p>
 * Extends the abstract test class and runs against an in-memory H2 database.
 *
 * @since 1.1
 */
@H2IntegrationTest
@AutoConfigureMockMvc
class RawMaterialTestingStatusControllerH2IT extends RawMaterialTestingStatusControllerAbstractIT {
    // Inherits all test cases from abstract class
}
