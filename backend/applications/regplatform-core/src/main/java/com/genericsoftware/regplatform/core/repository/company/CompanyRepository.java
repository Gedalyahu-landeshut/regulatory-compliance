package com.genericsoftware.regplatform.core.repository.company;

import com.genericsoftware.regplatform.core.domain.company.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * JPA repository for Company entities.
 *
 * @since 1.0
 */
@Repository
public interface CompanyRepository extends JpaRepository<Company, UUID>, JpaSpecificationExecutor<Company> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    boolean existsByCompanyCode(String companyCode);

    boolean existsByCompanyCodeAndIdNot(String companyCode, UUID id);

    List<Company> findByIdIn(Collection<UUID> ids);

    boolean existsByCompanyTypes_Id(UUID companyTypeId);
}
