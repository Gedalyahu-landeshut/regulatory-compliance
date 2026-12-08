package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
 * RawmaterialInternalStatus entity representing the relationship between a raw material and an internal status.
 *
 * <p>
 * Associates a raw material with a specific internal status. Each raw material can have only one internal status (1:1
 * relationship).
 *
 * <p>
 * Example:
 *
 * <pre>
 * RawmaterialInternalStatus rmis = RawmaterialInternalStatus.builder().rawmaterialId(UUID.fromString("..."))
 *         .internalStatusId(UUID.fromString("...")).build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_internal_status",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_rawmaterial_internal_status_unique", columnNames = {"rawmaterial_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialInternalStatus extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawmaterialId;

    @Column(name = "internal_status_id", nullable = false)
    private UUID internalStatusId;

    @ManyToOne
    @JoinColumn(name = "rawmaterial_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_internal_status_rawmaterial"))
    private RawMaterial rawMaterial;

    @ManyToOne
    @JoinColumn(name = "internal_status_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_internal_status_internal_status"))
    private InternalStatus internalStatus;
}
