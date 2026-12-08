package com.genericsoftware.regplatform.core.mapper.formula;

import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import com.genericsoftware.regplatform.core.domain.warning.RawMaterialWarning;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningAlertLabelResponse;
import com.genericsoftware.regplatform.core.dto.formula.ScreeningWarningResponse;

import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Static utility mapper for a formula's Screening tab (MP-727): alert labels and raw-material warnings to the records
 * the tab renders.
 *
 * <p>
 * It reads only the warning's own columns, its raw material's id and its alert label, which
 * {@code RawMaterialWarningRepository#findWithAlertLabelByRawMaterialIdIn} fetch-joins, so mapping never triggers a
 * lazy load.
 *
 * @since 1.0
 */
public final class FormulaScreeningMapper {

    /** Notes served for a warning whose notes are not stored. */
    private static final String NO_NOTES = "";

    private FormulaScreeningMapper() {
    }

    /**
     * Maps one alert label to a Screening column.
     *
     * @param label the alert label
     * @return its id and name
     */
    public static ScreeningAlertLabelResponse toAlertLabelResponse(AlertLabel label) {
        return new ScreeningAlertLabelResponse(label.getId(), label.getName());
    }

    /**
     * Maps alert labels to Screening columns, keeping their order.
     *
     * @param labels the alert labels, in column order
     * @return the columns, in the same order
     */
    public static List<ScreeningAlertLabelResponse> toAlertLabelResponseList(List<AlertLabel> labels) {
        return labels.stream().map(FormulaScreeningMapper::toAlertLabelResponse).toList();
    }

    /**
     * Maps one warning to a Screening cell.
     *
     * <p>
     * {@code notes} is {@code ""} when none are stored, and {@code lastUpdatedAt} is the modification date, or the
     * creation date when the warning was never modified.
     *
     * @param warning the warning, alert label initialised
     * @return the cell
     */
    public static ScreeningWarningResponse toWarningResponse(RawMaterialWarning warning) {
        return new ScreeningWarningResponse(warning.getAlertLabel().getId(), warning.getPictogram(),
                warning.getNotes() == null ? NO_NOTES : warning.getNotes(), lastUpdatedAt(warning));
    }

    /**
     * Groups warnings by raw material, each group in the order of {@code labels}.
     *
     * <p>
     * A warning whose alert label is not in {@code labels} is left out, so every cell served refers to a column that is
     * served beside it.
     *
     * @param warnings the warnings of the screened raw materials, alert label initialised
     * @param labels the columns, in display order
     * @return each raw material's cells, keyed by raw material id; a raw material with no cell is absent
     */
    public static Map<UUID, List<ScreeningWarningResponse>> toWarningsByRawMaterial(List<RawMaterialWarning> warnings,
            List<AlertLabel> labels) {
        Map<UUID, Integer> columnByLabelId = new HashMap<>();
        labels.forEach(label -> columnByLabelId.put(label.getId(), columnByLabelId.size()));
        return warnings.stream().filter(warning -> columnByLabelId.containsKey(warning.getAlertLabel().getId()))
                .sorted(Comparator.comparing(warning -> columnByLabelId.get(warning.getAlertLabel().getId())))
                .collect(Collectors.groupingBy(warning -> warning.getRawMaterial().getId(),
                        Collectors.mapping(FormulaScreeningMapper::toWarningResponse, Collectors.toList())));
    }

    private static ZonedDateTime lastUpdatedAt(RawMaterialWarning warning) {
        return warning.getModifiedDate() != null ? warning.getModifiedDate() : warning.getCreatedDate();
    }
}
