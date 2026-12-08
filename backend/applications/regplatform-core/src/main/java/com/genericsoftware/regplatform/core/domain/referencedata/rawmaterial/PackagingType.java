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
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Packaging type reference data entity.
 *
 * <p>
 * Represents the packaging format used for a supplier price bracket (e.g. Drum, Bag, IBC). The {@code code} field is a
 * short machine-readable identifier; {@code label} is the human-readable display string.
 *
 * <pre>
 * PackagingType drum = PackagingType.builder().code("DRUM").label("Drum").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "packaging_type",
        indexes = {@Index(name = "idx_packaging_type_code", columnList = "code", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PackagingType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "label", nullable = false, length = 100)
    private String label;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
