package com.genericsoftware.regplatform.core.domain.referencedata.formulation;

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
 * Formulation product type reference data entity (e.g. "Mascara", "Lip Liner").
 *
 * <p>
 * Distinct from {@link com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType}, which classifies
 * raw materials and is an unrelated domain concept. This entity categorizes a Formulation Project's cosmetic product
 * category and carries an optional {@code galenicCode} (e.g. "MA") that is appended to the auto-suggested Project Code.
 *
 * @since 1.0
 */
@Entity
@Table(name = "formulation_product_type",
        indexes = {@Index(name = "idx_formulation_product_type_name", columnList = "name", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormulationProductType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "galenic_code", length = 10)
    private String galenicCode;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
