package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * RawMaterialSustainabilityComponent entity documenting sustainability characteristics.
 *
 * <p>
 * Records individual components (plant species or natural origins) within a raw material along with their
 * sustainability certifications and geographic origins. Multiple components can be tracked per raw material to document
 * the sustainability profile of different material sources.
 *
 * @since 4.1.1
 */
@Entity
@Table(name = "raw_material_sustainability_component",
        indexes = {@Index(name = "idx_rm_sust_comp_raw_material", columnList = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialSustainabilityComponent extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    @Column(name = "component", nullable = false, length = 500)
    private String component;

    @Column(name = "certification", length = 500)
    private String certification;

    @Column(name = "certification_number", length = 200)
    private String certificationNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geographic_origin_code", referencedColumnName = "code")
    private Country geographicOrigin;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;
}
