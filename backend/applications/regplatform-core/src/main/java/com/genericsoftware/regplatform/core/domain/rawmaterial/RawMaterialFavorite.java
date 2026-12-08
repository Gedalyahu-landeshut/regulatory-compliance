package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Raw Material Favorite entity representing a user's favorite raw materials.
 *
 * <p>
 * Allows users to mark raw materials as favorites for quick access. Each user can favorite a raw material only once.
 * The composite index on (userId, rawMaterialId) ensures uniqueness and optimizes lookup queries.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * RawMaterialFavorite favorite =
 *         RawMaterialFavorite.builder().userId("user@example.com").rawMaterial(rawMaterial).build();
 * favoriteRepository.save(favorite);
 * </pre>
 *
 * @see RawMaterial
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_favorite",
        indexes = {@Index(name = "idx_favorite_user_id", columnList = "user_id"),
                @Index(name = "idx_favorite_raw_material_id", columnList = "raw_material_id")},
        uniqueConstraints = {@UniqueConstraint(name = "uk_favorite_user_raw_material",
                columnNames = {"user_id", "raw_material_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialFavorite extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * User identifier from Keycloak (typically email or username). This field is indexed for efficient lookup of all
     * favorites for a user.
     */
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;

    /**
     * The favorited raw material. Lazy loading is used as the raw material details are not always needed when listing
     * favorites.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;
}
