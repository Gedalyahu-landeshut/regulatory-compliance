package com.genericsoftware.regplatform.core.domain.referencedata.formulation;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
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
 * Equipment reference data entity (MP-724).
 *
 * <p>
 * One named piece of equipment, of one {@link EquipmentType}, on one {@link Site}, with an optional free-text
 * description. Both associations are required and both foreign keys are {@code ON DELETE RESTRICT}
 * ({@code fk_equipment_equipment_type}, {@code fk_equipment_site}): a type or site still referenced here cannot be
 * deleted.
 *
 * <p>
 * The name is unique <strong>per site</strong> ({@code uq_equipment_site_name UNIQUE (site_id, name)}), not globally -
 * two sites can each have a "Tank 1". That constraint is created by the MP-724 migration and is only DECLARED here:
 * {@code ddl-auto=validate} does not check unique constraints or indexes, but the H2 and PostgreSQL test harnesses
 * generate their schema from these annotations and run no Flyway, so without the declaration the per-site rule would be
 * absent from every test schema. The migration's {@code chk_equipment_name_trimmed} is not declared and is therefore
 * absent from those test schemas.
 *
 * <p>
 * Both associations are {@code LAZY}; a list that shows the type name and the site name should fetch them in the query
 * rather than one row at a time.
 *
 * <pre>
 * Equipment tank = Equipment.builder().name("Tank 1").equipmentType(tankType).site(site).build();
 * </pre>
 *
 * @see EquipmentType
 * @since 1.0
 */
@Entity
@Table(name = "equipment",
        uniqueConstraints = @UniqueConstraint(name = "uq_equipment_site_name", columnNames = {"site_id", "name"}),
        indexes = {@Index(name = "idx_equipment_equipment_type_id", columnList = "equipment_type_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Equipment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_type_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_equipment_equipment_type"))
    private EquipmentType equipmentType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "site_id", nullable = false, foreignKey = @ForeignKey(name = "fk_equipment_site"))
    private Site site;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
