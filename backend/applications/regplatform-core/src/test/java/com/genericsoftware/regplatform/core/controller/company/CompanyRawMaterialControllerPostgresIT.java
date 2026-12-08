package com.genericsoftware.regplatform.core.controller.company;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL Integration tests for CompanyRawMaterialController.
 *
 * <p>
 * Tests end-to-end the company "where used" raw materials endpoint via REST API with real PostgreSQL database via
 * TestContainers and real Keycloak authentication. All test logic is inherited from
 * {@link CompanyRawMaterialControllerAbstractIT}.
 * </p>
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("CompanyRawMaterialController (PostgreSQL Integration)")
class CompanyRawMaterialControllerPostgresIT extends CompanyRawMaterialControllerAbstractIT {
    // All test methods inherited from abstract base class
}
