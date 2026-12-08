package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.UsageAndStorageConditions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for UsageAndStorageConditions entity.
 *
 * @since 1.0
 */
@Repository
public interface UsageAndStorageConditionsRepository extends JpaRepository<UsageAndStorageConditions, UUID> {

    boolean existsByRawMaterialId(UUID rawMaterialId);
}
