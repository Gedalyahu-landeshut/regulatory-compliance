package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * OriginType reference entity for categorizing raw materials by origin nature.
 *
 * <p>
 * Represents user-configurable origin types (e.g., Végétal, Animal, Minéral, Synthétique, etc.) that can be assigned to
 * raw materials to describe their primary source nature. This differs from geographic origin which tracks country-based
 * sourcing.
 *
 * <p>
 * Example usage:
 * 
 * <pre>
 * OriginType vegetal = OriginType.builder().name("Végétal").build();
 * </pre>
 *
 * @since 4.2.0
 */
@Entity
@Table(name = "origin_type", indexes = {@Index(name = "idx_origin_type_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OriginType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", unique = true, nullable = false, length = 200)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
