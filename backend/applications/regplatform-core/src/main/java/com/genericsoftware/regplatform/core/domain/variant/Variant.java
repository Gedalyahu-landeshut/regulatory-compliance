package com.genericsoftware.regplatform.core.domain.variant;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.project.Project;
import jakarta.persistence.Column;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Variant entity - level 2 of the Formulation hierarchy ({@code Project &gt; Variant &gt; Formula &gt; Batch}).
 *
 * <p>
 * A Variant is a lightweight declination container under a {@link Project} - a shade, fragrance, or texture variation
 * of the same project brief.
 *
 * <p>
 * The relationship to {@code Formula} is owned by the child: {@code Formula.variant} is the foreign key, and this
 * entity deliberately declares <strong>no</strong> {@code @OneToMany} collection back to it. That is not an omission -
 * a mapped collection is what makes a list read lazily load formulas row by row, so the Variants list would pay one
 * query per variant. Read paths get each Variant's latest formula and its formula count through {@code VariantService},
 * which resolves an entire page in a fixed two formula queries - one grouped count and one ordered projection (MP-693
 * &sect;10.1).
 *
 * <p>
 * {@code texture} and {@code fragrance} are not required at creation time - the frontend only collects {@code name},
 * {@code code}, and {@code projectId} (plus optional {@code shade}/{@code description}) on the create form, and these
 * two fields are filled in afterward via a full update on the Variant detail page. They are still modelled as plain
 * nullable columns; there is no persistence-layer distinction between "not yet set" and "cleared".
 *
 * <p>
 * {@code color} (MP-631) is an optional colour-swatch hex code, e.g. {@code #1a1a1a}, distinct from the free-text
 * {@code shade} descriptor. Like {@code texture}/{@code fragrance}, it is only ever set via update, never at creation;
 * {@code null} means no swatch is rendered.
 *
 * @since 1.0
 */
@Entity
@Table(name = "variant", indexes = {@Index(name = "idx_variant_project_id", columnList = "project_id"),
        @Index(name = "idx_variant_code", columnList = "code"), @Index(name = "idx_variant_name", columnList = "name")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Variant extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "shade", length = 255)
    private String shade;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "texture", length = 255)
    private String texture;

    @Column(name = "fragrance", length = 255)
    private String fragrance;

    @Column(name = "color", length = 7)
    private String color;
}
