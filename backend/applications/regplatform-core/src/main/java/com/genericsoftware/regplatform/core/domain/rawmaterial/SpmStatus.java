package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * SPM (Synthetic Polymer Microparticles) Status entity for documenting raw material class according to microplastic
 * regulatory status.
 *
 * <p>
 * This reference data entity stores the regulatory status of raw materials regarding microplastic content, including
 * assessment methodology and findings. Each status record is assigned to raw materials via the {@code RawMaterial}
 * entity relationship.
 * </p>
 *
 * <p>
 * Status values include: Banned, Derogation 4A, Derogation 5B, Exclusion, Not applicable, and others as needed for
 * regulatory compliance across different jurisdictions.
 * </p>
 *
 * @see RawMaterial
 * @since 1.0
 */
@Entity
@Table(name = "spm_status",
        indexes = {@Index(name = "idx_spm_status_value", columnList = "status_value", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpmStatus extends AuditableEntity {

    /**
     * Unique identifier for the SPM status record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The SPM status value (e.g., "Banned", "Derogation 4A", "Derogation 5B", "Exclusion", "Not applicable"). This
     * field is unique across all SPM status records.
     */
    @Column(name = "status_value", unique = true, nullable = false, length = 100)
    private String statusValue;

    /**
     * Free-text field allowing users to briefly explain the rationale behind the selected SPM status.
     */
    @Column(name = "status_justification", length = 1000)
    private String statusJustification;

    /**
     * Free-text field for naming or describing the methodology used to assess the presence or absence of microplastics
     * in the raw material.
     */
    @Column(name = "assessment_method", length = 500)
    private String assessmentMethod;

    /**
     * Long free-text field used to summarize test outcomes or analytical findings regarding microplastic content.
     */
    @Column(name = "results", columnDefinition = "TEXT")
    private String results;

    /**
     * Whether this SPM status record is active and available for selection.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
