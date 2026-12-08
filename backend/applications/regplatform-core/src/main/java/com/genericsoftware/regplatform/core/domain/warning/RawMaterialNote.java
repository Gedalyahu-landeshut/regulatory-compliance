package com.genericsoftware.regplatform.core.domain.warning;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * RawMaterialNote entity representing general notes or comments for a raw material.
 *
 * <p>
 * Each raw material can have at most one note record containing free-text field for general comments or explanations
 * related to the raw material.
 *
 * @since 1.0
 */
@Entity
@Table(name = "raw_material_note",
        uniqueConstraints = {@UniqueConstraint(name = "uk_note_raw_material", columnNames = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialNote extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The raw material associated with this note.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    /**
     * Free-text field containing general comments or explanations related to the raw material.
     */
    @Column(name = "note_text", nullable = false, columnDefinition = "TEXT")
    private String noteText;
}
