package com.genericsoftware.regplatform.core.controller.referencedata.formulation;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import org.junit.jupiter.api.DisplayName;

/**
 * Runs {@link EquipmentReferenceDataControllerAbstractIT} with real Keycloak authentication against a PostgreSQL
 * Testcontainer. Carries no test logic. Needs Docker, so it runs on CI.
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("Equipment reference data controllers (Keycloak + PostgreSQL)")
class EquipmentReferenceDataControllerPostgresIT extends EquipmentReferenceDataControllerAbstractIT {
}
