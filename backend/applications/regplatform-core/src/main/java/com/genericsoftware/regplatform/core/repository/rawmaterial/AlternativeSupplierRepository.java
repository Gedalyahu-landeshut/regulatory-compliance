package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.AlternativeSupplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AlternativeSupplier entities.
 *
 * <p>
 * Manages alternative suppliers for raw materials, supporting CRUD operations and custom queries to handle the unique
 * constraint on (rawMaterialId, siteId, tradeName).
 * </p>
 *
 * @since 5.1
 */
@Repository
public interface AlternativeSupplierRepository
        extends JpaRepository<AlternativeSupplier, UUID>, JpaSpecificationExecutor<AlternativeSupplier> {

    /**
     * Finds all alternative suppliers for a specific raw material (paginated).
     *
     * @param rawMaterialId the raw material ID
     * @param pageable pagination parameters with sorting
     * @return a page of alternative suppliers
     */
    Page<AlternativeSupplier> findByRawMaterialId(UUID rawMaterialId, Pageable pageable);

    /**
     * Finds all alternative suppliers for a specific raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return a list of alternative suppliers
     */
    List<AlternativeSupplier> findByRawMaterialId(UUID rawMaterialId);

    /**
     * Finds all alternative suppliers for a specific raw material and site.
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site ID
     * @return a list of alternative suppliers for the given site
     */
    List<AlternativeSupplier> findByRawMaterialIdAndSiteId(UUID rawMaterialId, UUID siteId);

    /**
     * Finds all alternative suppliers for a specific raw material and site (paginated).
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site ID
     * @param pageable pagination parameters
     * @return a page of alternative suppliers
     */
    Page<AlternativeSupplier> findByRawMaterialIdAndSiteId(UUID rawMaterialId, UUID siteId, Pageable pageable);

    /**
     * Finds an alternative supplier by raw material ID, site ID, and trade name.
     *
     * <p>
     * This method respects the unique constraint (rawMaterialId, siteId, tradeName).
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site ID
     * @param tradeName the trade name
     * @return the alternative supplier if found
     */
    Optional<AlternativeSupplier> findByRawMaterialIdAndSiteIdAndTradeName(UUID rawMaterialId, UUID siteId,
            String tradeName);

    /**
     * Checks if an alternative supplier exists with the same trade name in the same site, excluding a specific supplier
     * ID.
     *
     * <p>
     * This is used during updates to validate that the new trade name doesn't conflict with existing suppliers in the
     * same site.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site ID
     * @param tradeName the trade name
     * @param supplierId the alternative supplier ID to exclude
     * @return true if a conflicting supplier exists
     */
    boolean existsByRawMaterialIdAndSiteIdAndTradeNameAndIdNot(UUID rawMaterialId, UUID siteId, String tradeName,
            UUID supplierId);

    /**
     * Checks if an alternative supplier exists with the same trade name in the same site.
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site ID
     * @param tradeName the trade name
     * @return true if a supplier with this trade name exists in the site
     */
    boolean existsByRawMaterialIdAndSiteIdAndTradeName(UUID rawMaterialId, UUID siteId, String tradeName);

    /**
     * Deletes all alternative suppliers for a specific raw material.
     *
     * <p>
     * This is useful for cascade delete operations when deleting a raw material.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     */
    void deleteByRawMaterialId(UUID rawMaterialId);

    /**
     * Counts the total number of alternative suppliers for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return the count of alternative suppliers
     */
    int countByRawMaterialId(UUID rawMaterialId);
}
