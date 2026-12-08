package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialGhsRisk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RawMaterialGhsRiskRepository extends JpaRepository<RawMaterialGhsRisk, UUID> {

    boolean existsByRawMaterialId(UUID rawMaterialId);
}
