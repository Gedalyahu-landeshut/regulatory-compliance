package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaAuditEvent;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.dto.formula.FormulaAuditEventResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.formula.FormulaAuditEventMapper;
import com.genericsoftware.regplatform.core.repository.formula.FormulaAuditEventRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaAuditEventTypeRepository;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Writes and reads a Formula's History trail (MP-612 §6).
 *
 * <p>
 * Separated from {@code FormulaService} because the trail has its own responsibility: it is append-only, it resolves
 * every stored value to a display string at WRITE time, and it is the only place the §6.3 {@code System} attribution is
 * produced. Keeping it here means {@code FormulaService} states what happened while this class decides how it is
 * recorded.
 *
 * <p>
 * <strong>Display values are resolved on write, not on read.</strong> An audit entry stores the site name, the
 * formulator's display name, or {@code Yes}/{@code No} - never an identifier. That is deliberate for a regulatory
 * trail: renaming a site later must not retroactively rewrite what the history says was changed at the time. The read
 * path therefore performs no resolution at all.
 *
 * @see FormulaAuditEvent
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FormulaAuditService {

    /** §6.2 event type: a formula was created. */
    public static final String EVENT_CREATED = "CREATED";

    /** §6.2 event type: a formula moved between statuses. */
    public static final String EVENT_STATUS_CHANGED = "STATUS_CHANGED";

    /** §6.2 event type: a locked composition was reopened. */
    public static final String EVENT_COMPOSITION_UNLOCKED = "COMPOSITION_UNLOCKED";

    /** §6.2 event type: one of the eight audited attributes changed. */
    public static final String EVENT_ATTRIBUTE_MODIFIED = "ATTRIBUTE_MODIFIED";

    /** §6.2 event type: a composition line received a raw material (MP-690). Seeded by V028 under this code. */
    public static final String EVENT_LINE_MATERIAL_ADDED = "INGREDIENT_ADDED";

    /** §6.2 event type: a raw material left a composition line (MP-690). Seeded by V028 under this code. */
    public static final String EVENT_LINE_MATERIAL_REMOVED = "INGREDIENT_REMOVED";

    private final FormulaAuditEventRepository repository;
    private final FormulaAuditEventTypeRepository eventTypeRepository;

    /**
     * Reads one formula's history, paginated and ordered by the caller's sort (§6.3).
     *
     * @param formulaId the formula whose history is read
     * @param pageable pagination and sort
     * @return a page of display-ready audit entries
     */
    @Transactional(readOnly = true)
    public Page<FormulaAuditEventResponse> findByFormulaId(UUID formulaId, Pageable pageable) {
        log.debug("Fetching audit trail for formula {} with pagination {}", formulaId, pageable);
        return repository.findByFormula_Id(formulaId, pageable).map(FormulaAuditEventMapper::toResponse);
    }

    /**
     * Records the creation of a formula (§6.2), noting its provenance in the detail.
     *
     * @param formula the newly created formula
     * @param detail the free-form provenance, e.g. {@code Duplicated from PRJ5234MA-1.03}
     */
    public void recordCreated(Formula formula, String detail) {
        FormulaAuditEvent event = newEvent(formula, EVENT_CREATED, currentUser());
        event.setToStatus(formula.getStatus());
        event.setDetail(detail);
        persist(event);
    }

    /**
     * Records a status transition performed by the current user (§6.2).
     *
     * @param formula the formula being transitioned
     * @param fromStatus the status being left
     * @param toStatus the status being entered
     * @param reason the justification, or {@code null} when the transition requires none
     */
    public void recordStatusChanged(Formula formula, FormulaStatus fromStatus, FormulaStatus toStatus, String reason) {
        FormulaAuditEvent event = newEvent(formula, EVENT_STATUS_CHANGED, currentUser());
        event.setFromStatus(fromStatus);
        event.setToStatus(toStatus);
        event.setReason(reason);
        persist(event);
    }

    /**
     * Records a status transition the application performed on its own initiative, attributed to {@code System} rather
     * than to the user whose action triggered it (§6.3).
     *
     * <p>
     * Used for the §4.2 auto-archive: the user activated one formula, and a different formula was archived as a
     * consequence, so attributing that second change to them would misstate who changed it.
     *
     * @param formula the formula changed automatically
     * @param fromStatus the status being left
     * @param toStatus the status being entered
     * @param detail the explanation shown in the History tab
     */
    public void recordSystemStatusChanged(Formula formula, FormulaStatus fromStatus, FormulaStatus toStatus,
            String detail) {
        FormulaAuditEvent event = newEvent(formula, EVENT_STATUS_CHANGED, FormulaAuditEvent.SYSTEM_USER);
        event.setFromStatus(fromStatus);
        event.setToStatus(toStatus);
        event.setDetail(detail);
        persist(event);
    }

    /**
     * Records the reopening of a locked composition, with its mandatory reason (§4.4, §6.2).
     *
     * @param formula the formula being unlocked
     * @param reason the mandatory justification
     */
    public void recordCompositionUnlocked(Formula formula, String reason) {
        FormulaAuditEvent event = newEvent(formula, EVENT_COMPOSITION_UNLOCKED, currentUser());
        event.setReason(reason);
        persist(event);
    }

    /**
     * Records a change to one of the eight audited attributes (§6.2).
     *
     * <p>
     * {@code attribute} must be the request field KEY (e.g. {@code industrialSiteId}), while {@code previousValue} and
     * {@code newValue} must already be display strings - the caller resolves identifiers to names before calling, so
     * the stored history reads the way it will be rendered.
     *
     * @param formula the formula being modified
     * @param attribute the changed attribute's field key
     * @param previousValue the pre-change display value
     * @param newValue the post-change display value
     * @see #recordAttributeModified(Formula, String, String, String, String) to also name the subject the change
     * applies to
     */
    public void recordAttributeModified(Formula formula, String attribute, String previousValue, String newValue) {
        recordAttributeModified(formula, attribute, previousValue, newValue, null);
    }

    /**
     * Records a change to one audited attribute, naming the <strong>subject</strong> the change applies to in the
     * entry's detail (MP-723 AC11).
     *
     * <p>
     * Needed because an attribute of a formula is not always an attribute of the formula ITSELF: MP-723 audits the
     * procedure of one phase, the instruction of one line and the renaming of one phase, and an entry that does not say
     * <em>which</em> phase or line is not a usable history. The caller resolves the subject to a display string now -
     * the phase's label, the line's raw-material commercial name, or the line's id when it holds no material - so a
     * later rename does not rewrite what the trail says happened.
     *
     * <p>
     * <strong>The subject belongs in {@code detail}, never in {@code attribute}.</strong> {@code attribute} is
     * {@code VARCHAR(100)} and holds a short fixed field key, while a phase label may be 255 characters, so composing
     * the subject into it would overflow the column; {@code detail} is {@code TEXT}, and naming a row's subject there
     * is already how a line's raw-material event records its material.
     *
     * @param formula the formula being modified
     * @param attribute the changed attribute's field key, short and fixed
     * @param previousValue the pre-change display value
     * @param newValue the post-change display value
     * @param detail the subject the change applies to, or {@code null} when the subject is the formula itself
     * @see #recordAttributeModified(Formula, String, String, String)
     */
    public void recordAttributeModified(Formula formula, String attribute, String previousValue, String newValue,
            String detail) {
        FormulaAuditEvent event = newEvent(formula, EVENT_ATTRIBUTE_MODIFIED, currentUser());
        event.setAttribute(attribute);
        event.setPreviousValue(previousValue);
        event.setNewValue(newValue);
        event.setDetail(detail);
        persist(event);
    }

    /**
     * Records that a composition line received a raw material - on an empty line, or as the new half of a swap
     * (MP-690). The detail is the material's commercial name, resolved now so a later rename does not rewrite history.
     *
     * @param formula the formula whose composition changed
     * @param commercialName the raw material's commercial name
     */
    public void recordLineMaterialAdded(Formula formula, String commercialName) {
        recordLineMaterialEvent(formula, EVENT_LINE_MATERIAL_ADDED, commercialName);
    }

    /**
     * Records that a raw material left a composition line - the line was deleted, or its material swapped (MP-690).
     *
     * @param formula the formula whose composition changed
     * @param commercialName the raw material's commercial name
     */
    public void recordLineMaterialRemoved(Formula formula, String commercialName) {
        recordLineMaterialEvent(formula, EVENT_LINE_MATERIAL_REMOVED, commercialName);
    }

    private void recordLineMaterialEvent(Formula formula, String eventTypeCode, String commercialName) {
        FormulaAuditEvent event = newEvent(formula, eventTypeCode, currentUser());
        event.setDetail(commercialName);
        persist(event);
    }

    private FormulaAuditEvent newEvent(Formula formula, String eventTypeCode, String user) {
        return FormulaAuditEvent.builder().formula(formula).eventType(resolveEventType(eventTypeCode))
                .eventDate(ZonedDateTime.now()).eventUser(user).build();
    }

    private void persist(FormulaAuditEvent event) {
        repository.save(event);
        log.debug("Recorded '{}' audit event for formula {}", event.getEventType().getCode(),
                event.getFormula().getId());
    }

    private FormulaAuditEventType resolveEventType(String code) {
        return eventTypeRepository.findByCode(code).orElseThrow(() -> {
            log.error("Formula audit event type '{}' is missing from reference data", code);
            return new ResourceNotFoundException("exception.formula.audit.event.type.not.found.by.code", code);
        });
    }

    private String currentUser() {
        return SecurityContextHelper.getCurrentUsername();
    }
}
