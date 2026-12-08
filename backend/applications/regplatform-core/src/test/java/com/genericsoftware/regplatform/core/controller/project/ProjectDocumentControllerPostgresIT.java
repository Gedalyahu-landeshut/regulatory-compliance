package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL integration tests for {@code ProjectDocumentController}, with real Keycloak authentication.
 *
 * <p>
 * All test logic is inherited from {@link ProjectDocumentControllerAbstractIT}.
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("ProjectDocumentController (PostgreSQL Integration)")
class ProjectDocumentControllerPostgresIT extends ProjectDocumentControllerAbstractIT {
    // All test methods inherited from the abstract base class
}
