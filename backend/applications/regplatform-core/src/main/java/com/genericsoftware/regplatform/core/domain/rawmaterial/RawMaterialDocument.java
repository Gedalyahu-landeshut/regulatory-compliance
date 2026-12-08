package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Language;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.DocumentType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entity representing an advanced document attached to a raw material.
 *
 * <p>
 * This entity provides comprehensive document management for raw materials (US 3.3.1) with metadata such as document
 * type, language, expiration dates, and status tracking.
 * </p>
 *
 * @since 1.0
 */
@Entity
@Table(name = "raw_material_document")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(SystemAwareAuditingEntityListener.class)
@AttributeOverrides({@AttributeOverride(name = "createdDate", column = @Column(name = "created_on", updatable = false)),
        @AttributeOverride(name = "modifiedDate", column = @Column(name = "updated_on")),
        @AttributeOverride(name = "createdBy", column = @Column(name = "created_by", updatable = false, length = 100)),
        @AttributeOverride(name = "modifiedBy", column = @Column(name = "updated_by", length = 100))})
public class RawMaterialDocument extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "raw_material_id", nullable = false)
    private UUID rawMaterialId;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "document_core_id", nullable = false)
    private DocumentCore documentCore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_type_id", nullable = false)
    private DocumentType documentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_code", nullable = false)
    private Language language;

    @Column(name = "document_date")
    private LocalDate documentDate;

    @Column(name = "document_expiration_date")
    private LocalDate documentExpirationDate;

    @Column(name = "document_request_date")
    private LocalDate documentRequestDate;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.ACTIVE;
}
