package com.genericsoftware.regplatform.core.domain.warning;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * RawMaterialFTO entity representing Freedom to Operate (FTO) information for a raw material.
 *
 * <p>
 * Each raw material can have at most one FTO record containing free-text field for entering intellectual property or
 * usage limitations related to the raw material.
 *
 * @since 1.0
 */
@Entity
@Table(name = "raw_material_fto",
        uniqueConstraints = {@UniqueConstraint(name = "uk_fto_raw_material", columnNames = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialFTO extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The raw material associated with this FTO information.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    /**
     * Free-text field containing intellectual property or usage limitations related to the raw material.
     */
    @Column(name = "fto_text", nullable = false, columnDefinition = "TEXT")
    private String ftoText;
}
