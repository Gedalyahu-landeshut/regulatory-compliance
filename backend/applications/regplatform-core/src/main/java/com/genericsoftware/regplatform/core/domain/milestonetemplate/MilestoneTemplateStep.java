package com.genericsoftware.regplatform.core.domain.milestonetemplate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * A single ordered step within a {@link MilestoneTemplate}.
 *
 * <p>
 * {@code labelName} is a plain-text denormalized copy of a {@code MilestoneLabel} name, not a foreign key - renaming
 * the source label propagates here via a service-level string rewrite ({@code MilestoneLabelService#rename}), keeping
 * this table simple and avoiding a live join at read time.
 *
 * @since 1.0
 */
@Entity
@Table(name = "milestone_template_step")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MilestoneTemplateStep {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "milestone_template_id", nullable = false)
    private MilestoneTemplate milestoneTemplate;

    @Column(name = "label_name", nullable = false, length = 255)
    private String labelName;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}
