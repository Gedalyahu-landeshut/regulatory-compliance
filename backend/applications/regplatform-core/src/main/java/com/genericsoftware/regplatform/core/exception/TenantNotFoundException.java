package com.genericsoftware.regplatform.core.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when tenant resolution fails in multi-tenant mode.
 *
 * <p>
 * This exception is thrown in the following scenarios:
 * <ul>
 * <li>Missing required tenant_id claim in JWT token</li>
 * <li>Tenant ID from JWT is not configured in application datasources</li>
 * <li>Invalid authentication type (not CustomJwtAuthenticationToken)</li>
 * <li>Tenant context not set when attempting database routing</li>
 * </ul>
 *
 * <p>
 * Results in HTTP 400 Bad Request response with localized error message.
 *
 * @since 2.0
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class TenantNotFoundException extends BaseException {

    /**
     * Constructs a new TenantNotFoundException with message key and parameters.
     *
     * @param messageKey the i18n message key for error resolution
     * @param parameters optional parameters to format into the error message
     */
    public TenantNotFoundException(String messageKey, Object... parameters) {
        super(messageKey, parameters);
    }

    /**
     * Constructs a new TenantNotFoundException with message key, cause, and parameters.
     *
     * @param messageKey the i18n message key for error resolution
     * @param cause the underlying exception that caused this failure
     * @param parameters optional parameters to format into the error message
     */
    public TenantNotFoundException(String messageKey, Throwable cause, Object... parameters) {
        super(messageKey, cause, parameters);
    }
}
