package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Represents the animal testing compliance status of a raw material.
 *
 * <p>
 * Records whether the raw material has been tested on animals after the regulatory ban date of March 2009, along with
 * any related comments.
 *
 * <p>
 * This entity tracks:
 * <ul>
 * <li>No animal testing performed after March 2009 (checkbox status)</li>
 * <li>Additional comments about testing history or compliance notes</li>
 * <li>Standard audit fields (createdDate, modifiedDate, createdBy, modifiedBy)</li>
 * </ul>
 *
 * @see RawMaterial
 * @see AuditableEntity
 * @since 1.1
 */
@Entity
@Table(name = "raw_material_testing_status",
        indexes = {@Index(name = "idx_rm_testing_status_raw_material", columnList = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialTestingStatus extends AuditableEntity {

    /**
     * Unique identifier for this testing status record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Reference to the raw material this testing status belongs to.
     *
     * <p>
     * Many-to-one relationship: each raw material can have one testing status.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    /**
     * Compliance status: no animal testing performed after March 2009.
     *
     * <p>
     * Values:
     * <ul>
     * <li>{@code true} - No animal testing performed after March 2009 (compliant)</li>
     * <li>{@code false} - Animal testing may have been performed or information missing</li>
     * </ul>
     */
    @Column(name = "no_animal_testing_after_march_2009", nullable = false)
    @Builder.Default
    private Boolean noAnimalTestingAfterMarch2009 = false;

    /**
     * Additional comments regarding testing history or compliance notes.
     *
     * <p>
     * Free-text field for storing detailed information about:
     * <ul>
     * <li>Testing history and methodology</li>
     * <li>Regulatory compliance details</li>
     * <li>Sources of testing information</li>
     * <li>Any exceptions or special considerations</li>
     * </ul>
     */
    @Column(name = "comment", length = 2000)
    private String comment;
}
