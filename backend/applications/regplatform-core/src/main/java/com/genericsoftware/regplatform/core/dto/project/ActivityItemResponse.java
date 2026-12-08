package com.genericsoftware.regplatform.core.dto.project;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * A single "Recent Activity" feed entry on the My Work tab (MP-605).
 *
 * @param id the activity event id
 * @param entityType the type of entity this event relates to (e.g. "project")
 * @param entityId the id of that entity
 * @param iconKind the event type icon
 * @param title the event title
 * @param subtitle context (project/variant name, who triggered it)
 * @param occurredAt when the event occurred
 * @since 1.0
 */
public record ActivityItemResponse(UUID id, String entityType, UUID entityId, String iconKind, String title,
        String subtitle, ZonedDateTime occurredAt) {
}
