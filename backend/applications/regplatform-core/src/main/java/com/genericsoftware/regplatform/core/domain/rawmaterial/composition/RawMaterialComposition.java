package com.genericsoftware.regplatform.core.domain.rawmaterial.composition;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * RawMaterialComposition entity representing a versioned composition of a raw material.
 *
 * <p>
 * This entity manages version-controlled compositions for raw materials, supporting:
 * <ul>
 * <li>Automatic versioning when changes are made on different calendar days</li>
 * <li>Manual version creation with mandatory comments</li>
 * <li>Separation of ingredient and allergen compositions</li>
 * <li>Version history tracking and comparison</li>
 * </ul>
 *
 * <p>
 * Each version has:
 * <ul>
 * <li>Version number (auto-incremented per raw material)</li>
 * <li>Status (DRAFT, ACTIVE, or SUPERSEDED)</li>
 * <li>Associated ingredient compositions</li>
 * <li>Associated allergen compositions</li>
 * <li>Mandatory comment explaining the version change</li>
 * </ul>
 *
 * @see RawMaterial
 * @see IngredientComposition
 * @see AllergenComposition
 * @see ImpurityComposition
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_composition",
        indexes = {@Index(name = "idx_composition_rawmaterial_id", columnList = "rawmaterial_id"),
                @Index(name = "idx_composition_status", columnList = "status"),
                @Index(name = "idx_composition_version_date", columnList = "rawmaterial_id,effective_date")},
        uniqueConstraints = {@UniqueConstraint(name = "unique_composition_version",
                columnNames = {"rawmaterial_id", "version_number"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialComposition extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Reference to the parent raw material.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rawmaterial_id", nullable = false)
    private RawMaterial rawMaterial;

    /**
     * UUID of the raw material (denormalized for query performance).
     */
    @Column(name = "rawmaterial_id", insertable = false, updatable = false)
    private UUID rawMaterialId;

    /**
     * Auto-incremented version number for this raw material's compositions.
     */
    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    /**
     * The date this version became effective.
     */
    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    /**
     * Mandatory comment explaining the reason for this version change.
     */
    @Column(name = "version_comment", nullable = false, columnDefinition = "text")
    private String versionComment;

    /**
     * Status of this composition version.
     * <ul>
     * <li>DRAFT: Being edited, not yet active</li>
     * <li>ACTIVE: Current active version</li>
     * <li>SUPERSEDED: Archived, replaced by newer version</li>
     * </ul>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CompositionStatus status;

    /**
     * List of ingredient compositions in this version. These are non-allergen substances and allergens with override
     * flag enabled.
     */
    @OneToMany(mappedBy = "composition", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<IngredientComposition> ingredientCompositions = new ArrayList<>();

    /**
     * List of allergen compositions in this version. These are allergen substances without override flag (excluded from
     * main ingredient calculation).
     */
    @OneToMany(mappedBy = "composition", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<AllergenComposition> allergenCompositions = new ArrayList<>();

    /**
     * List of impurity compositions in this version. These are trace substances and impurities associated with the raw
     * material, separate from the main ingredient and allergen compositions.
     */
    @OneToMany(mappedBy = "composition", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ImpurityComposition> impurityCompositions = new ArrayList<>();
}
