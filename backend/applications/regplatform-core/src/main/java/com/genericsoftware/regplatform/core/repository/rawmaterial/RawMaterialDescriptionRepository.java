package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for RawMaterialDescription entity.
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialDescriptionRepository extends JpaRepository<RawMaterialDescription, UUID> {

    boolean existsByRawMaterialId(UUID rawMaterialId);
}
