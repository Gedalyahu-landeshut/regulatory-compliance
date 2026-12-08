package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAuditEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Append-only audit trail entry recording a single event on a {@link RawmaterialBatch} (MP-604 §7).
 *
 * <p>
 * Rows are inserted and never updated; they are removed only when their parent batch is deleted, which the database
 * cascades. Deliberately does <strong>not</strong> extend {@code AuditableEntity}: the {@code
 * rawmaterial_batch_audit_entry} table has no {@code created_date}/{@code modified_date}/{@code created_by}/{@code
 * modified_by} columns, because {@code eventDate} and {@code userId} already record who did what and when. This matches
 * the {@code ProjectStatusHistory} append-only-trail precedent.
 *
 * <p>
 * {@code userId} is nullable so that events raised by the scheduled expiry job — which runs with no authenticated user
 * — can still be recorded, consistent with the project's system-aware auditing behaviour.
 *
 * <p>
 * Foreign keys use the same dual mapping as {@link RawmaterialBatch}: a writable raw {@code UUID} field plus a
 * read-only {@code @ManyToOne} for graph access.
 *
 * <p>
 * Example:
 *
 * <pre>
 * RawmaterialBatchAuditEntry entry = RawmaterialBatchAuditEntry.builder().batchId(batchId)
 *         .eventTypeId(statusChangedTypeId).eventDate(ZonedDateTime.now(ZoneOffset.UTC)).userId("user@example.com")
 *         .description("Status changed from Quarantine to Released").build();
 * </pre>
 *
 * @see RawmaterialBatch
 * @see BatchAuditEventType
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_batch_audit_entry",
        indexes = {
                @Index(name = "idx_rawmaterial_batch_audit_entry_batch_id_date", columnList = "batch_id, event_date")})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialBatchAuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The batch this entry belongs to. Deleting the batch cascades to its audit entries.
     */
    @Column(name = "batch_id", nullable = false)
    @NotNull(message = "Batch is required")
    private UUID batchId;

    /**
     * The kind of event recorded, referencing the {@code batch_audit_event_type} reference table.
     */
    @Column(name = "event_type_id", nullable = false)
    @NotNull(message = "Event type is required")
    private UUID eventTypeId;

    /**
     * Instant the event occurred (UTC). The audit trail is displayed most-recent-first on this column.
     */
    @Column(name = "event_date", nullable = false)
    @NotNull(message = "Event date is required")
    private ZonedDateTime eventDate;

    /**
     * Username of the user who triggered the event, or null for system-triggered events such as the scheduled expiry
     * job.
     */
    @Column(name = "user_id", length = 100)
    @Size(max = 100, message = "User must not exceed 100 characters")
    private String userId;

    /**
     * Human-readable description of what changed.
     */
    @Column(name = "description", nullable = false, columnDefinition = "text")
    @NotBlank(message = "Description is required")
    private String description;

    // Read-only relationships for object-graph access; the UUID fields above are the writable side.

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_batch_audit_entry_batch"))
    private RawmaterialBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_type_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_batch_audit_entry_event_type"))
    private BatchAuditEventType eventType;
}
