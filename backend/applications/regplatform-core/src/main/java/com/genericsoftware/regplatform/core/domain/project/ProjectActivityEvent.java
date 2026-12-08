package com.genericsoftware.regplatform.core.domain.project;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * A single entry in the Formulation "Recent Activity" feed (MP-605, My Work tab).
 *
 * <p>
 * Deliberately entity-agnostic ({@code entityType} + {@code entityId}, not a hard {@code project_id} column): the
 * frontend mock's activity-provider registry is explicitly designed to extend to Variant/Formula/Batch-level events in
 * future versions, and this table is built to support that from the start rather than requiring a schema change later.
 *
 * @since 1.0
 */
@Entity
@Table(name = "project_activity_event",
        indexes = {@Index(name = "idx_project_activity_event_entity", columnList = "entity_type, entity_id"),
                @Index(name = "idx_project_activity_event_occurred_at", columnList = "occurred_at")})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectActivityEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private UUID entityId;

    @Column(name = "icon_kind", nullable = false, length = 20)
    private String iconKind;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "subtitle", length = 500)
    private String subtitle;

    @Column(name = "author_username", length = 100)
    private String authorUsername;

    @Column(name = "occurred_at", nullable = false)
    private ZonedDateTime occurredAt;
}
