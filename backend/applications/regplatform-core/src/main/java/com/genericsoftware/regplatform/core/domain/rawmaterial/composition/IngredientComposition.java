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
 * IngredientComposition entity representing a single ingredient entry in a raw material composition.
 *
 * <p>
 * This entity represents non-allergen substances and allergen substances with the override flag enabled in a raw
 * material composition. Each ingredient entry includes:
 * <ul>
 * <li>Reference to the substance (from centralized Substances table)</li>
 * <li>Optional selected substance identifier (user's choice from available identifiers)</li>
 * <li>Usage percentages (used, min, max) with up to 6 decimal places</li>
 * <li>Origins and REACH registration number information</li>
 * </ul>
 *
 * <p>
 * <strong>Composition Assignment Logic:</strong>
 * <ul>
 * <li>Non-allergen substances (substance.allergens26 = false) → Always in ingredient table</li>
 * <li>Allergen substances with override enabled → In ingredient table, counted in main ingredient total</li>
 * </ul>
 *
 * <p>
 * <strong>Percentage Calculation:</strong>
 * <ul>
 * <li>percentageUsed: Optional, represents the actual usage percentage (0.000001 to 100.000000)</li>
 * <li>percentageMin/Max: Optional range indicators (if provided, min must be ≤ max)</li>
 * </ul>
 *
 * @see RawMaterialComposition
 * @see Substance
 * @see AllergenComposition
 * @since 1.0
 */
@Entity
@Table(name = "ingredient_composition",
        indexes = {@Index(name = "idx_ingredient_composition_id", columnList = "composition_id"),
                @Index(name = "idx_ingredient_substance_id", columnList = "substance_id"),
                @Index(name = "idx_ingredient_created_date", columnList = "created_date")},
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_ingredient_entry", columnNames = {"composition_id", "substance_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IngredientComposition extends AuditableEntity {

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
     * Reference to the substance (from centralized Substances table). This represents the INCI name (EU/US) and all its
     * associated identifiers (CAS, EINECS, etc.).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    /**
     * Optional: User's selected substance identifier for this substance. A SubstanceIdentifier groups a source with its
     * associated CAS and EINECS numbers. Can be null if the user doesn't select one.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "selected_substance_identifier_id", nullable = true)
    private SubstanceIdentifier selectedIdentifier;

    /**
     * Optional: The actual percentage used in the raw material composition. Supports up to 6 decimal places (e.g.,
     * 2.345678%). Valid range: 0.000001 to 100.000000. Can be null if not yet determined.
     */
    @Column(name = "percentage_used", nullable = true, precision = 10, scale = 6)
    private BigDecimal percentageUsed;

    /**
     * Optional: Minimum usage percentage. Supports up to 6 decimal places. If provided, must be less than or equal to
     * percentageMax (if provided).
     */
    @Column(name = "percentage_min", precision = 10, scale = 6)
    private BigDecimal percentageMin;

    /**
     * Optional: Maximum usage percentage. Supports up to 6 decimal places. If provided, must be greater than or equal
     * to percentageMin (if provided).
     */
    @Column(name = "percentage_max", precision = 10, scale = 6)
    private BigDecimal percentageMax;

    /**
     * Optional: Reference to the main origin category for this substance within this raw material.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "origins", nullable = true)
    private MainOrigin origins;

    /**
     * Optional: REACH registration number related to the substance within this material. Typically in format:
     * XX-XXXXXXXXX-XX-XXXX (up to 50 characters).
     */
    @Column(name = "reach_registration_number", length = 200)
    private String reachRegistrationNumber;
}
