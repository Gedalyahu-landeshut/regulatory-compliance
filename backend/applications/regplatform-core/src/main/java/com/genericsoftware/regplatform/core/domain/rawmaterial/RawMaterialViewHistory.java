package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Raw Material View History entity tracking user views for recent access feature.
 *
 * <p>
 * Records each time a user views a raw material detail page. This enables features like "recently viewed" lists and
 * usage analytics. The system maintains a limited history per user (typically 50 most recent views) to optimize storage
 * and query performance.
 *
 * <p>
 * The composite index on (userId, viewedAt) enables efficient queries for recent views. Views are ordered by timestamp
 * descending to show most recent first.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * RawMaterialViewHistory history = RawMaterialViewHistory.builder().userId("user@example.com").rawMaterial(rawMaterial)
 *         .viewedAt(ZonedDateTime.now(ZoneOffset.UTC)).build();
 * historyRepository.save(history);
 * </pre>
 *
 * @see RawMaterial
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_view_history",
        indexes = {@Index(name = "idx_history_user_viewed", columnList = "user_id, viewed_at"),
                @Index(name = "idx_history_raw_material_id", columnList = "raw_material_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialViewHistory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * User identifier from Keycloak (typically email or username). This field is part of a composite index with
     * viewedAt for efficient recent history queries.
     */
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;

    /**
     * The viewed raw material. Lazy loading is used as full material details are not needed when listing recent views
     * (only commercial name is typically displayed).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    /**
     * Timestamp when the raw material was viewed (UTC). This field is indexed for efficient ordering and filtering of
     * recent views. Always set to current UTC time when creating new view records.
     */
    @Column(name = "viewed_at", nullable = false)
    private ZonedDateTime viewedAt;
}
