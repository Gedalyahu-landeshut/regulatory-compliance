package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * RawMaterialSpmStatus represents the SPM (Synthetic Polymer Microparticles) status assessment for a raw material.
 *
 * <p>
 * This linking entity connects a RawMaterial to an SpmStatus and documents the microplastic assessment details
 * including justification, methodology, and results. Only one SPM status assessment is allowed per raw material
 * (enforced by unique constraint).
 * </p>
 *
 * @see RawMaterial
 * @see SpmStatus
 * @since 1.0
 */
@Entity
@Table(name = "raw_material_spm_status",
        indexes = {@Index(name = "idx_rm_spm_status_raw_material", columnList = "raw_material_id")},
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_rm_spm_status_raw_material_id", columnNames = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialSpmStatus extends AuditableEntity {

    /**
     * Unique identifier for the raw material SPM status record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The raw material this SPM status assessment applies to. One-to-One relationship: each raw material has at most
     * one SPM status assessment.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    /**
     * The SPM status class (Banned, Derogation 4A, etc.). References the SPM status reference data.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spm_status_id", nullable = false)
    private SpmStatus spmStatus;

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
}
