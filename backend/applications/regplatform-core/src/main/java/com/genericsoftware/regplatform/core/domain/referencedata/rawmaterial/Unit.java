package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Unit entity representing a unit of measurement for raw materials.
 *
 * <p>
 * Each unit has a unique code (e.g., "Kg", "L") and a descriptive name (e.g., "Kilogram", "Liter"). Units belong to a
 * {@link UnitType} reference-data category (e.g. Weight, Volume) and can be marked as the default unit for their type.
 * Only one unit per type can be marked as default (isDefault = true).
 *
 * <p>
 * The category was previously a hardcoded {@code WEIGHT}/{@code VOLUME} enum with a DB CHECK constraint; since 4.3 it
 * is an FK to the admin-managed {@code unit_type} table.
 *
 * @since 1.0
 */
@Entity
@Table(name = "unit",
        indexes = {@Index(name = "idx_unit_code", columnList = "code", unique = true),
                @Index(name = "idx_unit_unit_type_id", columnList = "unit_type_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Unit extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_type_id", nullable = false)
    private UnitType unitType;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
