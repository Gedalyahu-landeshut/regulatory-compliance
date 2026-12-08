package com.genericsoftware.regplatform.core.domain.inventory.substance;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a CAS (Chemical Abstracts Service) registry number. CAS numbers are unique numerical identifiers
 * assigned to chemical substances. Format: XXXXX-XX-X where X represents digits and the last digit is a checksum.
 */
@Entity
@Table(name = "cas_number")
@EntityListeners(AuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CasNumber {

    @Id
    @Column(name = "`value`", length = 50, nullable = false)
    private String value;

    @CreatedDate
    @Column(name = "created_date", nullable = false, updatable = false)
    private Instant createdDate;

    @OneToMany(mappedBy = "casNumber", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<SubstanceIdentifierCas> substanceIdentifierCas = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof CasNumber casNumber))
            return false;
        return value != null && value.equals(casNumber.getValue());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
