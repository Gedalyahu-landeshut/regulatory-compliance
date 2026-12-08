package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SubstanceRestriction entities.
 *
 * <p>
 * Provides data access methods for regulatory restrictions with support for pagination, filtering, and dynamic search
 * via Specifications.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceRestrictionRepository
        extends JpaRepository<SubstanceRestriction, UUID>, JpaSpecificationExecutor<SubstanceRestriction> {

    /**
     * Finds all restrictions for a specific substance with pagination.
     *
     * @param substanceId the substance ID
     * @param pageable pagination information
     * @return page of restrictions for the substance
     */
    Page<SubstanceRestriction> findBySubstanceId(UUID substanceId, Pageable pageable);

    /**
     * Finds a restriction by ID and verifies it belongs to the specified substance.
     *
     * @param id the restriction ID
     * @param substanceId the substance ID
     * @return optional containing the restriction if found and belongs to the substance
     */
    Optional<SubstanceRestriction> findByIdAndSubstanceId(UUID id, UUID substanceId);

    /**
     * Checks if a restriction exists for the given substance ID.
     *
     * @param id the restriction ID
     * @param substanceId the substance ID
     * @return true if the restriction exists for the substance
     */
    boolean existsByIdAndSubstanceId(UUID id, UUID substanceId);

    /**
     * Finds a duplicate restriction based on all non-audit fields.
     *
     * <p>
     * Duplicate detection compares ALL fields except audit columns (id, createdDate, modifiedDate, createdBy,
     * modifiedBy). Applications are checked separately in the service layer as they involve a collection comparison.
     * NULL-safe comparison is used for all optional fields.
     *
     * @param substanceId the substance ID
     * @param countryCode the country code
     * @param substanceRestrictionType the restriction type enum
     * @param maximumPercentage the maximum percentage (nullable)
     * @param observations the observations (nullable)
     * @param internalComment the internal comment (nullable)
     * @param labelingRequirements the labeling requirements (nullable)
     * @param regulatoryReference the regulatory reference (nullable)
     * @param dateOfRevision the date of revision (nullable)
     * @param source the source (nullable)
     * @param regulatoryCategory the regulatory category (nullable)
     * @param safetyConcern the safety consent (nullable)
     * @param initialListingDate the initial listing date (nullable)
     * @param allowedUntil the allowed until date (nullable)
     * @param excludeId optional ID to exclude from search (for update operations)
     * @return optional containing the duplicate restriction if found
     */
    @Query("SELECT r FROM SubstanceRestriction r " + "WHERE r.substance.id = :substanceId "
            + "AND r.country.code = :countryCode " + "AND r.substanceRestrictionType = :substanceRestrictionType "
            + "AND (r.maximumPercentage = :maximumPercentage OR (r.maximumPercentage IS NULL AND CAST(:maximumPercentage AS BigDecimal) IS NULL)) "
            + "AND (r.observations = :observations OR (r.observations IS NULL AND CAST(:observations AS string) IS NULL)) "
            + "AND (r.internalComment = :internalComment OR (r.internalComment IS NULL AND CAST(:internalComment AS string) IS NULL)) "
            + "AND (r.labelingRequirements = :labelingRequirements OR (r.labelingRequirements IS NULL AND CAST(:labelingRequirements AS string) IS NULL)) "
            + "AND (r.regulatoryReference = :regulatoryReference OR (r.regulatoryReference IS NULL AND CAST(:regulatoryReference AS string) IS NULL)) "
            + "AND (r.dateOfRevision = :dateOfRevision OR (r.dateOfRevision IS NULL AND CAST(:dateOfRevision AS LocalDate) IS NULL)) "
            + "AND (r.source = :source OR (r.source IS NULL AND CAST(:source AS string) IS NULL)) "
            + "AND (r.regulatoryCategory = :regulatoryCategory OR (r.regulatoryCategory IS NULL AND CAST(:regulatoryCategory AS string) IS NULL)) "
            + "AND (r.safetyConcern = :safetyConcern OR (r.safetyConcern IS NULL AND CAST(:safetyConcern AS string) IS NULL)) "
            + "AND (r.initialListingDate = :initialListingDate OR (r.initialListingDate IS NULL AND CAST(:initialListingDate AS LocalDate) IS NULL)) "
            + "AND (r.allowedUntil = :allowedUntil OR (r.allowedUntil IS NULL AND CAST(:allowedUntil AS LocalDate) IS NULL)) "
            + "AND (:excludeId IS NULL OR r.id <> :excludeId)")
    Optional<SubstanceRestriction> findPotentialDuplicate(UUID substanceId, String countryCode,
            SubstanceRestrictionType substanceRestrictionType, BigDecimal maximumPercentage, String observations,
            String internalComment, String labelingRequirements, String regulatoryReference, LocalDate dateOfRevision,
            String source, String regulatoryCategory, String safetyConcern, LocalDate initialListingDate,
            LocalDate allowedUntil, UUID excludeId);

    /**
     * Finds ALL potential duplicate restrictions based on all non-audit fields.
     *
     * <p>
     * Returns all restrictions that match all non-audit fields except ID and audit columns. Applications are checked
     * separately in the service layer as they involve a collection comparison. NULL-safe comparison is used for all
     * optional fields.
     *
     * @param substanceId the substance ID
     * @param countryCode the country code
     * @param substanceRestrictionType the restriction type enum
     * @param maximumPercentage the maximum percentage (nullable)
     * @param observations the observations (nullable)
     * @param internalComment the internal comment (nullable)
     * @param labelingRequirements the labeling requirements (nullable)
     * @param regulatoryReference the regulatory reference (nullable)
     * @param dateOfRevision the date of revision (nullable)
     * @param source the source (nullable)
     * @param regulatoryCategory the regulatory category (nullable)
     * @param safetyConcern the safety consent (nullable)
     * @param initialListingDate the initial listing date (nullable)
     * @param allowedUntil the allowed until date (nullable)
     * @param excludeId optional ID to exclude from search (for update operations)
     * @return list of all matching duplicate restrictions
     */
    @Query("SELECT r FROM SubstanceRestriction r " + "WHERE r.substance.id = :substanceId "
            + "AND r.country.code = :countryCode " + "AND r.substanceRestrictionType = :substanceRestrictionType "
            + "AND (r.maximumPercentage = :maximumPercentage OR (r.maximumPercentage IS NULL AND CAST(:maximumPercentage AS java.math.BigDecimal) IS NULL)) "
            + "AND (r.observations = :observations OR (r.observations IS NULL AND CAST(:observations AS string) IS NULL)) "
            + "AND (r.internalComment = :internalComment OR (r.internalComment IS NULL AND CAST(:internalComment AS string) IS NULL)) "
            + "AND (r.labelingRequirements = :labelingRequirements OR (r.labelingRequirements IS NULL AND CAST(:labelingRequirements AS string) IS NULL)) "
            + "AND (r.regulatoryReference = :regulatoryReference OR (r.regulatoryReference IS NULL AND CAST(:regulatoryReference AS string) IS NULL)) "
            + "AND (r.dateOfRevision = :dateOfRevision OR (r.dateOfRevision IS NULL AND CAST(:dateOfRevision AS java.time.LocalDate) IS NULL)) "
            + "AND (r.source = :source OR (r.source IS NULL AND CAST(:source AS string) IS NULL)) "
            + "AND (r.regulatoryCategory = :regulatoryCategory OR (r.regulatoryCategory IS NULL AND CAST(:regulatoryCategory AS string) IS NULL)) "
            + "AND (r.safetyConcern = :safetyConcern OR (r.safetyConcern IS NULL AND CAST(:safetyConcern AS string) IS NULL)) "
            + "AND (r.initialListingDate = :initialListingDate OR (r.initialListingDate IS NULL AND CAST(:initialListingDate AS java.time.LocalDate) IS NULL)) "
            + "AND (r.allowedUntil = :allowedUntil OR (r.allowedUntil IS NULL AND CAST(:allowedUntil AS java.time.LocalDate) IS NULL)) "
            + "AND (:excludeId IS NULL OR r.id <> :excludeId)")
    List<SubstanceRestriction> findAllPotentialDuplicates(UUID substanceId, String countryCode,
            SubstanceRestrictionType substanceRestrictionType, java.math.BigDecimal maximumPercentage,
            String observations, String internalComment, String labelingRequirements, String regulatoryReference,
            java.time.LocalDate dateOfRevision, String source, String regulatoryCategory, String safetyConcern,
            java.time.LocalDate initialListingDate, java.time.LocalDate allowedUntil, UUID excludeId);

    /**
     * Checks if a country is referenced by any substance restriction.
     *
     * <p>
     * Used to prevent deletion of countries that are currently in use.
     *
     * @param countryCode the country code
     * @return true if the country is referenced by at least one restriction
     */
    boolean existsByCountryCode(String countryCode);

    /**
     * Counts how many restrictions reference a specific country.
     *
     * @param countryCode the country code
     * @return the number of restrictions using this country
     */
    long countByCountryCode(String countryCode);

    /**
     * Checks if a substance application and use is referenced by any substance restriction.
     *
     * <p>
     * Used to prevent deletion of applicationsAndUses that are currently in use. Checks the many-to-many relationship
     * through the restriction_applications join table.
     *
     * @param applicationId the application ID
     * @return true if the application is referenced by at least one restriction
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM SubstanceRestriction r "
            + "JOIN r.substanceApplicationsAndUses a WHERE a.id = :applicationId")
    boolean existsBySubstanceApplicationsAndUsesId(UUID applicationId);

    /**
     * Counts how many restrictions reference a specific substance application and use.
     *
     * @param applicationId the application ID
     * @return the number of restrictions using this application
     */
    @Query("SELECT COUNT(r) FROM SubstanceRestriction r "
            + "JOIN r.substanceApplicationsAndUses a WHERE a.id = :applicationId")
    long countBySubstanceApplicationsAndUsesId(UUID applicationId);
}
