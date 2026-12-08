package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;

/**
 * In-memory model of one formula's composition - ordered phases, each holding its ordered lines - used by
 * {@link FormulaCompositionService} to apply a write without issuing a query per line (MP-690).
 *
 * <p>
 * The service loads the phases and the lines once, mutates this model, then calls {@link #renumber()}, which writes
 * {@code 0..n-1} positions back onto the managed entities; Hibernate's dirty checking flushes only what changed. Phases
 * never interleave by construction, since a line lives in exactly one phase bucket.
 *
 * <p>
 * Not a Spring bean and not thread-safe: one instance per request.
 *
 * @since 1.0
 */
final class FormulaCompositionLayout {

    private final List<PhaseBucket> buckets;

    private FormulaCompositionLayout(List<PhaseBucket> buckets) {
        this.buckets = buckets;
    }

    /**
     * Builds the model from a formula's phases and lines.
     *
     * @param phases every phase of the formula, in any order
     * @param lines every line of the formula, in display order
     * @return the model, phases ordered by {@code sortOrder}
     */
    static FormulaCompositionLayout of(List<FormulaPhase> phases, List<FormulaPhaseLine> lines) {
        List<PhaseBucket> buckets = phases.stream().sorted(Comparator.comparing(FormulaPhase::getSortOrder))
                .map(PhaseBucket::new).collect(Collectors.toCollection(ArrayList::new));
        Map<UUID, PhaseBucket> byPhaseId =
                buckets.stream().collect(Collectors.toMap(bucket -> bucket.phase.getId(), Function.identity()));
        lines.forEach(line -> byPhaseId.get(line.getPhase().getId()).lines.add(line));
        return new FormulaCompositionLayout(buckets);
    }

    /**
     * Finds a line of this formula by id.
     *
     * @param lineId the line id
     * @return the line, empty when it is not a line of this formula
     */
    Optional<FormulaPhaseLine> findLine(UUID lineId) {
        return allLines().stream().filter(line -> line.getId().equals(lineId)).findFirst();
    }

    /**
     * Finds a phase by its exact (already trimmed) label.
     *
     * @param label the label
     * @return the phase, empty when the formula has no phase with that label
     */
    Optional<FormulaPhase> findPhase(String label) {
        return buckets.stream().map(bucket -> bucket.phase).filter(phase -> phase.getLabel().equals(label)).findFirst();
    }

    /**
     * Appends a phase at the end of the formula.
     *
     * @param phase the new phase
     */
    void appendPhase(FormulaPhase phase) {
        buckets.add(new PhaseBucket(phase));
    }

    /**
     * Whether a line other than the given one is the formula's QSP line.
     *
     * @param line the line being edited
     * @return true when another QSP line exists
     */
    boolean hasOtherQspLine(FormulaPhaseLine line) {
        return allLines().stream().anyMatch(other -> other != line && Boolean.TRUE.equals(other.getIsQsp()));
    }

    /**
     * Places a line right after {@code afterLine} in the given phase, or FIRST in that phase when {@code afterLine} is
     * {@code null}. The line is removed from wherever it was first.
     *
     * @param line the line to place
     * @param phase the target phase, which must belong to this model
     * @param afterLine a line already in that phase, or {@code null}
     */
    void placeAfter(FormulaPhaseLine line, FormulaPhase phase, FormulaPhaseLine afterLine) {
        detach(line);
        List<FormulaPhaseLine> target = bucketOf(phase).lines;
        target.add(afterLine == null ? 0 : target.indexOf(afterLine) + 1, line);
    }

    /**
     * Places a line at the END of the given phase. The line is removed from wherever it was first.
     *
     * @param line the line to place
     * @param phase the target phase, which must belong to this model
     */
    void append(FormulaPhaseLine line, FormulaPhase phase) {
        detach(line);
        bucketOf(phase).lines.add(line);
    }

    /**
     * Removes a line from the model.
     *
     * @param line the line to remove
     */
    void remove(FormulaPhaseLine line) {
        detach(line);
    }

    /**
     * Applies a client order: phases in order of first appearance, lines within a phase in list order, unlisted lines
     * after the listed ones in their current relative order. Unknown and repeated ids are ignored.
     *
     * @param orderedLineIds the wanted order
     */
    void reorder(List<UUID> orderedLineIds) {
        Map<UUID, FormulaPhaseLine> byId =
                allLines().stream().collect(Collectors.toMap(FormulaPhaseLine::getId, Function.identity()));
        Set<FormulaPhaseLine> listed = orderedLineIds.stream().map(byId::get).filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<PhaseBucket> bucketOrder = new ArrayList<>();
        listed.forEach(line -> addOnce(bucketOrder, bucketContaining(line)));
        buckets.forEach(bucket -> addOnce(bucketOrder, bucket));

        bucketOrder.forEach(bucket -> bucket.reorder(listed));
        buckets.clear();
        buckets.addAll(bucketOrder);
    }

    /**
     * Removes the phases left without a line and returns them so the caller can delete them.
     *
     * @return the emptied phases, empty when none
     */
    List<FormulaPhase> removeEmptyPhases() {
        List<FormulaPhase> emptied =
                buckets.stream().filter(bucket -> bucket.lines.isEmpty()).map(bucket -> bucket.phase).toList();
        buckets.removeIf(bucket -> bucket.lines.isEmpty());
        return emptied;
    }

    /**
     * Writes the model back onto the entities: phase positions {@code 0..n-1}, line positions {@code 0..m-1} within
     * each phase, and each line's phase and formula. Unchanged values are not rewritten, so dirty checking flushes only
     * real changes.
     */
    void renumber() {
        for (int phaseIndex = 0; phaseIndex < buckets.size(); phaseIndex++) {
            PhaseBucket bucket = buckets.get(phaseIndex);
            setIfChanged(bucket.phase.getSortOrder(), phaseIndex, bucket.phase::setSortOrder);
            for (int lineIndex = 0; lineIndex < bucket.lines.size(); lineIndex++) {
                FormulaPhaseLine line = bucket.lines.get(lineIndex);
                if (line.getPhase() != bucket.phase) {
                    line.setPhase(bucket.phase);
                }
                line.setFormulaId(bucket.phase.getFormulaId());
                setIfChanged(line.getSortOrder(), lineIndex, line::setSortOrder);
            }
        }
    }

    /**
     * Returns every line in display order: phase order, then line order.
     *
     * @return the lines
     */
    List<FormulaPhaseLine> orderedLines() {
        return allLines();
    }

    /**
     * Returns the phases in display order.
     *
     * @return the phases
     */
    List<FormulaPhase> orderedPhases() {
        return buckets.stream().map(bucket -> bucket.phase).toList();
    }

    private List<FormulaPhaseLine> allLines() {
        return buckets.stream().flatMap(bucket -> bucket.lines.stream()).toList();
    }

    private void detach(FormulaPhaseLine line) {
        buckets.forEach(bucket -> bucket.lines.remove(line));
    }

    private PhaseBucket bucketOf(FormulaPhase phase) {
        return buckets.stream().filter(bucket -> bucket.phase == phase).findFirst()
                .orElseThrow(() -> new IllegalStateException("Phase is not part of this composition"));
    }

    private PhaseBucket bucketContaining(FormulaPhaseLine line) {
        return buckets.stream().filter(bucket -> bucket.lines.contains(line)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Line is not part of this composition"));
    }

    private static void addOnce(List<PhaseBucket> order, PhaseBucket bucket) {
        if (!order.contains(bucket)) {
            order.add(bucket);
        }
    }

    private static void setIfChanged(Integer current, int wanted, IntConsumer setter) {
        if (current == null || current != wanted) {
            setter.accept(wanted);
        }
    }

    /** One phase and its ordered lines. Identity-compared on purpose. */
    private static final class PhaseBucket {

        private final FormulaPhase phase;
        private final List<FormulaPhaseLine> lines = new ArrayList<>();

        private PhaseBucket(FormulaPhase phase) {
            this.phase = phase;
        }

        private void reorder(Set<FormulaPhaseLine> listed) {
            List<FormulaPhaseLine> reordered = new ArrayList<>(listed.stream().filter(lines::contains).toList());
            lines.stream().filter(line -> !listed.contains(line)).forEach(reordered::add);
            lines.clear();
            lines.addAll(reordered);
        }
    }
}
