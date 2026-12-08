package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * One accepted vocabulary value for a {@link RawMaterialSpecificationRow} whose type is {@code TEXT_CONTROLLED}.
 *
 * <p>
 * Vocabulary is per-row, not per {@code AnalysisDefinition}: each row defines its own acceptable values independently
 * of every other row. A dedicated child table (rather than a JSON array) gives each value stable identity, which is
 * what "add-only, never edit an existing value" needs.
 * </p>
 *
 * <p>
 * "At least one value required to save" is deliberately NOT a DB constraint — a CHECK cannot see whether sibling rows
 * exist; {@code RawMaterialSpecificationService} enforces it at save time.
 * </p>
 *
 * @since 4.3
 */
@Entity
@Table(name = "spec_row_controlled_value")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpecRowControlledValue extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "specification_row_id", nullable = false)
    private RawMaterialSpecificationRow specificationRow;

    @Column(name = "value", nullable = false, length = 500)
    private String value;
}
