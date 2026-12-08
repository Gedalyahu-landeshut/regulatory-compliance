package com.genericsoftware.regplatform.core.repository.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Country entities.
 *
 * <p>
 * Provides data access methods for country reference data used in regulatory restrictions.
 *
 * @since 1.0
 */
@Repository
public interface CountryRepository extends JpaRepository<Country, String> {

    /**
     * Finds a country by its code.
     *
     * @param code the country code
     * @return optional containing the country if found
     */
    Optional<Country> findByCode(String code);

    /**
     * Finds countries whose name contains the given search term (case-insensitive).
     *
     * @param search the search term
     * @return list of matching countries
     */
    List<Country> findByNameContainingIgnoreCase(String search);

    /**
     * Finds all countries ordered by name in ascending order
     *
     * @return list of all countries sorted alphabetically by name
     */
    List<Country> findAllByOrderByNameAsc();

    /**
     * Finds countries whose name contains the given search term (case-insensitive), ordered by name in ascending order.
     *
     * @param search the search term
     * @return list of matching countries sorted alphabetically by name
     */
    List<Country> findByNameContainingIgnoreCaseOrderByNameAsc(String search);

    /**
     * Checks if a country with the given code exists.
     *
     * @param code the country code
     * @return true if a country with the code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if a country with the given name exists, excluding a specific code.
     *
     * <p>
     * Used for duplicate name validation during updates.
     *
     * @param name the country name
     * @param code the code to exclude from the search
     * @return true if a country with the name exists (excluding the given code)
     */
    boolean existsByNameAndCodeNot(String name, String code);

    /**
     * Finds countries by code or name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of countries matching the search term in code or name
     */
    @Query("SELECT c FROM Country c WHERE LOWER(c.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Country> searchByCodeOrName(@Param("search") String search, Pageable pageable);
}
