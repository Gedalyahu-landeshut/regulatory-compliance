package com.genericsoftware.regplatform.core.exception;

import com.genericsoftware.regplatform.core.dto.error.ValidationError;
import com.genericsoftware.regplatform.core.service.i18n.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for all REST endpoints.
 *
 * <p>
 * Handles all exceptions and converts them to RFC 7807 ProblemDetail responses with i18n support. Message keys from
 * exceptions are resolved using MessageService based on Accept-Language header.
 *
 * @since 1.0
 */
@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String TRACE_ID_KEY = "traceId";
    private static final String TIMESTAMP_KEY = "timestamp";
    private static final String PATH_KEY = "path";
    private static final String MESSAGE_KEY = "messageKey";
    private static final String VALIDATION_ERROR_TYPE = "https://api.example.invalid/problems/validation-error";

    private final MessageService messageService;

    @ExceptionHandler(DuplicateSubstanceRestrictionException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateSubstanceRestrictionException(
            DuplicateSubstanceRestrictionException ex, HttpServletRequest request) {
        log.info("Duplicate substance restriction detected: {}", ex.getMessageKey());

        // Resolve message key to localized message
        String localizedMessage = messageService.getMessage(ex.getMessageKey(), ex.getParameters());

        // Create response with 409 CONFLICT status
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.CONFLICT, localizedMessage, request);

        // Add duplicate restriction details
        if (ex.hasDuplicateRestrictions()) {
            problemDetail.setProperty("duplicateRestrictions", ex.getDuplicateRestrictions());
            problemDetail.setProperty("duplicateCount", ex.getDuplicateCount());
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }

    /**
     * Handles every application exception carrying a message key.
     *
     * <p>
     * The response carries the exception's own {@code messageKey} as a ProblemDetail property, beside the localized
     * {@code title} and {@code detail}. That is the only machine-readable, <strong>locale-independent</strong>
     * discriminator a client has: the status and the title are shared by every refusal of the same kind (every
     * {@code CONFLICT} resolves the same title), so without it a client wanting to place one refusal on a form field
     * and toast another would have to string-match a localized {@code detail} — which breaks the moment the caller
     * sends a different {@code Accept-Language}. Exposing the key rather than minting a per-refusal {@code type} URI
     * keeps it generic: every message-keyed refusal in the application gains the discriminator, and no new error type
     * or response envelope is introduced.
     *
     * <p>
     * <strong>A {@link ResourceNotFoundException} is logged without its stack trace</strong>, unlike every other
     * {@link BaseException}. Some reads answer "this resource does not exist yet" as their normal result — a raw
     * material that belongs to no Multisourcing group, for instance, which the client converts straight to {@code null}
     * — so attaching the throwable writes a full trace per page view, inflating the logs and burying the failures that
     * genuinely need one. The message key and the exception's own message still identify it precisely. Every other kind
     * of refusal keeps its trace.
     *
     * @param ex the application exception
     * @param request the current request, for the instance URI and the path
     * @return the RFC 7807 ProblemDetail, at the status the exception's type maps to
     */
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ProblemDetail> handleBaseException(BaseException ex, HttpServletRequest request) {
        if (ex instanceof ResourceNotFoundException) {
            log.info("Application exception: {} - {}", ex.getMessageKey(), ex.getMessage());
        } else {
            log.info("Application exception: {}", ex.getMessageKey(), ex);
        }

        // Resolve message key to localized message
        String localizedMessage = messageService.getMessage(ex.getMessageKey(), ex.getParameters());

        // Determine HTTP status
        HttpStatus status = determineStatusForException(ex);

        // Create response
        ProblemDetail problemDetail = createProblemDetail(status, localizedMessage, request);
        problemDetail.setProperty(MESSAGE_KEY, ex.getMessageKey());
        return ResponseEntity.status(status).body(problemDetail);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolationException(ConstraintViolationException ex,
            HttpServletRequest request) {
        log.info("Constraint violation: {}", ex.getMessage());

        Map<String, List<String>> validationErrors = ex.getConstraintViolations().stream()
                .collect(Collectors.groupingBy(violation -> violation.getPropertyPath().toString(),
                        Collectors.mapping(ConstraintViolation::getMessage, Collectors.toList())));

        String detailMessage = messageService.getMessage("error.detail.constraint.violation");
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.BAD_REQUEST, detailMessage, request);
        problemDetail.setProperty("validationErrors", validationErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handles @Valid validation errors from request body DTOs.
     *
     * <p>
     * Overrides ResponseEntityExceptionHandler to properly resolve i18n validation messages and return RFC 9457
     * compliant ProblemDetail with field-level errors using JSON Pointer (RFC 6901) format.
     *
     * <p>
     * Response format follows RFC 9457 with "errors" array containing objects with "detail" and "pointer" fields.
     *
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9457.html">RFC 9457 - Problem Details for HTTP APIs</a>
     * @see <a href="https://www.rfc-editor.org/rfc/rfc6901.html">RFC 6901 - JSON Pointer</a>
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            org.springframework.http.HttpHeaders headers, org.springframework.http.HttpStatusCode status,
            WebRequest request) {
        log.info("Validation failed for request body: {}", ex.getBindingResult().getTarget());

        // Extract field errors and convert to RFC 9457 format with JSON Pointer
        List<ValidationError> errors = new ArrayList<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String localizedMessage = messageService.getMessage(error.getDefaultMessage());
            String pointer = "#/" + error.getField(); // RFC 6901 JSON Pointer format
            errors.add(new ValidationError(localizedMessage, pointer));
        });

        // Create ProblemDetail with RFC 9457 compliant structure
        String detailMessage = messageService.getMessage("error.detail.validation.failed");
        HttpServletRequest httpRequest =
                ((org.springframework.web.context.request.ServletWebRequest) request).getRequest();
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.BAD_REQUEST, detailMessage, httpRequest);

        // Override type with validation-specific URI
        problemDetail.setType(URI.create(VALIDATION_ERROR_TYPE));

        // Add errors array (RFC 9457 standard field)
        problemDetail.setProperty("errors", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.info("Method argument type mismatch: {}", ex.getMessage());

        String requiredType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        String detailMessage = messageService.getMessage("error.detail.method.argument.type.mismatch", ex.getValue(),
                ex.getName(), requiredType);

        ProblemDetail problemDetail = createProblemDetail(HttpStatus.BAD_REQUEST, detailMessage, request);
        problemDetail.setProperty("parameter", ex.getName());
        problemDetail.setProperty("providedValue", ex.getValue());
        problemDetail.setProperty("requiredType", requiredType);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthenticationException(AuthenticationException ex,
            HttpServletRequest request) {
        log.info("Authentication failed: {}", ex.getMessage());

        String detailMessage = messageService.getMessage("error.detail.authentication.failed");
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.UNAUTHORIZED, detailMessage, request);

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetail);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDeniedException(AccessDeniedException ex,
            HttpServletRequest request) {
        log.info("Access denied: {}", ex.getMessage());

        String detailMessage = messageService.getMessage("error.detail.access.denied");
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.FORBIDDEN, detailMessage, request);

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problemDetail);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgumentException(IllegalArgumentException ex,
            HttpServletRequest request) {
        log.info("Illegal argument: {}", ex.getMessage());

        String detailMessage = messageService.getMessage("error.detail.validation.failed");
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.BAD_REQUEST, detailMessage, request);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ProblemDetail> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {
        log.error("Runtime error occurred: {}", ex.getMessage(), ex);

        String detailMessage = messageService.getMessage("error.detail.unexpected.error");
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, detailMessage, request);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred", ex);

        String detailMessage = messageService.getMessage("error.detail.unexpected.error");
        ProblemDetail problemDetail = createProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, detailMessage, request);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }

    /**
     * Creates a ProblemDetail with standard fields and i18n support. Resolves title from MessageService based on HTTP
     * status code.
     */
    private ProblemDetail createProblemDetail(HttpStatus status, String detail, HttpServletRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);

        // Resolve localized title from MessageService based on HTTP status
        String titleKey = getTitleKeyForStatus(status);
        String localizedTitle = messageService.getMessage(titleKey);
        problemDetail.setTitle(localizedTitle);

        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty(TIMESTAMP_KEY, Instant.now().toString());
        problemDetail.setProperty(PATH_KEY, request.getRequestURI());

        // Add trace ID if available
        String traceId = MDC.get(TRACE_ID_KEY);
        if (traceId != null) {
            problemDetail.setProperty(TRACE_ID_KEY, traceId);
        }

        return problemDetail;
    }

    /**
     * Determines HTTP status based on exception type.
     */
    private HttpStatus determineStatusForException(BaseException ex) {
        if (ex instanceof ResourceNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (ex instanceof DuplicateResourceException) {
            return HttpStatus.CONFLICT;
        }
        if (ex instanceof ResourceInUseException) {
            return HttpStatus.CONFLICT;
        }
        if (ex instanceof BusinessRuleException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (ex instanceof ValidationException) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /**
     * Maps HTTP status code to i18n message key for the title.
     */
    private String getTitleKeyForStatus(HttpStatus status) {
        return switch (status) {
            case BAD_REQUEST -> "error.title.validation.failed";
            case UNAUTHORIZED -> "error.title.authentication.failed";
            case FORBIDDEN -> "error.title.authorization.failed";
            case NOT_FOUND -> "error.title.resource.not.found";
            case CONFLICT -> "error.title.duplicate.resource";
            case INTERNAL_SERVER_ERROR -> "error.title.internal.server.error";
            default -> "error.title.internal.server.error";
        };
    }
}
