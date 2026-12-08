package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL Integration tests for RawMaterialDocumentController.
 *
 * <p>
 * Tests end-to-end file upload/download via REST API with real PostgreSQL database via TestContainers and real Keycloak
 * authentication. All test logic is inherited from {@link RawMaterialDocumentControllerAbstractIT}.
 * </p>
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("RawMaterialDocumentController (PostgreSQL Integration)")
class RawMaterialDocumentControllerPostgresIT extends RawMaterialDocumentControllerAbstractIT {
    // All test methods inherited from abstract base class
}
