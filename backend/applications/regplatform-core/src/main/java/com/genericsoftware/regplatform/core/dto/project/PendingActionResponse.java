package com.genericsoftware.regplatform.core.dto.project;

import java.util.UUID;

/**
 * A single "Pending Actions" item on the My Work tab (MP-605).
 *
 * <p>
 * Computed at query time from current Project state (late / on-hold), never stored - matching the frontend mock's
 * {@code project-actions-provider}, which derives these purely from {@code Project.isLate}/{@code status}.
 *
 * @param projectId the project this action relates to
 * @param iconKind the action type icon (e.g. "alert", "warning")
 * @param title a short title describing the action
 * @param subtitle context: project name (variant name once Variant exists)
 * @param urgency "urgent" or "normal"
 * @param urgencyLabel a human-readable urgency label (e.g. "Due today", "3 days", "Unresolved")
 * @since 1.0
 */
public record PendingActionResponse(UUID projectId, String iconKind, String title, String subtitle, String urgency,
        String urgencyLabel) {
}
