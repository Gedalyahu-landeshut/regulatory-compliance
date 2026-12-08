package com.genericsoftware.regplatform.core.domain.rawmaterial.composition;

/**
 * Enumeration of possible status values for raw material compositions.
 *
 * <p>
 * Represents the lifecycle state of a composition version:
 * <ul>
 * <li><strong>DRAFT</strong>: Version is being edited, not yet active</li>
 * <li><strong>ACTIVE</strong>: Current active version in use</li>
 * <li><strong>SUPERSEDED</strong>: Archived version, replaced by newer version</li>
 * </ul>
 *
 * @since 1.0
 */
public enum CompositionStatus {
    /**
     * Version is being edited and not yet active.
     */
    DRAFT,

    /**
     * Current active version of the composition.
     */
    ACTIVE,

    /**
     * Archived version, replaced by a newer composition version.
     */
    SUPERSEDED
}
