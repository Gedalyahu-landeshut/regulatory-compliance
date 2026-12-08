package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.AlternativeSupplierStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for updating an alternative supplier for a raw material.
 *
 * <p>
 * All fields will be updated if provided (null values will clear the field). If tradeName is updated, uniqueness will
 * be re-validated against other suppliers in the same site.
 * </p>
 *
 * @param supplierId the supplier company ID
 * @param manufacturerId the manufacturer company ID
 * @param distributorId the distributor company ID
 * @param tradeName the trade name (max 100 chars, must be unique per site if updated)
 * @param supplierCode the supplier's internal code (max 50 chars)
 * @param reachStatusId the REACH registration status ID
 * @param packSize the packaging size (max 4 decimals)
 * @param moq the minimum order quantity (max 4 decimals)
 * @param unitId the unit of measurement ID
 * @param averagePrice the average price in EUR (max 4 decimals)
 * @param priceUpdateDate the date price was last updated
 * @param dossierUpdated the date dossier was updated
 * @param leadTimeDays the lead time in days (>= 0)
 * @param status the supplier status
 * @param csarCode the CSAR code (max 50 chars)
 * @param chinaManufacturer whether this is a China manufacturer
 * @param chinaRmName the China raw material name
 * @since 5.1
 */
public record UpdateAlternativeSupplierRequest(UUID supplierId,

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
