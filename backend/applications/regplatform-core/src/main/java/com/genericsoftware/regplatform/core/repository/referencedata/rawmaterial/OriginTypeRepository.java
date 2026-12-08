package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.OriginType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for OriginType entities.
 *
 * <p>
 * Provides CRUD and query methods for managing origin types used in raw material classification.
 *
 * @since 4.2.0
 */
@Repository
public interface OriginTypeRepository extends JpaRepository<OriginType, UUID> {

    /**
     * Checks if an origin type with the given name exists.
     *
     * @param name the name to check
     * @return true if exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Checks if an origin type with the given name exists, excluding a specific ID.
     *
     * @param name the name to check
     * @param id the ID to exclude from the check
     * @return true if exists (excluding the given ID), false otherwise
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    /**
     * Finds an origin type by its name (case-insensitive).
     *
     * @param name the name to search for
     * @return the matching origin type, if found
     */
    Optional<OriginType> findByNameIgnoreCase(String name);

    /**
     * Finds origin types by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of origin types matching the search term
     */
    Page<OriginType> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
