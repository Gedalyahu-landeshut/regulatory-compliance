package com.genericsoftware.regplatform.core.domain.formula;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * One entry of a Formula's read-only History trail (MP-612 §6).
 *
 * <p>
 * The trail is append-only: an entry is never updated and never deleted (§6.1), which is why this entity deliberately
 * does <strong>not</strong> extend {@code AuditableEntity} - a {@code modified_date} on a row that can never change
 * would contradict the guarantee, and the corresponding columns do not exist in the table. {@link #eventDate} and
 * {@link #eventUser} carry the who/when instead. The trail disappears only with its Formula, by cascade.
 *
 * <p>
 * {@link #eventUser} is a plain username rather than a reference to a team member because §6.3 requires the literal
 * value {@code System} for automatically triggered events, which is not a person.
 *
 * <p>
 * {@link #attribute} stores the DTO field KEY (e.g. {@code industrialSiteId}), not a display label: the frontend
 * resolves the label at render time, so the stored value never changes meaning.
 *
 * @see Formula
 * @see FormulaAuditEventType
 * @since 1.0
 */
@Entity
@Table(name = "formula_audit_event",
        indexes = {@Index(name = "idx_formula_audit_event_formula_id_date", columnList = "formula_id, event_date"),
                @Index(name = "idx_formula_audit_event_type_id", columnList = "event_type_id")})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormulaAuditEvent {

    /** The {@link #eventUser} value recorded for automatically triggered events (§6.3). */
    public static final String SYSTEM_USER = "System";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formula_id", nullable = false)
    private Formula formula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_type_id", nullable = false)
    private FormulaAuditEventType eventType;

    @Column(name = "event_date", nullable = false)
    private ZonedDateTime eventDate;

    /** Username of the actor, or {@link #SYSTEM_USER} for automatic events (§6.3). */
    @Column(name = "event_user", nullable = false, length = 100)
    private String eventUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_status_id")
    private FormulaStatus fromStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_status_id")
    private FormulaStatus toStatus;

    /** The changed attribute's field key, for {@code ATTRIBUTE_MODIFIED} events. */
    @Column(name = "attribute", length = 100)
    private String attribute;

    @Column(name = "previous_value", columnDefinition = "TEXT")
    private String previousValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    /** Reason supplied by the actor, mandatory for rejection and unlock (§4.2, §4.4). */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    /** Free-form detail, e.g. {@code Duplicated from PRJ5234MA-1.03}. */
    @Column(name = "detail", columnDefinition = "TEXT")
    private String detail;
}
