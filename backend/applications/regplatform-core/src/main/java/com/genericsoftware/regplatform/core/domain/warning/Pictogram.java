package com.genericsoftware.regplatform.core.domain.warning;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enum representing pictogram/visual indicators for warning alerts.
 *
 * <p>
 * Each pictogram provides a visual representation of the alert status:
 * <ul>
 * <li>{@link #GREEN} - Positive or safe indicator</li>
 * <li>{@link #RED} - Alert or critical warning</li>
 * <li>{@link #QUESTION} - Unknown or uncertain status</li>
 * <li>{@link #NA} - Not applicable or not available</li>
 * </ul>
 *
 * @since 1.0
 */
@Getter
@RequiredArgsConstructor
public enum Pictogram {
    GREEN("Green Smiley", "Positive indicator"),
    RED("Red Exclamation Mark", "Alert indicator"),
    QUESTION("Question Mark", "Unknown status"),
    NA("N/A", "Not applicable or not available");

    private final String label;
    private final String description;
}
