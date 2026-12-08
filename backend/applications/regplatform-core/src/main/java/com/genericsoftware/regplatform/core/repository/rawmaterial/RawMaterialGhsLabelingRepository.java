package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialGhsLabeling;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RawMaterialGhsLabelingRepository extends JpaRepository<RawMaterialGhsLabeling, UUID> {

    boolean existsByRawMaterialId(UUID rawMaterialId);
}
