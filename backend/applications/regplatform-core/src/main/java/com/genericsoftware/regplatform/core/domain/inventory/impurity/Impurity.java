package com.genericsoftware.regplatform.core.domain.inventory.impurity;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Impurity reference entity for cosmetic substances.
 *
 * <p>
 * Represents impurities and trace substances that may be present in cosmetic products. Each impurity can have multiple
 * CAS numbers and an optional comment.
 *
 * <p>
 * Example:
 *
 * <pre>
 * Impurity lead = Impurity.builder().name("Lead").comment("Heavy metal, neurotoxic").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "impurity", indexes = {@Index(name = "idx_impurity_name", columnList = "name")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Impurity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 200)
    @NotBlank(message = "{validation.impurity.name.not.blank}")
    @Size(max = 200, message = "{validation.impurity.name.size}")
    private String name;

    @Column(name = "comment", columnDefinition = "TEXT")
    @Size(max = 1000, message = "{validation.impurity.comment.size}")
    private String comment;

    @OneToMany(mappedBy = "impurity")
    @Builder.Default
    private List<ImpurityCasNumber> casNumbers = new ArrayList<>();

    @OneToMany(mappedBy = "impurity")
    @Builder.Default
    private List<ImpurityRestriction> restrictions = new ArrayList<>();

    /**
     * Helper method to extract CAS number values as a list of strings.
     *
     * @return list of CAS number values
     */
    public List<String> getCasNumberValues() {
        return casNumbers.stream().map(ImpurityCasNumber::getCasNumberValue).toList();
    }
}
