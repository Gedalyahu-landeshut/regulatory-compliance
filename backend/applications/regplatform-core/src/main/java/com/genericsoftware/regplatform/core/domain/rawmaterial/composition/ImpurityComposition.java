package com.genericsoftware.regplatform.core.domain.rawmaterial.composition;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * ImpurityComposition entity representing a single impurity entry in a raw material composition.
 *
 * <p>
 * This entity represents impurities and trace substances associated with a raw material composition version. Each
 * impurity entry includes:
 * <ul>
 * <li>Reference to the impurity from the centralized Impurity reference table</li>
 * <li>Optional minimum concentration (0.000001 to 100.000000, 6 decimal places)</li>
 * <li>Optional maximum concentration (0.000001 to 100.000000, 6 decimal places)</li>
 * <li>Concentration unit (PPM [default], PPB, or PERCENT)</li>
 * <li>Optional comment (max 1000 characters)</li>
 * </ul>
 *
 * <p>
 * <strong>Concentration Specification:</strong>
 * <ul>
 * <li>minConcentration: Optional lower bound. If provided, must be >= 0 and have max 6 decimals</li>
 * <li>maxConcentration: Optional upper bound. If provided, must be >= minConcentration (if provided)</li>
 * <li>concentrationUnit: Unit for the concentration values (default: PPM)</li>
 * </ul>
 *
 * <p>
 * <strong>Regulatory Restrictions:</strong> Restriction tags (IFRA, SVHC, P65, VOC, etc.) are automatically fetched
 * from ImpurityRestriction table based on the selected impurity and are displayed as read-only tags in the UI.
 *
 * @see RawMaterialComposition
 * @see Impurity
 * @since 1.0
 */
@Entity
@Table(name = "impurity_composition",
        indexes = {@Index(name = "idx_impurity_composition_id", columnList = "composition_id"),
                @Index(name = "idx_impurity_composition_impurity_id", columnList = "impurity_id"),
                @Index(name = "idx_impurity_composition_created_date", columnList = "created_date")},
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_impurity_entry", columnNames = {"composition_id", "impurity_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImpurityComposition extends AuditableEntity {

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
     * Reference to the impurity from the centralized Impurity reference table.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "impurity_id", nullable = false)
    @NotNull(message = "{validation.impurity.composition.impurity.not.null}")
    private Impurity impurity;

    /**
     * Optional: Minimum concentration for this impurity in the raw material. Supports up to 6 decimal places. Valid
     * range: 0 to 100 (depending on unit). If provided, must be less than or equal to maxConcentration (if provided).
     */
    @Column(name = "min_concentration", precision = 16, scale = 6)
    @DecimalMin(value = "0.0", message = "{validation.impurity.composition.min.concentration.min}")
    private BigDecimal minConcentration;

    /**
     * Optional: Maximum concentration for this impurity in the raw material. Supports up to 6 decimal places. Valid
     * range: 0 to 100 (depending on unit). If provided, must be greater than or equal to minConcentration (if
     * provided).
     */
    @Column(name = "max_concentration", precision = 16, scale = 6)
    @DecimalMin(value = "0.0", message = "{validation.impurity.composition.max.concentration.min}")
    private BigDecimal maxConcentration;

    /**
     * Unit for concentration values (PPM, PPB, or PERCENT). Defaults to PPM if not specified.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "concentration_unit", length = 20, nullable = false)
    @NotNull(message = "{validation.impurity.composition.unit.not.null}")
    private ConcentrationUnit concentrationUnit;

    /**
     * Optional: Free-text comment about this impurity entry. Maximum 1000 characters. Supports additional context or
     * notes.
     */
    @Column(name = "comment", columnDefinition = "TEXT")
    @Size(max = 1000, message = "{validation.impurity.composition.comment.size}")
    private String comment;
}
