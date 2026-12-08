package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Raw Material Regulatory Notes entity storing regulatory notes associated with a raw material.
 *
 * <p>
 * Allows storing detailed regulatory notes about a raw material. There is one note record per raw material.
 *
 * <p>
 * Usage example:
 *
 * <pre>
 * RawMaterialRegulatoryNotes notes = RawMaterialRegulatoryNotes.builder().rawmaterial(rawMaterialEntity)
 *         .notes("Special handling required - refer to regulatory documentation").build();
 * notesRepository.save(notes);
 * </pre>
 *
 * @since 5.1
 */
@Entity
@Table(name = "rawmaterial_regulatory_notes",
        indexes = {@Index(name = "idx_regulatory_notes_raw_material", columnList = "rawmaterial_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialRegulatoryNotes extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The raw material this regulatory note belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rawmaterial_id", nullable = false, unique = true)
    private RawMaterial rawmaterial;

    /**
     * The regulatory notes content associated with this raw material.
     */
    @Column(name = "notes", columnDefinition = "text", nullable = false)
    private String notes;
}
