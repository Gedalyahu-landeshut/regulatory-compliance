package com.genericsoftware.regplatform.core.domain.referencedata.shared;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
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
 * Entity representing a language that can be associated with documents.
 *
 * <p>
 * Languages are used to track the language of raw material documents, substance documents, and regulatory documents
 * across all domains.
 * </p>
 *
 * @since 1.0
 */
@Entity
@Table(name = "language")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Language extends AuditableEntity {

    @Id
    @Column(length = 2)
    @NotBlank(message = "Language code is required")
    @Size(max = 2, message = "Language code must not exceed 2 characters")
    private String code;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Language name is required")
    @Size(max = 100, message = "Language name must not exceed 100 characters")
    private String name;

    @Column(name = "native_name", nullable = false, length = 100)
    @NotBlank(message = "Native name is required")
    @Size(max = 100, message = "Native name must not exceed 100 characters")
    private String nativeName;
}
