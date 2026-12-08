package com.genericsoftware.regplatform.core.repository.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing SubstanceFunction entities.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceFunctionRepository
        extends JpaRepository<SubstanceFunction, UUID>, JpaSpecificationExecutor<SubstanceFunction> {

    /**
     * Finds a substance function by name.
     *
     * @param name function name
     * @return SubstanceFunction if found
     */
    Optional<SubstanceFunction> findByName(String name);

    /**
     * Checks if a substance function with the given name exists.
     *
     * @param name function name
     * @return true if exists
     */
    boolean existsByName(String name);

    /**
     * Checks if a substance function with the given name exists, excluding a specific ID.
     *
     * @param name function name
     * @param id function ID to exclude
     * @return true if exists
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds substance functions by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of substance functions matching the search term
     */
    Page<SubstanceFunction> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
