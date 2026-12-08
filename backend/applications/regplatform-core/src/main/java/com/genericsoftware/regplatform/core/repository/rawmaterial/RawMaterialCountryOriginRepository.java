package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCountryOrigin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialCountryOrigin entities.
 *
 * <p>
 * Provides CRUD and query methods for managing raw material country-level geographic sourcing breakdowns.
 *
 * @since 4.1.1
 */
@Repository
public interface RawMaterialCountryOriginRepository extends JpaRepository<RawMaterialCountryOrigin, UUID> {

    /**
     * Finds all country origins for a given raw material, ordered by display order.
     *
     * @param rawMaterialId the raw material ID
     * @return list of country origins
     */
    List<RawMaterialCountryOrigin> findByRawMaterialIdOrderByDisplayOrder(UUID rawMaterialId);

    /**
     * Finds a country origin by its raw material ID and country code.
     *
     * @param rawMaterialId the raw material ID
     * @param countryCode the country code
     * @return the matching country origin, if found
     */
    Optional<RawMaterialCountryOrigin> findByRawMaterialIdAndCountryCode(UUID rawMaterialId, String countryCode);

    /**
     * Checks if a country origin exists for the given raw material and country.
     *
     * @param rawMaterialId the raw material ID
     * @param countryCode the country code
     * @return true if exists, false otherwise
     */
    boolean existsByRawMaterialIdAndCountryCode(UUID rawMaterialId, String countryCode);

    /**
     * Deletes all country origins for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     */
    void deleteByRawMaterialId(UUID rawMaterialId);
}
