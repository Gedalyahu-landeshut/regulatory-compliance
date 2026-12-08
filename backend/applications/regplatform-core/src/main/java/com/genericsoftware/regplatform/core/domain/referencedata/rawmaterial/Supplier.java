package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Supplier reference data entity.
 *
 * <p>
 * Represents a supplier that can provide raw materials. Each supplier has a unique code and name. Suppliers are linked
 * to raw materials through the RawmaterialSupplier entity in a one-to-one relationship.
 * </p>
 *
 * @since 3.1.1
 */
@Entity
@Table(name = "supplier")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Supplier extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    @NotBlank(message = "{validation.supplier.code.not.blank}")
    @Size(max = 100, message = "{validation.supplier.code.size}")
    private String code;

    @Column(name = "name", nullable = false)
    @NotBlank(message = "{validation.supplier.name.not.blank}")
    @Size(max = 255, message = "{validation.supplier.name.size}")
    private String name;
}
