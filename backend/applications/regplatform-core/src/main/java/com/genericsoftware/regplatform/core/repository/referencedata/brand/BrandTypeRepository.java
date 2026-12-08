package com.genericsoftware.regplatform.core.repository.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for BrandType reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface BrandTypeRepository extends JpaRepository<BrandType, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<BrandType> findAllByActiveTrue();

    Page<BrandType> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
