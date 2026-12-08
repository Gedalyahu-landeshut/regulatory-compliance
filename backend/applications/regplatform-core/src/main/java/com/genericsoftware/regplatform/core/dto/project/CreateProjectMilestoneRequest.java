package com.genericsoftware.regplatform.core.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request DTO for appending a milestone to a Project's milestone table.
 *
 * <p>
 * {@code label} is resolved/autocompleted against the shared {@code MilestoneLabel} library, creating a new label on
 * the fly if no case-insensitive match exists - the same behaviour as the template editor's label picker.
 *
 * @param label the milestone label name (required)
 * @param targetDate the target date (optional)
 * @param notes free-text notes (optional)
 * @since 1.0
 */
public record CreateProjectMilestoneRequest(
        @NotBlank(message = "{validation.project.milestone.label.required}") @Size(max = 255,
                message = "{validation.project.milestone.label.size}") String label,
        LocalDate targetDate, String notes) {
}
