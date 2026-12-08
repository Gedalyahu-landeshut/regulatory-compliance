package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * UsageAndStorageConditions entity representing usage and storage guidelines for raw materials.
 *
 * <p>
 * This entity stores information about how to handle, store, and use raw materials in formulations, including physical
 * properties (density, solubility), usage percentages, and environmental impact (carbon footprint). It has a one-to-one
 * relationship with RawMaterial.
 *
 * @see RawMaterial
 * @see CarbonFootprintUnit
 * @since 1.0
 */
@Entity
@Table(name = "usage_and_storage_conditions",
        indexes = {@Index(name = "idx_usage_storage_rawmaterial_id", columnList = "rawmaterial_id", unique = true),
                @Index(name = "idx_usage_storage_carbon_unit_id", columnList = "carbon_footprint_unit_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsageAndStorageConditions extends AuditableEntity {

    @Id
    @Column(name = "rawmaterial_id")
    private UUID rawMaterialId;

    // ===================================
    // Incompatibility & Formulation
    // ===================================

    /**
     * Description of known incompatibilities with other ingredients or materials.
     */
    @Column(name = "incompatibility", columnDefinition = "text")
    private String incompatibility;

    /**
     * Notes for formulators on how to best use the raw material in product development.
     */
    @Column(name = "formulation_guidance", columnDefinition = "text")
    private String formulationGuidance;

    // ===================================
    // Storage & Shelf Life
    // ===================================

    /**
     * Recommendations for optimal storage conditions (e.g., temperature, humidity, light sensitivity).
     */
    @Column(name = "storage_conditions", columnDefinition = "text")
    private String storageConditions;

    /**
     * Shelf life expressed in months under recommended storage conditions.
     */
    @Column(name = "shelf_life_months")
    private Integer shelfLifeMonths;

    // ===================================
    // Physical Properties
    // ===================================

    /**
     * Density of the raw material with 4 decimal places precision.
     */
    @Column(name = "density", precision = 10, scale = 4)
    private BigDecimal density;

    /**
     * Solubility information for the raw material (e.g., "soluble in water", "insoluble in alcohol").
     */
    @Column(name = "solubility", columnDefinition = "text")
    private String solubility;

    // ===================================
    // Environmental Impact
    // ===================================

    /**
     * Carbon footprint value with 4 decimal places precision.
     */
    @Column(name = "carbon_footprint", precision = 12, scale = 4)
    private BigDecimal carbonFootprint;

    /**
     * The unit of measurement for carbon footprint (e.g., "mg CO₂ / kg", "kg CO₂ / kg").
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carbon_footprint_unit_id")
    private CarbonFootprintUnit carbonFootprintUnit;

    // ===================================
    // Usage Percentages
    // ===================================

    /**
     * Minimum recommended usage percentage in formulations with 2 decimal places precision.
     */
    @Column(name = "usage_percentage_min", precision = 5, scale = 2)
    private BigDecimal usagePercentageMin;

    /**
     * Maximum allowed or recommended usage percentage with 2 decimal places precision.
     */
    @Column(name = "usage_percentage_max", precision = 5, scale = 2)
    private BigDecimal usagePercentageMax;

    // ===================================
    // Disposal
    // ===================================

    /**
     * Guidelines or regulatory recommendations for how to dispose of the material safely.
     */
    @Column(name = "disposal_information", columnDefinition = "text")
    private String disposalInformation;
}
