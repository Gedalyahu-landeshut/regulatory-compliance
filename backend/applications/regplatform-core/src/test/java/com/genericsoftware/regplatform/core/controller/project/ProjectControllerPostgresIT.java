package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL integration tests for {@code ProjectController}, with real Keycloak authentication.
 *
 * <p>
 * All test logic is inherited from {@link ProjectControllerAbstractIT}.
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("ProjectController (PostgreSQL Integration)")
class ProjectControllerPostgresIT extends ProjectControllerAbstractIT {
    // All test methods inherited from the abstract base class
}
