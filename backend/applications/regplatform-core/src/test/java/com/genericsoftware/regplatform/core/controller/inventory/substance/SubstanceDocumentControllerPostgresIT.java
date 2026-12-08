package com.genericsoftware.regplatform.core.controller.inventory;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL Integration tests for SubstanceDocumentController.
 *
 * <p>
 * Tests end-to-end substance document management via REST API with real PostgreSQL database via TestContainers and real
 * Keycloak authentication. All test logic is inherited from {@link SubstanceDocumentControllerAbstractIT}.
 * </p>
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("SubstanceDocumentController (PostgreSQL Integration)")
class SubstanceDocumentControllerPostgresIT extends SubstanceDocumentControllerAbstractIT {
    // All test methods inherited from abstract base class
}
