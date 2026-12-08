package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Junction entity linking substances to their families.
 *
 * <p>
 * Associates a substance with one or more substance families. This is a many-to-many junction table that allows
 * substances to be grouped by family. Each combination of substance and family is unique.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_family_assignment",
        indexes = {@Index(name = "idx_substance_family_assignment_substance_id", columnList = "substance_id"),
                @Index(name = "idx_substance_family_assignment_family_id", columnList = "family_id")},
        uniqueConstraints = {@UniqueConstraint(name = "unique_substance_family_assignment",
                columnNames = {"substance_id", "family_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceFamilyAssignment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "family_id", nullable = false)
    private SubstanceFamily substanceFamily;
}
