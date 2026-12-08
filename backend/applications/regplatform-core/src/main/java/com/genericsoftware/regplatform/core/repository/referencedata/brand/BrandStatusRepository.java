package com.genericsoftware.regplatform.core.repository.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for BrandStatus reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface BrandStatusRepository extends JpaRepository<BrandStatus, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<BrandStatus> findAllByActiveTrue();

    Page<BrandStatus> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<BrandStatus> findByNameIgnoreCase(String name);
}
