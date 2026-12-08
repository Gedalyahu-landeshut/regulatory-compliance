package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * RawMaterialCountryOrigin entity representing the country-level geographic sourcing breakdown.
 *
 * <p>
 * Tracks the countries that contribute to the sourcing of a raw material, along with their optional percentage
 * contribution (up to 4 decimal places). This is distinct from RawMaterialOrigin and provides country-level sourcing
 * information. Multiple countries can be assigned to a single raw material, with the sum of percentages expected to
 * equal 100%.
 *
 * @since 4.1.1
 */
@Entity
@Table(name = "raw_material_country_origin",
        indexes = {@Index(name = "idx_rm_country_origin_raw_material", columnList = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialCountryOrigin extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_code", referencedColumnName = "code", nullable = false)
    private Country country;

    @Column(name = "percentage", precision = 7, scale = 4)
    private BigDecimal percentage;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;
}
