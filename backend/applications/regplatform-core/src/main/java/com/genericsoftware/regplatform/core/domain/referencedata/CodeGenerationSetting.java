package com.genericsoftware.regplatform.core.domain.referencedata;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * CodeGenerationSetting entity for managing code generation prefixes.
 *
 * <p>
 * Stores configurable prefixes for different types of code generation. Currently supports raw material code generation
 * (e.g., SAMP-0001, SAMP-0002, etc.).
 *
 * <p>
 * Example:
 *
 * <pre>
 * CodeGenerationSetting setting = CodeGenerationSetting.builder().codeType("RAW_MATERIAL").prefix("SAMP-").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "code_generation_setting",
        indexes = {@Index(name = "idx_code_type", columnList = "code_type", unique = true)},
        uniqueConstraints = {@UniqueConstraint(name = "uk_code_type", columnNames = {"code_type"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CodeGenerationSetting extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String codeType;

    @Column(nullable = false, length = 50)
    private String prefix;

    @Column(length = 500)
    private String description;
}
