package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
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
 * Entity representing alternative names or aliases for substances.
 *
 * <p>
 * Stores alternative names or identifiers for substances, linking them to INCI ingredients through a specific alias
 * type. Each substance can have at most ONE alias assignment per alias type. The combination of substance and alias
 * type must be unique.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_alias",
        indexes = {@Index(name = "idx_substance_alias_substance_id", columnList = "substance_id"),
                @Index(name = "idx_substance_alias_alias_type_id", columnList = "alias_type_id"),
                @Index(name = "idx_substance_alias_inci_id", columnList = "inci_id")},
        uniqueConstraints = {@UniqueConstraint(name = "unique_substance_alias_type",
                columnNames = {"substance_id", "alias_type_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceAlias extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alias_type_id", nullable = false)
    private SubstanceAliasType aliasType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inci_id", nullable = false)
    private Inci inci;
}
