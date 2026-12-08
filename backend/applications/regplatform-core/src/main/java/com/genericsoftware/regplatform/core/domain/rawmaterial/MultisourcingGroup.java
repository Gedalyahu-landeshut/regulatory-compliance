package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Multisourcing group entity: a set of interchangeable raw materials.
 *
 * <p>
 * A group's identity is the composition its members share — the same substances at the same percentages, ingredients
 * and allergens taken together — held as {@link MultisourcingGroupComposition} rows on the group itself rather than
 * re-derived from the members on each read. Membership is a {@link MultisourcingGroupMember} row, and a raw material
 * belongs to at most one group.
 *
 * <p>
 * A group is <strong>never deleted</strong>. When its last member leaves it becomes inactive, keeping the composition
 * that defines it and the Group Code it was created under.
 *
 * <p>
 * The {@code code} is mandatory and unique in any letter case across active and inactive groups, enforced by the
 * {@code uq_multisourcing_group_code_lower} unique index on {@code LOWER(code)}. A stored code is always trimmed and
 * non-blank ({@code chk_multisourcing_group_code_trimmed}). Neither constraint is declarable as a JPA annotation — both
 * live in {@code V035__Create_Multisourcing_Group_Tables.sql}, which owns the schema.
 *
 * <p>
 * Usage example:
 *
 * <pre>
 * MultisourcingGroup group = MultisourcingGroup.builder().code("MSG-1001").name("Glycerin 99.5%").build();
 * </pre>
 *
 * @see MultisourcingGroupMember
 * @see MultisourcingGroupComposition
 * @since 1.0
 */
@Entity
@Table(name = "multisourcing_group")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MultisourcingGroup extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The Group Code. Mandatory, at most 50 characters, no imposed format, and unique case-insensitively across active
     * and inactive groups.
     */
    @Column(name = "code", nullable = false, length = 50)
    private String code;

    /**
     * Optional group name. Nullable because blank is a legal value that clears the field.
     */
    @Column(name = "name", length = 150)
    private String name;

    /**
     * Optional free-text comment. Nullable because blank is a legal value that clears the field.
     */
    @Column(name = "comment", length = 500)
    private String comment;

    /**
     * Lifecycle flag, not reference data. Set to {@code false} by the service when the group's last member leaves; the
     * row itself survives. Nothing else writes it — no request body carries it and the group is not admin-managed
     * reference data, since either would resurrect a retired group under its historical Group Code.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
