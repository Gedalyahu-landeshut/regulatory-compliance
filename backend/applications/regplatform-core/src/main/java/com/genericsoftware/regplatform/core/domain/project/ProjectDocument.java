package com.genericsoftware.regplatform.core.domain.project;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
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
 * An attachment of a Formulation {@link Project}: a link from the project to one stored file ({@link DocumentCore}).
 *
 * <p>
 * Deliberately thin (MP-729, design decision 3): no document type, language, dates or status. The file's name, size,
 * mime type and content live on {@code document_core}; the uploader and upload date are this row's {@code created_by} /
 * {@code created_date} audit columns, populated by {@link SystemAwareAuditingEntityListener} (left {@code null} for
 * system operations).
 *
 * <p>
 * {@code uq_project_document_document_core} makes the link one-to-one from the file's side. There is no JPA cascade to
 * {@code documentCore}: the file is created and deleted through {@code DocumentCoreService}. The database's
 * {@code ON DELETE CASCADE} would remove these rows with their project, but never the {@code document_core} rows they
 * point to; deleting a project therefore deletes the links explicitly ({@code ProjectDocumentService#detachAll}), then
 * the project (flushed, so a refusal surfaces before any file is touched), then each file and its row
 * ({@code ProjectDocumentService#deleteFiles}) - design doc §5, obligations 3 and 4.
 *
 * @since 1.0
 */
@Entity
@Table(name = "project_document", indexes = {@Index(name = "idx_project_document_project", columnList = "project_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDocument extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_core_id", nullable = false, unique = true)
    private DocumentCore documentCore;
}
