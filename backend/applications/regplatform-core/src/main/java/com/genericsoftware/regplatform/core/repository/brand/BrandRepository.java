package com.genericsoftware.regplatform.core.repository.brand;

import com.genericsoftware.regplatform.core.domain.brand.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * JPA repository for Brand entities.
 *
 * @since 1.0
 */
@Repository
public interface BrandRepository extends JpaRepository<Brand, UUID>, JpaSpecificationExecutor<Brand> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    boolean existsByBrandCodeIgnoreCase(String brandCode);

    boolean existsByBrandCodeIgnoreCaseAndIdNot(String brandCode, UUID id);

    boolean existsByBrandType_Id(UUID brandTypeId);

    boolean existsByBrandStatus_Id(UUID brandStatusId);
}
