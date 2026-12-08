package com.genericsoftware.regplatform.core.repository.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing SubstanceClass entities.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceClassRepository
        extends JpaRepository<SubstanceClass, UUID>, JpaSpecificationExecutor<SubstanceClass> {

    /**
     * Finds a class by name.
     *
     * @param name class name
     * @return SubstanceClass if found
     */
    Optional<SubstanceClass> findByName(String name);

    /**
     * Checks if a class with the given name exists.
     *
     * @param name class name
     * @return true if exists
     */
    boolean existsByName(String name);

    /**
     * Checks if a class with the given name exists, excluding a specific ID.
     *
     * @param name class name
     * @param id class ID to exclude
     * @return true if exists
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds classes by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of classes matching the search term
     */
    Page<SubstanceClass> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
