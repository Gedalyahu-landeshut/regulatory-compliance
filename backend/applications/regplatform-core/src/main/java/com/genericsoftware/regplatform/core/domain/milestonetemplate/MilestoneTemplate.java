package com.genericsoftware.regplatform.core.domain.milestonetemplate;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * MilestoneTemplate entity representing an admin-configured, ordered set of milestone steps that can be applied to a
 * Formulation Project on creation (MP-642, MP-607).
 *
 * <p>
 * Each step ({@link MilestoneTemplateStep}) stores its milestone label as plain text (denormalized copy of a
 * {@code MilestoneLabel} name at the time it was added), not a foreign key - this mirrors {@code Project.milestones},
 * which likewise stores a text copy that is never retroactively updated when the source label is renamed.
 *
 * @since 1.0
 */
@Entity
@Table(name = "milestone_template")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MilestoneTemplate extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "milestoneTemplate", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("sortOrder ASC")
    @Builder.Default
    private List<MilestoneTemplateStep> steps = new ArrayList<>();

    /**
     * Replaces this template's steps wholesale, re-linking each step back to this template.
     *
     * @param newSteps the new ordered steps (must already have {@code sortOrder} set)
     */
    public void replaceSteps(List<MilestoneTemplateStep> newSteps) {
        steps.clear();
        newSteps.forEach(step -> step.setMilestoneTemplate(this));
        steps.addAll(newSteps);
    }
}
