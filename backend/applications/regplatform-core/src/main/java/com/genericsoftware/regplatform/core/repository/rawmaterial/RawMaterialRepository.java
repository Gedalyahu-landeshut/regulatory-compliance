package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RawMaterial entity with JPA and Specification support.
 *
 * <p>
 * Provides standard CRUD operations and custom queries for raw material lookup and uniqueness validation.
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialRepository extends JpaRepository<RawMaterial, UUID>, JpaSpecificationExecutor<RawMaterial> {

    /**
     * Finds a raw material by its commercial name.
     *
     * @param commercialName the unique commercial name
     * @return an Optional containing the RawMaterial if found
     */
    Optional<RawMaterial> findByCommercialName(String commercialName);

    /**
     * Checks if a raw material with the given commercial name exists.
     *
     * @param commercialName the commercial name to check
     * @return true if a raw material with this name exists, false otherwise
     */
    boolean existsByCommercialName(String commercialName);

    /**
     * Checks if a commercial name is already taken by a different raw material.
     *
     * <p>
     * Used during updates to validate uniqueness while excluding the current entity.
     *
     * @param commercialName the commercial name to check
     * @param id the ID of the current raw material (excluded from the check)
     * @return true if another raw material with this name exists, false otherwise
     */
    boolean existsByCommercialNameAndIdNot(String commercialName, UUID id);

    /**
     * Searches raw materials with optional filtering by commercial name, site, supplier, internal status, and raw
     * material code.
     *
     * <p>
     * Uses LEFT JOINs to include raw materials even if they don't have site, supplier, or internal status associations.
     * When a raw material has multiple sites, it will appear as multiple rows in the result (one per site). All filters
     * support partial matching (case-insensitive LIKE).
     *
     * <p>
     * Returns a page of {@link RawMaterialSearchResponse} records containing raw material search results with
     * site-specific details, supplier, internal status, and audit information.
     *
     * @param commercialName optional commercial name filter (partial match)
     * @param siteCode optional site code filter (partial match)
     * @param supplierCode optional supplier code filter (partial match)
     * @param internalStatusCode optional internal status code filter (partial match)
     * @param rawMaterialCode optional raw material code filter (partial match)
     * @param pageable pagination and sorting parameters
     * @return page of {@link RawMaterialSearchResponse} containing search results
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchResponse(
                   rm.id,
                   rm.commercialName,
                   s.code,
                   rms.rawmaterialCode,
                   sup.code,
                   mfgCo.name,
                   is.code,
                   is.color,
                   COALESCE(is.usableInFormula, false),
                   rm.createdDate,
                   rm.modifiedDate,
                   rm.createdBy,
                   rm.modifiedBy)
            FROM RawMaterial rm
            LEFT JOIN RawmaterialSite rms ON rms.rawmaterialId = rm.id
            LEFT JOIN Site s ON s.id = rms.siteId
            LEFT JOIN RawmaterialSupplier rmsup ON rmsup.rawmaterialId = rm.id
            LEFT JOIN Supplier sup ON sup.id = rmsup.supplierId
            LEFT JOIN RawmaterialManufacturer rmm ON rmm.rawmaterialId = rm.id
            LEFT JOIN Company mfgCo ON mfgCo.id = rmm.manufacturerCompanyId
            LEFT JOIN RawmaterialInternalStatus rmis ON rmis.rawmaterialId = rm.id
            LEFT JOIN InternalStatus is ON is.id = rmis.internalStatusId
            WHERE (LOWER(rm.commercialName) LIKE LOWER(CONCAT('%', :commercialName, '%')) OR :commercialName IS NULL)
              AND (LOWER(s.code) LIKE LOWER(CONCAT('%', :siteCode, '%')) OR :siteCode IS NULL)
              AND (LOWER(sup.code) LIKE LOWER(CONCAT('%', :supplierCode, '%')) OR :supplierCode IS NULL)
              AND (LOWER(is.code) LIKE LOWER(CONCAT('%', :internalStatusCode, '%')) OR :internalStatusCode IS NULL)
              AND (LOWER(rms.rawmaterialCode) LIKE LOWER(CONCAT('%', :rawMaterialCode, '%')) OR :rawMaterialCode IS NULL)
            """)
    Page<RawMaterialSearchResponse> searchRawMaterials(@Param("commercialName") String commercialName,
            @Param("siteCode") String siteCode, @Param("supplierCode") String supplierCode,
            @Param("internalStatusCode") String internalStatusCode, @Param("rawMaterialCode") String rawMaterialCode,
            Pageable pageable);

    /**
     * Finds every raw material where the given company is listed as the manufacturer, or as the supplier on at least
     * one of its sites.
     *
     * <p>
     * Each matching raw material is returned exactly once, ordered by commercial name. Denormalized manufacturer,
     * supplier, and product type names are resolved separately in the service layer (not projected here), since a raw
     * material can have multiple sites with different supplier companies and picking a single representative name is
     * business logic, not a query concern.
     *
     * @param companyId the company ID to match as manufacturer or supplier
     * @return the matching raw materials, ordered by commercial name
     */
    @Query("""
            SELECT DISTINCT rm FROM RawMaterial rm
            WHERE EXISTS (
                    SELECT 1 FROM RawmaterialManufacturer rmm
                    WHERE rmm.rawmaterialId = rm.id AND rmm.manufacturerCompanyId = :companyId)
               OR EXISTS (
                    SELECT 1 FROM RawmaterialSite rms
                    WHERE rms.rawmaterialId = rm.id AND rms.supplierCompanyId = :companyId)
            ORDER BY rm.commercialName
            """)
    List<RawMaterial> findWhereUsedByCompanyId(@Param("companyId") UUID companyId);

    /**
     * Resolves a set of raw materials for ONE site in ONE query (MP-690 AC7/AC9): the material's code, price, currency
     * and unit at that site, its supplier and its internal status, as a flat projection.
     *
     * <p>
     * Every join is to at most one row - {@code rawmaterial_site} is unique per (material, site), and
     * {@code rawmaterial_supplier} and {@code rawmaterial_internal_status} are unique per material - so each material
     * yields exactly one row, with {@code null} site fields when it has no association with the site. The supplier is
     * the site's supplier company when set, else the material's supplier reference.
     *
     * <p>
     * The manufacturer (MP-733) is global per material, not site-dependent: {@code rawmaterial_manufacturer} is unique
     * per material, so its join keeps one row per material too. The site name falls back to the manufacturer site's
     * city, as {@code RawmaterialManufacturerMapper} does.
     *
     * @param rawMaterialIds the raw materials; never empty - callers return early
     * @param siteId the site
     * @return one row per existing raw material, in no particular order
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSiteDataRow(
                   rm.id,
                   rm.commercialName,
                   rms.rawmaterialCode,
                   COALESCE(supCo.name, sup.name),
                   ist.code,
                   ist.color,
                   rms.pricePerUnit,
                   rms.currencyCode,
                   u.code,
                   mfr.name,
                   COALESCE(mfrSite.siteName, mfrSite.city))
            FROM RawMaterial rm
            LEFT JOIN RawmaterialSite rms ON rms.rawmaterialId = rm.id AND rms.siteId = :siteId
            LEFT JOIN Unit u ON u.id = rms.unitId
            LEFT JOIN Company supCo ON supCo.id = rms.supplierCompanyId
            LEFT JOIN RawmaterialSupplier rmsup ON rmsup.rawmaterialId = rm.id
            LEFT JOIN Supplier sup ON sup.id = rmsup.supplierId
            LEFT JOIN RawmaterialInternalStatus rmis ON rmis.rawmaterialId = rm.id
            LEFT JOIN InternalStatus ist ON ist.id = rmis.internalStatusId
            LEFT JOIN RawmaterialManufacturer rmm ON rmm.rawmaterialId = rm.id
            LEFT JOIN Company mfr ON mfr.id = rmm.manufacturerCompanyId
            LEFT JOIN CompanySite mfrSite ON mfrSite.id = rmm.manufacturerSiteId
            WHERE rm.id IN :rawMaterialIds
            """)
    List<RawMaterialSiteDataRow> findSiteDataRows(@Param("rawMaterialIds") Collection<UUID> rawMaterialIds,
            @Param("siteId") UUID siteId);

    /**
     * Finds every composition-eligible raw material matching a search term at one site, in ONE query (MP-690 AC2).
     *
     * <p>
     * A material matches when its commercial name or its code AT the site contains {@code term} (case-insensitive).
     * Nothing else is searched - not the supplier, the INCI names or the CAS numbers (user decision, 2026-10-04). Only
     * materials whose internal status is flagged {@code usableInFormula} are returned (MP-706); a material with no
     * status is excluded by the inner join.
     *
     * <p>
     * RANKED here, with the usual tiered typeahead ordering, and UNLIMITED. Match quality first - the field equals the
     * term, then starts with it, then contains it - and within each tier a match on the code at the site before a match
     * on the commercial name. Ties: commercial name, then id, so the order is stable.
     *
     * @param term the lower-cased, trimmed search term, e.g. {@code aqua}
     * @param siteId the site whose raw-material codes are searched
     * @return the matching raw materials, best match first
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCandidateRow(
                   rm.id,
                   rm.commercialName,
                   rms.rawmaterialCode)
            FROM RawMaterial rm
            JOIN RawmaterialInternalStatus rmis ON rmis.rawmaterialId = rm.id
            JOIN InternalStatus ist ON ist.id = rmis.internalStatusId
            LEFT JOIN RawmaterialSite rms ON rms.rawmaterialId = rm.id AND rms.siteId = :siteId
            WHERE ist.usableInFormula = true
              AND (LOWER(rm.commercialName) LIKE CONCAT('%', :term, '%')
                   OR LOWER(rms.rawmaterialCode) LIKE CONCAT('%', :term, '%'))
            ORDER BY
                CASE
                    WHEN LOWER(rms.rawmaterialCode) = :term THEN 0
                    WHEN LOWER(rm.commercialName) = :term THEN 1
                    WHEN LOWER(rms.rawmaterialCode) LIKE CONCAT(:term, '%') THEN 2
                    WHEN LOWER(rm.commercialName) LIKE CONCAT(:term, '%') THEN 3
                    WHEN LOWER(rms.rawmaterialCode) LIKE CONCAT('%', :term, '%') THEN 4
                    ELSE 5
                END,
                LOWER(rm.commercialName),
                rm.id
            """)
    List<RawMaterialCandidateRow> findFormulaCandidates(@Param("term") String term, @Param("siteId") UUID siteId);
}
