package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * RawMaterialPropertyDefinition entity representing a property type for raw materials.
 *
 * <p>
 * Each property definition has a unique name that serves as the primary identifier alongside UUID. Property definitions
 * are used to define the specifications and characteristics that can be assigned to raw materials.
 *
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_property_definitions",
        indexes = {@Index(name = "idx_rawmaterial_property_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialPropertyDefinition extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 200)
    private String name;

    /**
     * Whether this property definition is active and available for selection.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
