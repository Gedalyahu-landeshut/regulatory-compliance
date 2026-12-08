package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Site reference data entities.
 *
 * <p>
 * Provides data access methods for site reference data.
 *
 * @since 1.0
 */
@Repository
public interface SiteReferenceDataRepository extends JpaRepository<Site, UUID> {

    /**
     * Finds a site by its code.
     *
     * @param code the site code
     * @return optional containing the site if found
     */
    Optional<Site> findByCode(String code);

    /**
     * Checks if a site with the given code exists.
     *
     * @param code the site code
     * @return true if a site with the code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks if a site with the given code exists, excluding a specific ID.
     *
     * <p>
     * Used for duplicate code validation during updates.
     *
     * @param code the site code
     * @param id the ID to exclude from the search
     * @return true if a site with the code exists (excluding the given ID)
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds sites by code or name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of sites matching the search term in code or name
     */
    @Query("SELECT s FROM Site s WHERE LOWER(s.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Site> searchByCodeOrName(@Param("search") String search, Pageable pageable);
}
