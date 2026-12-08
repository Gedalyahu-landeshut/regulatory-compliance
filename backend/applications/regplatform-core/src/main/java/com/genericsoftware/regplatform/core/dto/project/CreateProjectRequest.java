package com.genericsoftware.regplatform.core.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for creating a Project.
 *
 * @param name the project name (required, unique)
 * @param code the project code (required, unique). The PRJ#### + optional galenic-code suffix format is only ever an
 * auto-suggestion ({@code ProjectCodeService#suggestCode}) - the user may freely edit it before submitting, so no
 * format is enforced here.
 * @param rinseStatusId the rinse status (required)
 * @param brandId the brand/client (optional)
 * @param formulationProductTypeId the product type (optional)
 * @param labId the internal lab (optional)
 * @param subcontractorId the subcontractor company (optional)
 * @param teamMemberUsernames usernames of team members to assign, resolved/created via
 * {@code TeamMemberService#findOrCreateByUsername} (optional)
 * @param targetLaunchDate the target launch date (optional)
 * @param templateId a milestone template to seed this project's milestones from (optional)
 * @since 1.0
 */
public record CreateProjectRequest(
        @NotBlank(message = "{validation.project.name.required}") @Size(max = 255,
                message = "{validation.project.name.size}") String name,
        @NotBlank(message = "{validation.project.code.required}") @Size(max = 20,
                message = "{validation.project.code.size}") String code,
        @NotNull(message = "{validation.project.rinse.status.required}") UUID rinseStatusId, UUID brandId,
        UUID formulationProductTypeId, UUID labId, UUID subcontractorId, List<String> teamMemberUsernames,
        LocalDate targetLaunchDate, UUID templateId) {
}
