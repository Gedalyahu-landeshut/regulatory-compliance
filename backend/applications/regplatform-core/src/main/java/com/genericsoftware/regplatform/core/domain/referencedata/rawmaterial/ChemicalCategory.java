package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * ChemicalCategory reference entity for categorizing raw materials by chemical class.
 *
 * <p>
 * Represents user-configurable chemical categories (e.g., Surfactant, Emollient, Preservative, Solvent, Thickener,
 * etc.) that can be assigned to raw materials for better organization and regulatory compliance.
 *
 * @since 4.1.1
 */
@Entity
@Table(name = "chemical_category",
        indexes = {@Index(name = "idx_chemical_category_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChemicalCategory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", unique = true, nullable = false, length = 200)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
