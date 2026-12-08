package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RawmaterialSite entities.
 *
 * <p>
 * Provides data access methods for raw material and site associations.
 *
 * @since 1.0
 */
@Repository
public interface RawmaterialSiteRepository extends JpaRepository<RawmaterialSite, UUID> {

    /**
     * Finds a raw material site by raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return optional containing the raw material site if found
     */
    Optional<RawmaterialSite> findByRawmaterialId(UUID rawmaterialId);

    /**
     * Checks if a raw material site exists for the given raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return true if a raw material site exists for the raw material
     */
    boolean existsByRawmaterialId(UUID rawmaterialId);

    /**
     * Finds all raw material sites by raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return list of raw material sites for the given raw material
     */
    List<RawmaterialSite> findAllByRawmaterialId(UUID rawmaterialId);

    /**
     * Finds all raw material sites for a set of raw material IDs.
     *
     * @param rawmaterialIds the raw material IDs
     * @return list of raw material sites for the given raw materials
     */
    List<RawmaterialSite> findAllByRawmaterialIdIn(Collection<UUID> rawmaterialIds);

    /**
     * Finds a raw material site association by raw material ID and site ID.
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the site ID
     * @return optional containing the raw material site if found
     */
    Optional<RawmaterialSite> findByRawmaterialIdAndSiteId(UUID rawmaterialId, UUID siteId);

    /**
     * Checks if a raw material site association already exists for the given raw material and site.
     *
     * <p>
     * Used to prevent duplicate associations when creating new raw material site assignments.
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the site ID
     * @return true if the association exists
     * @since 3.1.1
     */
    boolean existsByRawmaterialIdAndSiteId(UUID rawmaterialId, UUID siteId);

    /**
     * Checks if a raw material site association exists excluding a specific ID.
     *
     * <p>
     * Used during updates to prevent false duplicate detection when updating the same record. This method checks if
     * another record (not the one being updated) has the same rawmaterial-site combination.
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the site ID
     * @param id the ID to exclude from the check (the record being updated)
     * @return true if a duplicate exists (excluding the given ID)
     * @since 3.1.1
     */
    boolean existsByRawmaterialIdAndSiteIdAndIdNot(UUID rawmaterialId, UUID siteId, UUID id);

    /**
     * Finds the highest numeric value from codes with the given prefix.
     *
     * <p>
     * Searches for rawmaterial_code values that start with the given prefix and returns the highest numeric suffix.
     * Codes are expected to be in the format: PREFIX-XXXX (e.g., SAMP-8156). Returns an empty Optional if no codes with
     * the prefix exist.
     *
     * @param prefix the code prefix (e.g., "SAMP-")
     * @return optional containing the highest numeric value found, or empty if none exist
     * @since 1.0
     */
    @Query(value = """
            SELECT CAST(SUBSTRING(rawmaterial_code, LENGTH(:prefix) + 1) AS INTEGER) as number
            FROM rawmaterial_site
            WHERE rawmaterial_code LIKE CONCAT(:prefix, '%')
            ORDER BY number DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<Integer> findHighestCodeNumber(String prefix);
}
