package com.genericsoftware.regplatform.core.domain.referencedata.formulation;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Project status reference data entity.
 *
 * <p>
 * Represents the lifecycle status of a Formulation Project (e.g., "In Progress", "On Hold", "Completed", "Cancelled").
 * Modeled as reference data rather than an enum so admins can manage additional statuses without code changes, matching
 * the {@code BrandStatus} pattern.
 *
 * @since 1.0
 */
@Entity
@Table(name = "project_status",
        indexes = {@Index(name = "idx_project_status_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectStatus extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "color", nullable = false)
    @NotBlank(message = "{validation.project.status.color.required}")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "{validation.project.status.color.pattern}")
    private String color;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
