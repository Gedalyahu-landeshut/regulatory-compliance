package com.genericsoftware.regplatform.core.domain.referencedata.impurity;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

/**
 * RestrictionList reference entity for regulatory restriction lists.
 *
 * <p>
 * Represents predefined and custom regulatory restriction lists that can be applied to impurities (e.g., IFRA, CMR,
 * SVHC, P65, etc.). Uses UUID as primary key with unique name constraint.
 *
 * <p>
 * Example:
 *
 * <pre>
 * RestrictionList ifra = RestrictionList.builder().name("IFRA")
 *         .description("International Fragrance Association restrictions").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "restriction_list", indexes = {@Index(name = "idx_restriction_list_name", columnList = "name")},
        uniqueConstraints = {@UniqueConstraint(name = "uq_restriction_list_name", columnNames = "name")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestrictionList extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, unique = true)
    @NotBlank(message = "{validation.restriction.list.name.not.blank}")
    @Size(max = 255, message = "{validation.restriction.list.name.size}")
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Whether this restriction list is active and available for selection.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
