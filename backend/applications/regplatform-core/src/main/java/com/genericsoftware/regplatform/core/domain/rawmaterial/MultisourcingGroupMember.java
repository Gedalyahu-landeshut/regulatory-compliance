package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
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

import java.util.UUID;

/**
 * Membership of a raw material in a {@link MultisourcingGroup}: one row per member.
 *
 * <p>
 * A raw material belongs to <strong>at most one</strong> group. That invariant is owned by the database —
 * {@code uq_multisourcing_group_member_rawmaterial}, a unique constraint on {@code rawmaterial_id} — so it holds for
 * every writer and not only for the service, exactly as {@code uk_rawmaterial_manufacturer_rawmaterial} does for the
 * sibling junction. The service still pre-checks membership, so a user meets the rule's own message rather than a raw
 * constraint error; the constraint catches the race.
 *
 * <p>
 * Both foreign keys are {@code ON DELETE RESTRICT}. For {@code rawmaterial_id} that is deliberate and carries an
 * obligation: deleting a raw material is a second path into membership, so {@code RawMaterialService.delete} must
 * delete the member row and deactivate an emptied group <em>before</em> deleting the raw material. A cascade would let
 * a forgotten call empty a group silently, leaving an active group with zero members.
 *
 * <p>
 * No sourcing order, priority or rank is recorded here, and none is reserved: this entity gives a group members, not a
 * ranking.
 *
 * @see MultisourcingGroup
 * @see RawmaterialManufacturer
 * @since 1.0
 */
@Entity
@Table(name = "multisourcing_group_member",
        uniqueConstraints = {@UniqueConstraint(name = "uq_multisourcing_group_member_rawmaterial",
                columnNames = {"rawmaterial_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MultisourcingGroupMember extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The group this membership belongs to.
     */
    @Column(name = "group_id", nullable = false)
    private UUID groupId;

    /**
     * The member raw material. Spelled {@code rawmaterial_id}, as every live junction in this domain spells it.
     */
    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawmaterialId;

    /**
     * Read-only association to the group, for the "which group does this raw material belong to" read. The
     * {@code group_id} column above is the writable mapping.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_multisourcing_group_member_group"))
    private MultisourcingGroup multisourcingGroup;

    /**
     * Read-only association to the member raw material. The {@code rawmaterial_id} column above is the writable
     * mapping.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rawmaterial_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_multisourcing_group_member_rawmaterial"))
    private RawMaterial rawMaterial;
}
