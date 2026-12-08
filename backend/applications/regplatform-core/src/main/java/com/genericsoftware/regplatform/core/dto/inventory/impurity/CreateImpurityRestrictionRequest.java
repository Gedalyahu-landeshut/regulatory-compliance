package com.genericsoftware.regplatform.core.dto.inventory.impurity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for creating a new impurity restriction.
 *
 * <p>
 * This DTO supports both simplified and advanced modes:
 * <ul>
 * <li><b>Simplified mode:</b> Only restrictionListId is provided (applicationsAndUses and maxConcentration are
 * null/empty)</li>
 * <li><b>Advanced mode:</b> All fields can be provided including concentration and applicationsAndUses</li>
 * </ul>
 *
 * <p>
 * The frontend determines which mode to use based on user interaction.
 *
 * @param restrictionListId Restriction list UUID (required, must exist in restriction_list table)
 * @param applicationsAndUsesIds List of application/use IDs (optional, references substance_application_and_use)
 * @param maxConcentration Maximum concentration with unit (optional, both value and unit required if present)
 * @param comment Additional comments (optional, max 1000 characters)
 * @since 1.0
 */
public record CreateImpurityRestrictionRequest(
        @NotNull(message = "{validation.restriction.list.id.not.null}") UUID restrictionListId,

        List<UUID> applicationsAndUsesIds,

        @Valid ConcentrationValueDto maxConcentration,

        @Size(max = 1000, message = "{validation.impurity.restriction.comment.size}") String comment) {
}
