package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for FormulationProductType reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface FormulationProductTypeRepository extends JpaRepository<FormulationProductType, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<FormulationProductType> findAllByActiveTrue();

    Page<FormulationProductType> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
