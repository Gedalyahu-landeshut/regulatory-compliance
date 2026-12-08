package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;

/**
 * Runs {@link EquipmentReferenceDataServiceAbstractIT} against a PostgreSQL Testcontainer (needs Docker; runs on CI).
 * Carries no test logic.
 *
 * @since 1.0
 */
@PostgresIntegrationTest
class EquipmentReferenceDataServicePostgresIT extends EquipmentReferenceDataServiceAbstractIT {
}
