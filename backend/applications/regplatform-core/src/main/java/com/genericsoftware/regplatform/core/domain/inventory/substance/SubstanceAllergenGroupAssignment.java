package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity representing allergen group assignment for a substance.
 *
 * <p>
 * Associates a substance with exactly one allergen group. This is a one-to-one relationship where each substance can
 * have only one allergen group assignment. The substance_id serves as the primary key, enforcing the one-to-one
 * constraint at the database level.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_allergen_group_assignment",
        indexes = {@Index(name = "idx_substance_allergen_group_assignment_group_id", columnList = "group_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceAllergenGroupAssignment extends AuditableEntity {

    @Id
    private UUID substanceId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private SubstanceAllergenGroup allergenGroup;
}
