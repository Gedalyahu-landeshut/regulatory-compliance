package com.genericsoftware.regplatform.core.domain.inventory.impurity;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * ImpurityRestriction entity for regulatory restrictions on impurities.
 *
 * <p>
 * Represents regulatory restrictions applied to impurities. Each restriction links an impurity to a restriction list
 * (e.g., CMR, IFRA) and optionally specifies: - Maximum concentration limit with unit (PPM, PPB, or %) - Applicable use
 * cases (reuses SubstanceApplicationAndUse via ManyToMany) - Additional comments
 *
 * <p>
 * The combination of impurity + restriction list must be unique. Concentration value can be NULL (no limit specified)
 * or 0 (explicitly prohibited).
 *
 * <p>
 * Example:
 *
 * <pre>
 * ImpurityRestriction restriction = ImpurityRestriction.builder().impurity(leadImpurity)
 *         .restrictionList(cmr1bRestrictionList).maxConcentrationValue(new BigDecimal("20.123456"))
 *         .maxConcentrationUnit(ConcentrationUnit.PPM).applicationsAndUses(List.of(leaveOnApp, faceApp))
 *         .comment("Strictly regulated due to neurotoxicity").build();
 * </pre>
 *
 * <p>
 * Concentration precision: Up to 6 decimal places. Maximum values by unit:
 * <ul>
 * <li>PERCENT: 0 to 100</li>
 * <li>PPM: 0 to 1,000,000</li>
 * <li>PPB: 0 to 1,000,000,000</li>
 * </ul>
 *
 * @since 1.0
 */
@Entity
@Table(name = "impurity_restriction",
        indexes = {@Index(name = "idx_impurity_restriction_impurity", columnList = "impurity_id"),
                @Index(name = "idx_impurity_restriction_list_id", columnList = "restriction_list_id")},
        uniqueConstraints = {@UniqueConstraint(name = "uq_impurity_restriction",
                columnNames = {"impurity_id", "restriction_list_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImpurityRestriction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "impurity_id", nullable = false)
    @NotNull(message = "{validation.impurity.restriction.impurity.not.null}")
    private Impurity impurity;

    @ManyToOne(optional = false)
    @JoinColumn(name = "restriction_list_id", nullable = false)
    @NotNull(message = "{validation.impurity.restriction.list.not.null}")
    private RestrictionList restrictionList;

    @Column(name = "max_concentration_value", precision = 16, scale = 6)
    @DecimalMin(value = "0.0", message = "{validation.impurity.restriction.concentration.min}")
    private BigDecimal maxConcentrationValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "max_concentration_unit", length = 20)
    private ConcentrationUnit maxConcentrationUnit;

    @ManyToMany
    @JoinTable(name = "impurity_restriction_applications", joinColumns = @JoinColumn(name = "restriction_id"),
            inverseJoinColumns = @JoinColumn(name = "application_id"))
    @Builder.Default
    private List<SubstanceApplicationAndUse> applications = new ArrayList<>();

    @Column(name = "comment", columnDefinition = "TEXT")
    @Size(max = 1000, message = "{validation.impurity.restriction.comment.size}")
    private String comment;
}
