package com.genericsoftware.regplatform.core.domain.rawmaterial.composition;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * AllergenComposition entity representing a single allergen entry in a raw material composition.
 *
 * <p>
 * This entity represents allergen substances (substance.allergens26 = true) that are NOT included in the main
 * ingredient composition table (default behavior). Allergen entries:
 * <ul>
 * <li>Are tracked separately from main ingredients</li>
 * <li>Have a separate percentage calculation (allergen total)</li>
 * <li>Can be moved to the ingredient table via an override flag at any time</li>
 * <li>Include allergen-specific information (allergen groups, notes)</li>
 * </ul>
 *
 * <p>
 * <strong>Composition Assignment Logic:</strong>
 * <ul>
 * <li>Allergen substances (substance.allergens26 = true) → Automatically added here by default</li>
 * <li>With override checkbox enabled → Moved to ingredient_composition table instead</li>
 * </ul>
 *
 * <p>
 * <strong>Percentage Calculation:</strong>
 * <ul>
 * <li>percentageUsed: Optional, represents the allergen usage percentage (0.000001 to 100.000000)</li>
 * <li>percentageMin/Max: Optional range indicators (if provided, min must be ≤ max)</li>
 * <li>Allergen total is calculated separately from main ingredient total</li>
 * </ul>
 *
 * <p>
 * <strong>Dynamic Table Movement:</strong> When the user checks "Include in main ingredients":
 * <ul>
 * <li>Record is removed from allergen_composition table</li>
 * <li>New record is created in ingredient_composition table with same data</li>
 * <li>Both percentage calculations are recalculated</li>
 * </ul>
 *
 * @see RawMaterialComposition
 * @see Substance
 * @see IngredientComposition
 * @since 1.0
 */
@Entity
@Table(name = "allergen_composition",
        indexes = {@Index(name = "idx_allergen_composition_id", columnList = "composition_id"),
                @Index(name = "idx_allergen_substance_id", columnList = "substance_id"),
                @Index(name = "idx_allergen_created_date", columnList = "created_date")},
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_allergen_entry", columnNames = {"composition_id", "substance_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AllergenComposition extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Reference to the parent composition version.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "composition_id", nullable = false)
    private RawMaterialComposition composition;

    /**
     * Reference to the allergen substance (substance.allergens26 = true). This represents the INCI name (EU/US) and all
     * its associated identifiers (CAS, EINECS, etc.).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    /**
     * Optional: User's selected substance identifier for this allergen substance. A SubstanceIdentifier groups a source
     * with its associated CAS and EINECS numbers. Can be null if the user doesn't select one.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "selected_substance_identifier_id", nullable = true)
    private SubstanceIdentifier selectedIdentifier;

    /**
     * Optional: The actual percentage used in the raw material composition. Supports up to 6 decimal places (e.g.,
     * 2.345678%). Valid range: 0.000001 to 100.000000. This percentage is included in the allergen total calculation
     * only. Can be null if not yet determined.
     */
    @Column(name = "percentage_used", nullable = true, precision = 10, scale = 6)
    private BigDecimal percentageUsed;

    /**
     * Optional: Minimum usage percentage for this allergen. Supports up to 6 decimal places. If provided, must be less
     * than or equal to percentageMax (if provided).
     */
    @Column(name = "percentage_min", precision = 10, scale = 6)
    private BigDecimal percentageMin;

    /**
     * Optional: Maximum usage percentage for this allergen. Supports up to 6 decimal places. If provided, must be
     * greater than or equal to percentageMin (if provided).
     */
    @Column(name = "percentage_max", precision = 10, scale = 6)
    private BigDecimal percentageMax;

    /**
     * Optional: Reference to the main origin category for this allergen substance within this raw material.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "origins", nullable = true)
    private MainOrigin origins;

    /**
     * Optional: REACH registration number related to the allergen substance within this material. Typically in format:
     * XX-XXXXXXXXX-XX-XXXX (up to 50 characters).
     */
    @Column(name = "reach_registration_number", length = 200)
    private String reachRegistrationNumber;
}
