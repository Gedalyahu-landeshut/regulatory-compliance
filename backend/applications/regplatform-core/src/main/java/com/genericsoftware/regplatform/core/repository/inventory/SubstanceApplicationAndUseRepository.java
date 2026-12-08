package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SubstanceApplicationAndUse entities.
 *
 * <p>
 * Provides data access methods for application reference data used in regulatory restrictions. Supports filtering by
 * category and searching by name.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceApplicationAndUseRepository extends JpaRepository<SubstanceApplicationAndUse, UUID> {

    /**
     * Finds substanceApplicationsAndUses by category.
     *
     * @param category the application category
     * @return list of substanceApplicationsAndUses in the specified category
     */
    List<SubstanceApplicationAndUse> findByCategory(SubstanceApplicationAndUseCategory category);

    /**
     * Finds substanceApplicationsAndUses whose name contains the given search term (case-insensitive).
     *
     * @param search the search term
     * @return list of matching substanceApplicationsAndUses
     */
    List<SubstanceApplicationAndUse> findByNameContainingIgnoreCase(String search);

    /**
     * Finds substanceApplicationsAndUses by category and name search (case-insensitive).
     *
     * @param category the application category
     * @param search the search term
     * @return list of matching substanceApplicationsAndUses
     */
    List<SubstanceApplicationAndUse> findByCategoryAndNameContainingIgnoreCase(
            SubstanceApplicationAndUseCategory category, String search);

    /**
     * Finds a substanceApplicationAndUse by exact name.
     *
     * @param name the application name
     * @return optional containing the application if found
     */
    Optional<SubstanceApplicationAndUse> findByName(String name);

    /**
     * Checks if a substanceApplicationAndUse with the given name exists.
     *
     * @param name the application name
     * @return true if an application with the name exists
     */
    boolean existsByName(String name);

    /**
     * Checks if a substanceApplicationAndUse with the given name exists, excluding a specific ID.
     *
     * <p>
     * Used for duplicate name validation during updates.
     *
     * @param name the application name
     * @param id the ID to exclude from the search
     * @return true if an application with the name exists (excluding the given ID)
     */
    boolean existsByNameAndIdNot(String name, UUID id);
}
