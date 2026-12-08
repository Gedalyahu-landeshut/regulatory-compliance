package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ChemicalCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for ChemicalCategory entities.
 *
 * <p>
 * Provides CRUD and query methods for managing chemical categories used in raw material class.
 *
 * @since 4.1.1
 */
@Repository
public interface ChemicalCategoryRepository extends JpaRepository<ChemicalCategory, UUID> {

    /**
     * Checks if a chemical category with the given name exists.
     *
     * @param name the name to check
     * @return true if exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Checks if a chemical category with the given name exists, excluding a specific ID.
     *
     * @param name the name to check
     * @param id the ID to exclude from the check
     * @return true if exists (excluding the given ID), false otherwise
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    /**
     * Finds a chemical category by its name (case-insensitive).
     *
     * @param name the name to search for
     * @return the matching category, if found
     */
    Optional<ChemicalCategory> findByNameIgnoreCase(String name);

    /**
     * Finds chemical categories by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of chemical categories matching the search term
     */
    Page<ChemicalCategory> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
