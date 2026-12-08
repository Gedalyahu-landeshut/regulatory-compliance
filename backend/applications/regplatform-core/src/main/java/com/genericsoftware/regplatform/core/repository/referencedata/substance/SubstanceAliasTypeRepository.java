package com.genericsoftware.regplatform.core.repository.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing AliasType entities.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceAliasTypeRepository
        extends JpaRepository<SubstanceAliasType, UUID>, JpaSpecificationExecutor<SubstanceAliasType> {

    /**
     * Finds an alias type by name.
     *
     * @param name alias type name
     * @return AliasType if found
     */
    Optional<SubstanceAliasType> findByName(String name);

    /**
     * Checks if an alias type with the given name exists.
     *
     * @param name alias type name
     * @return true if exists
     */
    boolean existsByName(String name);

    /**
     * Checks if an alias type with the given name exists, excluding a specific ID.
     *
     * @param name alias type name
     * @param id alias type ID to exclude
     * @return true if exists
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds alias types by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of alias types matching the search term
     */
    Page<SubstanceAliasType> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
