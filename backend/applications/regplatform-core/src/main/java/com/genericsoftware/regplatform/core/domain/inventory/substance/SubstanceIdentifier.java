package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entity representing a collection of chemical identifiers (CAS and EINECS numbers) from the same source for a specific
 * substance. Each identifier can have multiple CAS and EINECS numbers.
 */
@Entity
@Table(name = "substance_identifier",
        indexes = {@Index(name = "idx_substance_identifier_substance_id", columnList = "substance_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceIdentifier extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    @Column(length = 200)
    private String source;

    @OneToMany(mappedBy = "substanceIdentifier", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.LAZY)
    @Builder.Default
    private Set<SubstanceIdentifierCas> casNumbers = new HashSet<>();

    @OneToMany(mappedBy = "substanceIdentifier", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.LAZY)
    @Builder.Default
    private Set<SubstanceIdentifierEinecs> einecsNumbers = new HashSet<>();

    /**
     * Add a CAS number to this identifier.
     *
     * @param casNumber the CAS number to add
     * @return the created SubstanceIdentifierCas association
     */
    public SubstanceIdentifierCas addCasNumber(CasNumber casNumber) {
        SubstanceIdentifierCas association =
                SubstanceIdentifierCas.builder().substanceIdentifier(this).casNumber(casNumber).build();
        casNumbers.add(association);
        return association;
    }

    /**
     * Remove a CAS number from this identifier.
     *
     * @param casNumber the CAS number to remove
     */
    public void removeCasNumber(CasNumber casNumber) {
        casNumbers.removeIf(association -> association.getCasNumber().equals(casNumber));
    }

    /**
     * Add an EINECS number to this identifier.
     *
     * @param einecsNumber the EINECS number to add
     * @return the created SubstanceIdentifierEinecs association
     */
    public SubstanceIdentifierEinecs addEinecsNumber(EinecsNumber einecsNumber) {
        SubstanceIdentifierEinecs association =
                SubstanceIdentifierEinecs.builder().substanceIdentifier(this).einecsNumber(einecsNumber).build();
        einecsNumbers.add(association);
        return association;
    }

    /**
     * Remove an EINECS number from this identifier.
     *
     * @param einecsNumber the EINECS number to remove
     */
    public void removeEinecsNumber(EinecsNumber einecsNumber) {
        einecsNumbers.removeIf(association -> association.getEinecsNumber().equals(einecsNumber));
    }

    /**
     * Check if the identifier has at least one CAS or EINECS number.
     *
     * @return true if at least one identifier exists
     */
    public boolean hasIdentifiers() {
        return !casNumbers.isEmpty() || !einecsNumbers.isEmpty();
    }
}
