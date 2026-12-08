package com.genericsoftware.regplatform.core.exception;

import java.util.Map;

/**
 * Exception thrown when a requested resource cannot be found.
 *
 * <p>
 * Typically mapped to HTTP 404 Not Found responses. Used when querying by ID, code, or other unique identifiers.
 *
 * <p>
 * Example:
 *
 * <pre>
 * throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
 * throw new ResourceNotFoundException("exception.property.assignment.not.found", rawMaterialId, propertyDefId);
 * </pre>
 *
 * @see BaseException
 * @since 1.0
 */
public class ResourceNotFoundException extends BaseException {

    /**
     * Constructs a ResourceNotFoundException with message key and parameters.
     *
     * @param messageKey the i18n message key (e.g., "exception.substance.not.found.by.id")
     * @param parameters values to format into the message {0}, {1}, etc.
     */
    public ResourceNotFoundException(String messageKey, Object... parameters) {
        super(messageKey, parameters);
    }

    /**
     * Constructs a ResourceNotFoundException with message key, cause, and parameters.
     *
     * @param messageKey the i18n message key
     * @param cause the root cause exception
     * @param parameters values to format into the message
     */
    public ResourceNotFoundException(String messageKey, Throwable cause, Object... parameters) {
        super(messageKey, cause, parameters);
    }

    /**
     * Backwards-compatible constructor for legacy code using ErrorCode. Converts to new messageKey-based architecture.
     *
     * @param parameters the parameters (converted to varargs)
     */
    @Deprecated
    public ResourceNotFoundException(Map<String, Object> parameters) {
        super("exception.resource.not.found", parameters.values().toArray());
    }

    /**
     * Backwards-compatible constructor for legacy code.
     *
     * @param message the message (used as messageKey)
     */
    @Deprecated
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
