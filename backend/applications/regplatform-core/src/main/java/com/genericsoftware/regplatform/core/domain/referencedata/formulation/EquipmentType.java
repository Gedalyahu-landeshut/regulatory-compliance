package com.genericsoftware.regplatform.core.domain.referencedata.formulation;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Equipment type reference data entity (MP-724).
 *
 * <p>
 * A kind of equipment a company maintains - tank, balance, mixer. Each {@link Equipment} has exactly one type. The list
 * is empty after the migration: every company enters its own types.
 *
 * <p>
 * The name is unique ({@code uq_equipment_type_name}), case-sensitively in the database; a case-different duplicate is
 * refused by the service before the save. The migration also carries {@code chk_equipment_type_name_trimmed} (stored
 * names are trimmed and non-empty), which is not declared here and is therefore absent from the Hibernate-generated
 * test schemas.
 *
 * <p>
 * No {@code @Index} is declared: the migration creates no name index beyond the one backing the unique constraint.
 *
 * <pre>
 * EquipmentType tank = EquipmentType.builder().name("Tank").build();
 * </pre>
 *
 * @see Equipment
 * @since 1.0
 */
@Entity
@Table(name = "equipment_type",
        uniqueConstraints = @UniqueConstraint(name = "uq_equipment_type_name", columnNames = {"name"}))
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
