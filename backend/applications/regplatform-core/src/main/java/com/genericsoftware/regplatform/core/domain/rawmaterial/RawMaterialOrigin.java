package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * RawMaterialOrigin entity representing the main origin breakdown of a raw material.
 *
 * <p>
 * Tracks the main origins (distinct from country-level origins) that contribute to a raw material's sourcing, along
 * with their optional percentage contribution (up to 4 decimal places). Multiple main origins can be assigned to a
 * single raw material, with the sum of percentages expected to equal 100%.
 *
 * @see RawMaterialCountryOrigin
 * @since 4.1.1
 */
@Entity
@Table(name = "raw_material_origin",
        indexes = {@Index(name = "idx_rm_origin_raw_material", columnList = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialOrigin extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "main_origin_id", nullable = false)
    private MainOrigin mainOrigin;

    @Column(name = "percentage", precision = 7, scale = 4)
    private BigDecimal percentage;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;
}
