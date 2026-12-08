package com.genericsoftware.regplatform.core.domain.inventory.substance;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing an EINECS (European Inventory of Existing Commercial Chemical Substances) number. EINECS numbers
 * are unique identifiers for chemical substances that were on the European market between 1 January 1971 and 18
 * September 1981. Format: XXX-XXX-X where X represents digits.
 */
@Entity
@Table(name = "einecs_number")
@EntityListeners(AuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EinecsNumber {

    @Id
    @Column(name = "`value`", length = 50, nullable = false)
    private String value;

    @CreatedDate
    @Column(name = "created_date", nullable = false, updatable = false)
    private Instant createdDate;

    @OneToMany(mappedBy = "einecsNumber", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<SubstanceIdentifierEinecs> substanceIdentifierEinecs = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof EinecsNumber einecsNumber))
            return false;
        return value != null && value.equals(einecsNumber.getValue());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
