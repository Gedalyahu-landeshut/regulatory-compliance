package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ChemicalCategory;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Raw Material entity representing a commercial product in the inventory system.
 *
 * <p>
 * The commercial name is unique across the entire system and serves as the primary identifier alongside UUID. The
 * actual raw material code is site-specific and stored in the {@code
 * RawMaterialSite} junction table.
 *
 * <p>
 * Extended with Origin and Sustainability fields to support chemical categorization, manufacturing details, and
 * sustainability tracking per US 4.1.1.
 *
 * @see RawMaterialSite
 * @see RawMaterialOrigin
 * @see RawMaterialCountryOrigin
 * @see RawMaterialSustainabilityComponent
 * @see RawMaterialNaturalIndex
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial", indexes = {@Index(name = "idx_commercial_name", columnList = "commercial_name")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterial extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "commercial_name", unique = true, nullable = false, length = 200)
    private String commercialName;

    // Origin and Sustainability Fields (US 4.1.1)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chemical_category_id")
    private ChemicalCategory chemicalCategory;

    @Column(name = "chemical_category_composition", columnDefinition = "text")
    private String chemicalCategoryComposition;

    @Column(name = "details_of_origins", columnDefinition = "text")
    private String detailsOfOrigins;

    @Column(name = "manufacturing_process", columnDefinition = "text")
    private String manufacturingProcess;

    @Column(name = "starting_compound", columnDefinition = "text")
    private String startingCompound;
}
