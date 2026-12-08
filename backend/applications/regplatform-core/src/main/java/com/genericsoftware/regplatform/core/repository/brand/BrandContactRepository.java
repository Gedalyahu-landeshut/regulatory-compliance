package com.genericsoftware.regplatform.core.repository.brand;

import com.genericsoftware.regplatform.core.domain.brand.BrandContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for BrandContact entities.
 *
 * @since 1.0
 */
@Repository
public interface BrandContactRepository extends JpaRepository<BrandContact, UUID> {

    List<BrandContact> findByBrandIdOrderByLastNameAscFirstNameAsc(UUID brandId);

    boolean existsByIdAndBrandId(UUID id, UUID brandId);

    void deleteByBrandId(UUID brandId);
}
