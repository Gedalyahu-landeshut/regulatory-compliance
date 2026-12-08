package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.AlternativeSupplierStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a new alternative supplier for a raw material.
 *
 * <p>
 * All required fields must be provided. Optional fields can be null. Trade name must be unique per combination of
 * (rawMaterialId, siteId).
 * </p>
 *
 * @param siteId the site ID (required)
 * @param supplierId the supplier company ID (required)
 * @param manufacturerId the manufacturer company ID (optional)
 * @param distributorId the distributor company ID (optional)
 * @param tradeName the trade name (required, max 100 chars, unique per site)
 * @param supplierCode the supplier's internal code (optional, max 50 chars)
 * @param reachStatusId the REACH registration status ID (optional)
 * @param packSize the packaging size in specified unit (optional, max 4 decimals)
 * @param moq the minimum order quantity (optional, max 4 decimals)
 * @param unitId the unit of measurement ID (optional)
 * @param averagePrice the average price in EUR (optional, max 4 decimals)
 * @param priceUpdateDate the date price was last updated (optional)
 * @param dossierUpdated the date dossier was updated (optional)
 * @param leadTimeDays the lead time in days (optional, >= 0)
 * @param status the supplier status (defaults to ACTIVE)
 * @param csarCode the CSAR code (optional, max 50 chars)
 * @param chinaManufacturer whether this is a China manufacturer (optional)
 * @param chinaRmName the China raw material name (optional)
 * @since 5.1
 */
public record CreateAlternativeSupplierRequest(
        @NotNull(message = "{validation.alternative.supplier.site.required}") UUID siteId,

        @NotNull(message = "{validation.alternative.supplier.supplier.required}") UUID supplierId,

        UUID manufacturerId,

        UUID distributorId,

        @NotBlank(message = "{validation.alternative.supplier.trade.name.required}") @Size(max = 100,
                message = "{validation.alternative.supplier.trade.name.size}") String tradeName,

        @Size(max = 50, message = "{validation.alternative.supplier.supplier.code.size}") String supplierCode,

        UUID reachStatusId,

        @DecimalMin(value = "0.0001", message = "{validation.alternative.supplier.pack.size.min}") @DecimalMax(
                value = "99999.9999", message = "{validation.alternative.supplier.pack.size.max}") BigDecimal packSize,

        @DecimalMin(value = "0.0001", message = "{validation.alternative.supplier.moq.min}") @DecimalMax(
                value = "99999.9999", message = "{validation.alternative.supplier.moq.max}") BigDecimal moq,

        UUID unitId,

        @DecimalMin(value = "0.0000", message = "{validation.alternative.supplier.price.min}") @DecimalMax(
                value = "99999.9999", message = "{validation.alternative.supplier.price.max}") BigDecimal averagePrice,

        LocalDate priceUpdateDate,

        LocalDate dossierUpdated,

        @PositiveOrZero(message = "{validation.alternative.supplier.lead.time.positive}") Integer leadTimeDays,

        AlternativeSupplierStatus status,

        @Size(max = 50, message = "{validation.alternative.supplier.csar.code.size}") String csarCode,

        Boolean chinaManufacturer,

        String chinaRmName) {
}
