package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * RawMaterialNaturalIndex entity storing natural index scores based on industry standards.
 *
 * <p>
 * Maintains two sets of naturality indicators: ISO 16128 (4 decimal places) and COSMOS (6 decimal places). Each set
 * contains percentage values that quantify the natural, organic, and derived content of a raw material according to
 * recognized industry standards.
 *
 * <p>
 * ISO 16128 indicators: Natural Content, Natural Origin Content, Organic Content, Organic Origin Content (0.0000 to
 * 100.0000) COSMOS indicators: Synthetic Graft, Synthetic, PPAI, CPAI, Organic PPAI, Organic CPAI (0.000000 to
 * 100.000000)
 *
 * @since 4.1.1
 */
@Entity
@Table(name = "raw_material_natural_index")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialNaturalIndex extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "raw_material_id", nullable = false, unique = true)
    private RawMaterial rawMaterial;

    // ISO 16128 indicators (precision 7, scale 4)
    @Column(name = "iso_natural_content", precision = 7, scale = 4)
    private BigDecimal isoNaturalContent;

    @Column(name = "iso_natural_origin_content", precision = 7, scale = 4)
    private BigDecimal isoNaturalOriginContent;

    @Column(name = "iso_organic_content", precision = 7, scale = 4)
    private BigDecimal isoOrganicContent;

    @Column(name = "iso_organic_origin_content", precision = 7, scale = 4)
    private BigDecimal isoOrganicOriginContent;

    // COSMOS indicators (precision 9, scale 6)
    @Column(name = "cosmos_synthetic_graft", precision = 9, scale = 6)
    private BigDecimal cosmosSyntheticGraft;

    @Column(name = "cosmos_synthetic", precision = 9, scale = 6)
    private BigDecimal cosmosSynthetic;

    @Column(name = "cosmos_ppai", precision = 9, scale = 6)
    private BigDecimal cosmosPpai;

    @Column(name = "cosmos_cpai", precision = 9, scale = 6)
    private BigDecimal cosmosCpai;

    @Column(name = "cosmos_organic_ppai", precision = 9, scale = 6)
    private BigDecimal cosmosOrganicPpai;

    @Column(name = "cosmos_organic_cpai", precision = 9, scale = 6)
    private BigDecimal cosmosOrganicCpai;
}
