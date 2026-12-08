package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * PostgreSQL Integration tests for RawMaterialDocumentService.
 *
 * <p>
 * Tests with real PostgreSQL database via TestContainers to verify document type, language, expiration tracking, status
 * calculation, and dynamic search in production environment. All test logic is inherited from
 * {@link RawMaterialDocumentServiceAbstractIT}.
 * </p>
 *
 * <p>
 * Uses @PostgresIntegrationTest (WITHOUT TestSecurityConfig) because these tests specifically verify system operation
 * behavior where audit fields should remain NULL (no authenticated user).
 * </p>
 *
 * @since 1.0
 */
@PostgresIntegrationTest
@DisplayName("RawMaterialDocumentService (PostgreSQL Integration)")
class RawMaterialDocumentServicePostgresIT extends RawMaterialDocumentServiceAbstractIT {
    // All test methods inherited from abstract base class
}
