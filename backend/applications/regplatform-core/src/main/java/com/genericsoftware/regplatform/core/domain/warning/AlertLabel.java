package com.genericsoftware.regplatform.core.domain.warning;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * AlertLabel entity representing a predefined warning alert label.
 *
 * <p>
 * Alert labels are reference data that can be assigned to raw materials as warnings. Each alert label has a unique name
 * and optional description. Alert labels are used to categorize and standardize warning alerts across raw materials.
 *
 * @since 1.0
 */
@Entity
@Table(name = "alert_label", indexes = {@Index(name = "idx_alert_label_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlertLabel extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Unique name of the alert label.
     */
    @Column(unique = true, nullable = false, length = 255)
    private String name;

    /**
     * Optional description of the alert label.
     */
    @Column(name = "description", length = 1000)
    private String description;

    /**
     * Whether this alert label is active and available for selection.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
