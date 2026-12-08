package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface GhsPCodeRepository extends JpaRepository<GhsPCode, UUID> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    Page<GhsPCode> findByCodeIgnoreCaseContaining(String search, Pageable pageable);
}
