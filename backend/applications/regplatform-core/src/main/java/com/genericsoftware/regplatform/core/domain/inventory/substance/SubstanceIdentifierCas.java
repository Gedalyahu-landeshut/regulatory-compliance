package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Junction entity linking SubstanceIdentifier with CAS numbers. Allows a substance identifier to have multiple CAS
 * numbers.
 *
 * @since 2.0
 */
@Entity
@Table(name = "substance_identifier_cas",
        uniqueConstraints = {@UniqueConstraint(name = "unique_cas_per_identifier",
                columnNames = {"substance_identifier_id", "cas_number_value"})},
        indexes = {@Index(name = "idx_substance_identifier_cas_identifier_id", columnList = "substance_identifier_id"),
                @Index(name = "idx_substance_identifier_cas_number_value", columnList = "cas_number_value")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceIdentifierCas extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substance_identifier_id", nullable = false)
    private SubstanceIdentifier substanceIdentifier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cas_number_value", referencedColumnName = "value", nullable = false)
    private CasNumber casNumber;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof SubstanceIdentifierCas that))
            return false;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
