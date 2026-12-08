package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Junction entity linking SubstanceIdentifier with EINECS numbers. Allows a substance identifier to have multiple
 * EINECS numbers.
 *
 * @since 2.0
 */
@Entity
@Table(name = "substance_identifier_einecs",
        uniqueConstraints = {@UniqueConstraint(name = "unique_einecs_per_identifier",
                columnNames = {"substance_identifier_id", "einecs_number_value"})},
        indexes = {
                @Index(name = "idx_substance_identifier_einecs_identifier_id", columnList = "substance_identifier_id"),
                @Index(name = "idx_substance_identifier_einecs_number_value", columnList = "einecs_number_value")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceIdentifierEinecs extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substance_identifier_id", nullable = false)
    private SubstanceIdentifier substanceIdentifier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "einecs_number_value", referencedColumnName = "value", nullable = false)
    private EinecsNumber einecsNumber;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof SubstanceIdentifierEinecs that))
            return false;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
