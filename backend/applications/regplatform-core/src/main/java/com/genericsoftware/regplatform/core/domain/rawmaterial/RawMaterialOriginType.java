package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.OriginType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * RawMaterialOriginType entity representing the origin nature breakdown of a raw material.
 *
 * <p>
 * Tracks the types of origins (e.g., Végétal, Animal, Minéral, Synthétique) that contribute to a raw material's
 * composition, along with their optional percentage contribution (up to 4 decimal places). Multiple origin types can be
 * assigned to a single raw material, with the sum of percentages expected to equal 100%.
 *
 * <p>
 * This differs from {@link RawMaterialOrigin} and {@link RawMaterialCountryOrigin} which track geographic/country-based
 * sourcing, whereas this tracks the fundamental nature of the material's origin.
 *
 * <p>
 * Example usage:
 *
 * <pre>
 * RawMaterialOriginType originType = RawMaterialOriginType.builder().rawMaterial(rawMaterial).originType(vegetalType)
 *         .percentage(new BigDecimal("70.0000")).displayOrder(1).build();
 * </pre>
 *
 * @since 4.2.0
 */
@Entity
@Table(name = "raw_material_origin_type",
        indexes = {@Index(name = "idx_rm_origin_type_raw_material", columnList = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialOriginType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_type_id", nullable = false)
    private OriginType originType;

    @Column(name = "percentage", precision = 7, scale = 4)
    private BigDecimal percentage;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;
}
