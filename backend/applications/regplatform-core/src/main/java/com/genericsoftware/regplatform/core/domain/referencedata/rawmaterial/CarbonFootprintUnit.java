package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * CarbonFootprintUnit entity representing a unit of measurement for carbon footprint values.
 *
 * <p>
 * Each carbon footprint unit has a unique name (e.g., "mg CO₂ / kg", "kg CO₂ / kg") that serves as the primary
 * identifier alongside UUID. Units are used in raw material usage and storage conditions to express environmental
 * impact measurements.
 *
 * @since 1.0
 */
@Entity
@Table(name = "carbon_footprint_unit",
        indexes = {@Index(name = "idx_carbon_footprint_unit_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarbonFootprintUnit extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 200)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
