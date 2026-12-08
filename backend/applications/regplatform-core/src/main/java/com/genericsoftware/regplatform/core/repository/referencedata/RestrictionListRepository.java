package com.genericsoftware.regplatform.core.repository.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RestrictionList entity.
 *
 * <p>
 * Primary key is UUID. Name is unique identifier for business operations.
 *
 * @since 1.0
 */
@Repository
public interface RestrictionListRepository extends JpaRepository<RestrictionList, UUID> {

    Optional<RestrictionList> findByName(String name);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds restriction lists by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of restriction lists matching the search term
     */
    Page<RestrictionList> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
