package com.genericsoftware.regplatform.core.dto.project;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Full detail response DTO for Project (Project detail page).
 *
 * <p>
 * The brief, pricing, samples and regulatory components (MP-729) are {@code null} - or an empty list - when not set.
 * Each reference is flattened to its id/code and display name. A currency, unit, application/use or country that was
 * deactivated after it was saved is still returned as saved.
 *
 * @param isLate derived at read time from {@code targetLaunchDate} and status - never stored
 * @param targetConsumer the brief's target consumer, {@code null} when not set
 * @param claims the brief's claims, {@code null} when not set
 * @param formulationConstraints the brief's formulation constraints, {@code null} when not set
 * @param packagingConstraints the brief's packaging constraints, {@code null} when not set
 * @param currencyCode the pricing currency code, {@code null} when not set - there is no default currency
 * @param currencyName the pricing currency's name, {@code null} when no currency is set
 * @param costPriceTarget the cost price target in {@code currencyCode}, {@code null} when not set
 * @param distributorPriceTarget the distributor price target in {@code currencyCode}, {@code null} when not set
 * @param retailPriceTarget the retail price target in {@code currencyCode}, {@code null} when not set
 * @param sampleQuantity the sample quantity, {@code null} when not set; set exactly when its unit is set
 * @param sampleQuantityUnitId the sample quantity's unit (a Count unit), {@code null} when not set
 * @param sampleQuantityUnitCode that unit's code, {@code null} when not set
 * @param sampleQuantityUnitName that unit's name, {@code null} when not set
 * @param bulkWeight the bulk weight, {@code null} when not set; set exactly when its unit is set
 * @param bulkWeightUnitId the bulk weight's unit (a Weight unit), {@code null} when not set
 * @param bulkWeightUnitCode that unit's code, {@code null} when not set
 * @param bulkWeightUnitName that unit's name, {@code null} when not set
 * @param applicationUses the targeted applications/uses, sorted by name; empty when none
 * @param targetMarkets the target markets, sorted by name; empty when none
 * @since 1.0
 */
public record ProjectResponse(UUID id, String name, String code, UUID rinseStatusId, String rinseStatusName,
        UUID projectStatusId, String projectStatusName, String statusReason, UUID brandId, String brandName,
        UUID formulationProductTypeId, String formulationProductTypeName, UUID labId, String labName,
        UUID subcontractorId, String subcontractorName, LocalDate targetLaunchDate, boolean isLate,
        UUID sourceTemplateId, String comment, String targetConsumer, String claims, String formulationConstraints,
        String packagingConstraints, String currencyCode, String currencyName, BigDecimal costPriceTarget,
        BigDecimal distributorPriceTarget, BigDecimal retailPriceTarget, BigDecimal sampleQuantity,
        UUID sampleQuantityUnitId, String sampleQuantityUnitCode, String sampleQuantityUnitName, BigDecimal bulkWeight,
        UUID bulkWeightUnitId, String bulkWeightUnitCode, String bulkWeightUnitName,
        List<ProjectApplicationUseResponse> applicationUses, List<ProjectTargetMarketResponse> targetMarkets,
        List<ProjectTeamMemberResponse> team, List<ProjectMilestoneResponse> milestones,
        List<ProjectStatusHistoryResponse> statusHistory, ZonedDateTime createdDate, ZonedDateTime modifiedDate,
        String createdBy, String modifiedBy) {
}
