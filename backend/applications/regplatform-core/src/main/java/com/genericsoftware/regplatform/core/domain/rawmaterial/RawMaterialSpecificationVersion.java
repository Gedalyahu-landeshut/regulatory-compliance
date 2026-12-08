package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A versioned snapshot of a raw material's technical specification.
 *
 * <p>
 * Each raw material can have multiple specification versions; rows are attached to a version. Version numbers are
 * unique per raw material (enforced by {@code uq_rm_spec_version}).
 * </p>
 *
 * @since 4.2
 */
@Entity
@Table(name = "rawmaterial_specification_version",
        uniqueConstraints = @UniqueConstraint(name = "uq_rm_spec_version",
                columnNames = {"rawmaterial_id", "version_number"}))
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialSpecificationVersion extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rawmaterial_id", nullable = false)
    private RawMaterial rawMaterial;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Builder.Default
    @OneToMany(mappedBy = "version", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RawMaterialSpecificationRow> rows = new ArrayList<>();
}
