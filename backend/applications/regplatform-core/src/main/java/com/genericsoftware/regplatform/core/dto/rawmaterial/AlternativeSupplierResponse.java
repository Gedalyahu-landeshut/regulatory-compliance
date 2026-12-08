package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.AlternativeSupplierStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for an alternative supplier.
 *
 * <p>
 * Contains all fields of an alternative supplier including audit information and resolved relationships. Relationships
 * are denormalized to include names alongside IDs for easier client consumption.
 * </p>
 *
 * @param id the alternative supplier ID
 * @param rawMaterialId the raw material ID
 * @param siteId the site ID
 * @param siteName the site name (resolved)
 * @param supplierId the supplier company ID
 * @param supplierName the supplier company name (resolved)
 * @param manufacturerId the manufacturer company ID (optional)
 * @param manufacturerName the manufacturer company name (resolved, optional)
 * @param distributorId the distributor company ID (optional)
 * @param distributorName the distributor company name (resolved, optional)
 * @param tradeName the trade name
 * @param supplierCode the supplier's internal code
 * @param reachStatusId the REACH registration status ID
 * @param reachStatusCode the REACH registration status code (resolved)
 * @param packSize the packaging size
 * @param moq the minimum order quantity
 * @param unitId the unit of measurement ID (optional)
 * @param unitCode the unit code (resolved, optional)
 * @param averagePrice the average price in EUR
 * @param priceUpdateDate the date price was last updated
 * @param dossierUpdated the date dossier was updated
 * @param leadTimeDays the lead time in days
 * @param status the supplier status
 * @param csarCode the CSAR code
 * @param chinaManufacturer whether this is a China manufacturer
 * @param chinaRmName the China raw material name
 * @param createdDate the creation timestamp
 * @param createdBy the user who created this record
 * @param modifiedDate the last modification timestamp
 * @param modifiedBy the user who last modified this record
 * @since 5.1
 */
public record AlternativeSupplierResponse(UUID id, UUID rawMaterialId, UUID siteId, String siteName, UUID supplierId,
        String supplierName, UUID manufacturerId, String manufacturerName, UUID distributorId, String distributorName,
        String tradeName, String supplierCode, UUID reachStatusId, String reachStatusCode, BigDecimal packSize,
        BigDecimal moq, UUID unitId, String unitCode, BigDecimal averagePrice, LocalDate priceUpdateDate,
        LocalDate dossierUpdated, Integer leadTimeDays, AlternativeSupplierStatus status, String csarCode,
        Boolean chinaManufacturer, String chinaRmName, ZonedDateTime createdDate, String createdBy,
        ZonedDateTime modifiedDate, String modifiedBy) {
}
