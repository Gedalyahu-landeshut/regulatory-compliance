package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Raw Material Code History entity tracking code changes per site.
 *
 * <p>
 * Records each time a raw material code is changed for a specific site. This enables audit trails and code change
 * history for compliance and tracking purposes. Each record captures the previous code value along with audit
 * information (created by, created date).
 *
 * <p>
 * The composite index on (rawmaterialId, siteId, createdDate) enables efficient queries for code history per raw
 * material, ordered by timestamp descending to show most recent changes first.
 *
 * <p>
 * Usage example:
 *
 * <pre>
 * RawMaterialCodeHistory history =
 *         RawMaterialCodeHistory.builder().rawmaterialId(UUID.fromString("...")).siteId(UUID.fromString("..."))
 *                 .previousCode("OLD-CODE-001").notes("Updated during inventory consolidation").build();
 * codeHistoryRepository.save(history);
 * </pre>
 *
 * @see RawmaterialSite
 * @since 5.1
 */
@Entity
@Table(name = "rawmaterial_code_history",
        indexes = {@Index(name = "idx_code_history_raw_material_site",
                columnList = "rawmaterial_id, site_id, created_date")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialCodeHistory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The raw material identifier. Part of composite index for efficient queries.
     */
    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawmaterialId;

    /**
     * The site identifier. Part of composite index for efficient queries.
     */
    @Column(name = "site_id", nullable = false)
    private UUID siteId;

    /**
     * The previous code value before the change. This is what the code was before it was updated.
     */
    @Column(name = "previous_code", length = 100, nullable = false)
    private String previousCode;

    /**
     * The date when the previous code was originally assigned or last modified. Captured from the RawmaterialSite's
     * modifiedDate (or createdDate if never modified) at the time of code change.
     */
    @Column(name = "previous_code_date")
    private ZonedDateTime previousCodeDate;

}
