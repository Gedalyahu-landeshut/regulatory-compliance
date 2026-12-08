package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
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
 * Entity representing function assignment for a substance.
 *
 * <p>
 * Associates a substance with exactly one function from a defined list. This is a one-to-one relationship where each
 * substance can have only one primary function assignment. The substance_id serves as the primary key, enforcing the
 * one-to-one constraint at the database level.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_function_assignment",
        indexes = {
                @Index(name = "idx_substance_function_assignment_function_id", columnList = "substance_function_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceFunctionAssignment extends AuditableEntity {

    @Id
    private UUID substanceId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substance_function_id", nullable = false)
    private SubstanceFunction substanceFunction;
}
