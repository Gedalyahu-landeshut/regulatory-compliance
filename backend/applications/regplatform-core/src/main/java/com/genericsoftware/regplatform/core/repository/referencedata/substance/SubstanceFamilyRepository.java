package com.genericsoftware.regplatform.core.repository.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing SubstanceFamily entities.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceFamilyRepository
        extends JpaRepository<SubstanceFamily, UUID>, JpaSpecificationExecutor<SubstanceFamily> {

    /**
     * Finds a substance family by name.
     *
     * @param name family name
     * @return SubstanceFamily if found
     */
    Optional<SubstanceFamily> findByName(String name);

    /**
     * Checks if a substance family with the given name exists.
     *
     * @param name family name
     * @return true if exists
     */
    boolean existsByName(String name);

    /**
     * Checks if a substance family with the given name exists, excluding a specific ID.
     *
     * @param name family name
     * @param id family ID to exclude
     * @return true if exists
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds substance families by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of substance families matching the search term
     */
    Page<SubstanceFamily> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
