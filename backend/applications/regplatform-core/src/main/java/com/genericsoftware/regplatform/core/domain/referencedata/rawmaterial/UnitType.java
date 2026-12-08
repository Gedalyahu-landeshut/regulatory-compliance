package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Reference data entity representing a category of measurement unit (e.g. Weight, Volume).
 *
 * <p>
 * Replaces the former hardcoded {@code unit_type_check} CHECK constraint on {@code unit.type}: unit categories are now
 * admin-managed reference data, which is what allows the specification-row dialog to offer a unit-type filter that
 * narrows the unit dropdown.
 * </p>
 *
 * <p>
 * A {@code unit_type} referenced by any {@link Unit} cannot be deleted ({@code ON DELETE RESTRICT}); deactivate it via
 * {@code active} instead.
 * </p>
 *
 * @since 4.3
 */
@Entity
@Table(name = "unit_type", indexes = {@Index(name = "idx_unit_type_code", columnList = "code")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UnitType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
