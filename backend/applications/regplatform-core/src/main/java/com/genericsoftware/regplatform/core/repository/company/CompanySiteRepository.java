package com.genericsoftware.regplatform.core.repository.company;

import com.genericsoftware.regplatform.core.domain.company.CompanySite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for CompanySite entities.
 *
 * @since 1.0
 */
@Repository
public interface CompanySiteRepository extends JpaRepository<CompanySite, UUID> {

    List<CompanySite> findByCompanyId(UUID companyId);

    Optional<CompanySite> findByIdAndCompanyId(UUID id, UUID companyId);

    List<CompanySite> findByIdIn(Collection<UUID> ids);
}
