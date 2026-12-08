package com.genericsoftware.regplatform.core.repository.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing SubstanceAllergenGroup entities.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceAllergenGroupRepository
        extends JpaRepository<SubstanceAllergenGroup, UUID>, JpaSpecificationExecutor<SubstanceAllergenGroup> {

    /**
     * Finds an allergen group by name.
     *
     * @param name allergen group name
     * @return SubstanceAllergenGroup if found
     */
    Optional<SubstanceAllergenGroup> findByName(String name);

    /**
     * Checks if an allergen group with the given name exists.
     *
     * @param name allergen group name
     * @return true if exists
     */
    boolean existsByName(String name);

    /**
     * Checks if an allergen group with the given name exists, excluding a specific ID.
     *
     * @param name allergen group name
     * @param id allergen group ID to exclude
     * @return true if exists
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds allergen groups by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of allergen groups matching the search term
     */
    Page<SubstanceAllergenGroup> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
