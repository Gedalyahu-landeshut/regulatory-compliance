package com.genericsoftware.regplatform.core.domain.inventory;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "inci",
        indexes = {@Index(name = "unique_inci_name", columnList = "name", unique = true),
                @Index(name = "idx_inci_annex_reference", columnList = "annex_reference"),
                @Index(name = "idx_inci_us_monograph", columnList = "us_monograph"),
                @Index(name = "idx_inci_eu_inventory_source", columnList = "eu_inventory_source"),
                @Index(name = "idx_inci_us_inventory_source", columnList = "us_inventory_source"),
                @Index(name = "idx_inci_comment", columnList = "comment")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Inci extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, columnDefinition = "text")
    private String name;

    @Column(name = "annex_reference", length = 200)
    private String annexReference;

    @Column(name = "us_monograph", length = 200)
    private String usMonograph;

    @Column(name = "eu_inventory_source", length = 200)
    private String euInventorySource;

    @Column(name = "us_inventory_source", length = 200)
    private String usInventorySource;

    @Column(name = "comment", length = 2000)
    private String comment;

    /**
     * Normalizes entity fields before persisting to the database. Currently converts the INCI name to uppercase to
     * ensure consistent storage format and case-insensitive uniqueness. Can be extended to normalize other fields in
     * the future.
     *
     * <p>
     * Called automatically by JPA before INSERT and UPDATE operations.
     *
     * @since 1.0
     */
    @PrePersist
    @PreUpdate
    private void normalize() {
        if (name != null) {
            name = name.toUpperCase();
        }
    }
}
