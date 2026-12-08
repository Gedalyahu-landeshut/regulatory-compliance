package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.UUID;

/**
 * Entity representing a document attached to a substance.
 *
 * <p>
 * This entity links documents to substances in a one-to-many relationship. It provides simple document attachment
 * functionality for substances (US 1.5.1).
 * </p>
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_document",
        uniqueConstraints = {@UniqueConstraint(name = "uk_substance_document_core",
                columnNames = {"substance_id", "document_core_id"})})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class SubstanceDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "substance_id", nullable = false)
    private UUID substanceId;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "document_core_id", nullable = false)
    private DocumentCore documentCore;

    @Column(columnDefinition = "TEXT")
    private String comment;
}
