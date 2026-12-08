package com.genericsoftware.regplatform.core.repository.company;

import com.genericsoftware.regplatform.core.domain.company.CompanyContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * JPA repository for CompanyContact entities.
 *
 * @since 1.0
 */
@Repository
public interface CompanyContactRepository extends JpaRepository<CompanyContact, UUID> {

    List<CompanyContact> findBySiteIdIn(Collection<UUID> siteIds);

    void deleteAllBySiteIdIn(Collection<UUID> siteIds);
}
