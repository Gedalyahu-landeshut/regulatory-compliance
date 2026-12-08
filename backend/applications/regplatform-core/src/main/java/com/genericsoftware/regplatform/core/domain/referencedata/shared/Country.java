package com.genericsoftware.regplatform.core.domain.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Country or geographic area reference entity.
 *
 * <p>
 * Represents countries and geographic areas (e.g., ASEAN, EU) used in regulatory restrictions. This is a reference data
 * entity that serves as a lookup table for geographic areas.
 *
 * <p>
 * Example:
 *
 * <pre>
 * Country asean = Country.builder().code("ASEAN").name("ASEAN (Association of Southeast Asian Nations)")
 *         .region("Asia-Pacific").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "country")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Country extends AuditableEntity {

    @Id
    @Column(name = "code", length = 100)
    @NotBlank(message = "Country code is required")
    @Size(max = 100, message = "Country code must not exceed 100 characters")
    private String code;

    @Column(name = "name", nullable = false)
    @NotBlank(message = "Country name is required")
    @Size(max = 255, message = "Country name must not exceed 255 characters")
    private String name;

    @Column(name = "region")
    @Size(max = 255, message = "Region must not exceed 255 characters")
    private String region;

    /**
     * Whether this country record is active and available for selection.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
