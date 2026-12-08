package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;

import java.util.Set;

/**
 * The Formula status rules (MP-612 §4.1/§4.2, as revised by MP-709): which status moves are permitted, which need a
 * reason, and the standard status codes the service names directly.
 *
 * <p>
 * There is no fixed transition graph. A move from {@code from} to {@code to} is permitted when all of the following
 * hold, for standard and admin-created custom statuses alike:
 *
 * <ol>
 * <li>{@code to} is active;</li>
 * <li>{@code to} is a different status from {@code from} (compared by code);</li>
 * <li>the move does not leave a locked composition for an unlocked one - that is, it is not the case that {@code from}
 * locks the composition while {@code to} does not.</li>
 * </ol>
 *
 * <p>
 * Rule 3 exists because reopening a locked composition has its own endpoint and a mandatory reason (§4.4); letting the
 * plain status endpoint do the same would bypass that reason. The lock is always read from the status row's
 * {@code locksComposition} flag and never inferred from a code, so a custom status declares its own behaviour.
 *
 * <p>
 * Example, with the standard statuses:
 *
 * <pre>
 * DEVELOPMENT      -&gt; VALIDATED_ACTIVE  ALLOWED            (unlocked -&gt; locked)
 * VALIDATED        -&gt; ARCHIVED          ALLOWED            (locked -&gt; locked)
 * VALIDATED        -&gt; DEVELOPMENT       COMPOSITION_LOCKED (locked -&gt; unlocked; use the unlock endpoint)
 * DEVELOPMENT      -&gt; DEVELOPMENT       SAME_STATUS
 * </pre>
 *
 * @since 1.0
 */
public final class FormulaWorkflow {

    /** The initial status of every new formula, whatever its creation source (§3.2), and the target of an unlock. */
    public static final String DEVELOPMENT = "DEVELOPMENT";

    /** The submission was rejected; moving into it requires a reason (§4.2). */
    public static final String SUBMISSION_REJECTED = "SUBMISSION_REJECTED";

    /** The one active formula of a Variant (§4.1); becoming it archives the Variant's previous active formula. */
    public static final String VALIDATED_ACTIVE = "VALIDATED_ACTIVE";

    /** Applied automatically to a Variant's previous active formula when another formula becomes Validated - Active. */
    public static final String ARCHIVED = "ARCHIVED";

    /** Target statuses that cannot be moved into without a justification (§4.2). */
    private static final Set<String> TRANSITIONS_REQUIRING_REASON = Set.of(SUBMISSION_REJECTED);

    /**
     * The outcome of checking a status move against the rules in the class description. Each refusal is distinct so the
     * service can tell the user what to do about it.
     */
    public enum TransitionCheck {

        /** The move is permitted. */
        ALLOWED,

        /** The target status is inactive (rule 1). */
        TARGET_INACTIVE,

        /** The target is the status the formula already holds (rule 2). */
        SAME_STATUS,

        /** The move would leave a locked composition for an unlocked one; the composition must be unlocked first. */
        COMPOSITION_LOCKED
    }

    private FormulaWorkflow() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Checks whether a formula may move from one status to another.
     *
     * @param from the formula's current status
     * @param to the requested status
     * @return {@link TransitionCheck#ALLOWED}, or the first rule the move breaks
     */
    public static TransitionCheck checkTransition(FormulaStatus from, FormulaStatus to) {
        if (!Boolean.TRUE.equals(to.getActive())) {
            return TransitionCheck.TARGET_INACTIVE;
        }
        if (to.getCode().equals(from.getCode())) {
            return TransitionCheck.SAME_STATUS;
        }
        if (locksComposition(from) && !locksComposition(to)) {
            return TransitionCheck.COMPOSITION_LOCKED;
        }
        return TransitionCheck.ALLOWED;
    }

    /**
     * Whether a transition into the given status requires a reason (§4.2).
     *
     * @param toCode the target status code
     * @return true if a reason is mandatory
     */
    public static boolean requiresReason(String toCode) {
        return TRANSITIONS_REQUIRING_REASON.contains(toCode);
    }

    private static boolean locksComposition(FormulaStatus status) {
        return Boolean.TRUE.equals(status.getLocksComposition());
    }
}
