package com.genericsoftware.regplatform.core.domain.milestonelabel;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * MilestoneLabel entity representing a shared, reusable milestone label string (MP-642).
 *
 * <p>
 * Unlike other reference data in this system, both Admin (template configuration) and standard users (project milestone
 * table) can create entries here on the fly - a deliberate exception justified by the fact that a milestone label is
 * plain text with no structural complexity or downstream regulatory impact. Case-insensitive uniqueness is enforced at
 * the service layer, not via a database constraint.
 *
 * <p>
 * Renaming a label propagates to {@code MilestoneTemplateStep.labelName} (a service-level string rewrite) but never
 * retroactively touches already-created {@code ProjectMilestone.label} rows, which store a text copy taken at creation
 * time.
 *
 * @since 1.0
 */
@Entity
@Table(name = "milestone_label")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MilestoneLabel extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
