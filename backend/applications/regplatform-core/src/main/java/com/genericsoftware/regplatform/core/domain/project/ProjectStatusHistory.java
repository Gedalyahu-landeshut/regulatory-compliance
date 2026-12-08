package com.genericsoftware.regplatform.core.domain.project;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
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

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Append-only audit trail entry recording a single status transition of a {@link Project}.
 *
 * <p>
 * Rows are never updated after creation. {@code fromStatus} is nullable to represent the initial status assignment at
 * project creation (which has no prior status).
 *
 * @since 1.0
 */
@Entity
@Table(name = "project_status_history")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_status_id")
    private ProjectStatus fromStatus;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "to_status_id", nullable = false)
    private ProjectStatus toStatus;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "changed_at", nullable = false)
    private ZonedDateTime changedAt;

    @Column(name = "changed_by", nullable = false, length = 100)
    private String changedBy;
}
