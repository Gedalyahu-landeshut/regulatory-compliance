package com.genericsoftware.regplatform.core.dto.project;

/**
 * Response DTO for appending a milestone, wrapping the created milestone with a flag indicating whether its label was
 * newly created in the shared library (so the controller can surface "New label added to the library.").
 *
 * @param milestone the created milestone
 * @param labelNewlyCreated true if the label did not previously exist and was created on the fly
 * @since 1.0
 */
public record CreateProjectMilestoneResponse(ProjectMilestoneResponse milestone, boolean labelNewlyCreated) {
}
