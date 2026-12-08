package com.genericsoftware.regplatform.core.domain.warning;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * RawMaterialWarning entity representing a warning alert assigned to a raw material.
 *
 * <p>
 * Each warning combines a raw material with an alert label and a pictogram indicator. Users can assign multiple
 * warnings to a single raw material, each with its own pictogram (GREEN, RED, QUESTION, NA) to indicate the status of
 * the alert.
 *
 * <p>
 * A unique constraint ensures that each raw material can only have one warning per alert label.
 *
 * @since 1.0
 */
@Entity
@Table(name = "raw_material_warning",
        indexes = {@Index(name = "idx_warning_raw_material", columnList = "raw_material_id"),
                @Index(name = "idx_warning_alert_label", columnList = "alert_label_id")},
        uniqueConstraints = {@UniqueConstraint(name = "uk_warning_raw_material_alert",
                columnNames = {"raw_material_id", "alert_label_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialWarning extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The raw material associated with this warning.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    /**
     * The alert label for this warning.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alert_label_id", nullable = false)
    private AlertLabel alertLabel;

    /**
     * The pictogram indicator for this warning (GREEN, RED, QUESTION, or NA).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "pictogram", nullable = false, length = 50)
    private Pictogram pictogram;

    /**
     * Optional notes or additional information related to this warning.
     */
    @Column(name = "notes", length = 2000)
    private String notes;
}
