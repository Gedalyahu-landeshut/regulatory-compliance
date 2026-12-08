package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One substance of a {@link MultisourcingGroup}'s identity: the {substance, percentage} pairs its members share.
 *
 * <p>
 * The identity is the <strong>substance id</strong> and never a name. A substance carries several editable names (EU
 * INCI, US INCI, alias types), so comparing names would give a different answer depending on which name you looked at,
 * and would change answer when someone renames a substance — silently redefining who is interchangeable with whom.
 *
 * <p>
 * {@code uq_multisourcing_group_composition_substance} admits one row per substance per group, which is what makes the
 * compatibility comparison a comparison of two <em>sets</em> rather than of two bags.
 *
 * <p>
 * These rows are written <strong>once</strong>, by the create-group service method, in the same transaction as the
 * group and its first member, from the founding raw material's ACTIVE composition with ingredient and allergen
 * percentages summed per substance. Nothing recomputes them: joining is checked <em>against</em> them, leaving does not
 * touch them — which is what lets a group survive losing every member while keeping the composition that defines it —
 * and the identity edit changes only the group's code, name and comment.
 *
 * <p>
 * {@code percentage} is a {@link BigDecimal} at the same precision and scale as
 * {@code ingredient_composition.percentage_used} and {@code allergen_composition.percentage_used}, so two identical
 * compositions cannot look different through a rounding or a scale difference. It is {@code NOT NULL} and {@code >= 0};
 * because SQL {@code SUM} ignores NULLs, the writer must additionally assert that the source composition has no
 * unrecorded percentage before aggregating.
 *
 * @see MultisourcingGroup
 * @since 1.0
 */
@Entity
@Table(name = "multisourcing_group_composition",
        uniqueConstraints = {@UniqueConstraint(name = "uq_multisourcing_group_composition_substance",
                columnNames = {"group_id", "substance_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MultisourcingGroupComposition extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The group whose identity this row is part of.
     */
    @Column(name = "group_id", nullable = false)
    private UUID groupId;

    /**
     * The substance this row identifies. The identity is this id, never a substance name.
     */
    @Column(name = "substance_id", nullable = false)
    private UUID substanceId;

    /**
     * The substance's share of the composition, ingredients and allergens summed per substance.
     */
    @Column(name = "percentage", nullable = false, precision = 10, scale = 6)
    private BigDecimal percentage;

    /**
     * Read-only association to the group. The {@code group_id} column above is the writable mapping.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_multisourcing_group_composition_group"))
    private MultisourcingGroup multisourcingGroup;

    /**
     * Read-only association to the substance. The {@code substance_id} column above is the writable mapping, and it is
     * the id that the compatibility comparison uses.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substance_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_multisourcing_group_composition_substance"))
    private Substance substance;
}
