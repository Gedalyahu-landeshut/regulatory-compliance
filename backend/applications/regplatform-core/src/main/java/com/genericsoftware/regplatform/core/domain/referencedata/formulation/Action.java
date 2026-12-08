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
 * Action reference data entity (MP-724).
 *
 * <p>
 * A step verb a company maintains for its operating procedures - weigh, heat, mix. Shaped exactly like
 * {@link EquipmentType}. The list is empty after the migration: every company enters its own actions.
 *
 * <p>
 * The table is named {@code action}. {@code ACTION} is a non-reserved key word in PostgreSQL and is not an H2 key word,
 * so the name is used unquoted on both engines.
 *
 * <p>
 * The name is unique globally ({@code uq_action_name}), case-sensitively in the database; a case-different duplicate is
 * refused by the service before the save. The migration also carries {@code chk_action_name_trimmed} (stored names are
 * trimmed and non-empty), which is not declared here and is therefore absent from the Hibernate-generated test schemas.
 *
 * <pre>
 * Action weigh = Action.builder().name("Weigh").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "action", uniqueConstraints = @UniqueConstraint(name = "uq_action_name", columnNames = {"name"}))
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Action extends AuditableEntity {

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
