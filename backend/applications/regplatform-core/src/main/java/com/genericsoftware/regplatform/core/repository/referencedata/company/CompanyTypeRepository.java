package com.genericsoftware.regplatform.core.repository.referencedata.company;

import com.genericsoftware.regplatform.core.domain.referencedata.company.CompanyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for CompanyType reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface CompanyTypeRepository extends JpaRepository<CompanyType, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<CompanyType> findAllByActiveTrue();

    Page<CompanyType> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
