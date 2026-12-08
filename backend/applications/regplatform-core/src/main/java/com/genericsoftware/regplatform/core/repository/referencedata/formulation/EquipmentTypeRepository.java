package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for equipment type reference data.
 *
 * @since 1.0
 */
@Repository
public interface EquipmentTypeRepository extends JpaRepository<EquipmentType, UUID> {

    /**
     * Case-insensitive duplicate probe. An exact lookup, never a page of a search.
     *
     * @param name the (already trimmed) name
     * @return true if an equipment type with that name exists, ignoring case
     */
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    Page<EquipmentType> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
