package com.genericsoftware.regplatform.core.domain.inventory.impurity;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

/**
 * Junction entity linking Impurity with CAS numbers.
 *
 * <p>
 * Represents the many-to-many relationship between impurities and CAS (Chemical Abstracts Service) numbers. An impurity
 * can have multiple CAS numbers, and a CAS number can be associated with multiple impurities. Duplicate CAS numbers for
 * the same impurity are prevented by a unique constraint.
 *
 * <p>
 * Example:
 *
 * <pre>
 * CasNumber casNumber = CasNumber.builder().value("7439-92-1").build();
 * ImpurityCasNumber impurityCas = ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "impurity_cas_number",
        indexes = {@Index(name = "idx_impurity_cas_number_impurity_id", columnList = "impurity_id"),
                @Index(name = "idx_impurity_cas_number_cas", columnList = "cas_number_value")},
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_impurity_cas_number", columnNames = {"impurity_id", "cas_number_value"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImpurityCasNumber extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "impurity_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_impurity_cas_number_impurity"))
    @NotNull(message = "{validation.impurity.cas.number.impurity.not.null}")
    private Impurity impurity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cas_number_value", referencedColumnName = "value", nullable = false,
            foreignKey = @ForeignKey(name = "fk_impurity_cas_number_cas"))
    @NotNull(message = "{validation.impurity.cas.number.not.null}")
    private CasNumber casNumber;

    /**
     * Helper method to get the CAS number value as a String.
     *
     * @return the CAS number value, or null if casNumber is null
     */
    public String getCasNumberValue() {
        return casNumber != null ? casNumber.getValue() : null;
    }
}
