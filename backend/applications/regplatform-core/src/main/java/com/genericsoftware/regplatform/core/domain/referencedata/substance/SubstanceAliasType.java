package com.genericsoftware.regplatform.core.domain.referencedata.substance;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Alias type reference data entity for substances.
 *
 * <p>
 * Represents types of aliases that can be assigned to substances (e.g., Trade Name, ECHA Name, etc). Each alias type
 * has a unique name and maintains full audit trail.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_alias_type",
        indexes = {@Index(name = "idx_substance_alias_type_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceAliasType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
