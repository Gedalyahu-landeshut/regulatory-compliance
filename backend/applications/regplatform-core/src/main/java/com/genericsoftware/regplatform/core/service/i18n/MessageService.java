package com.genericsoftware.regplatform.core.service.i18n;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Service for accessing internationalized messages from message properties files.
 *
 * <p>
 * Provides a centralized way to access i18n messages with automatic locale resolution based on the current request
 * context (via Accept-Language header or explicit locale). Uses Spring's MessageSource to resolve messages from
 * messages_*.properties files.
 *
 * <p>
 * Example usage:
 * 
 * <pre>
 * String message = messageService.getMessage("exception.substance.not.found.by.id", substanceId);
 * String frenchMessage = messageService.getMessage("validation.country.code.required", Locale.FRENCH);
 * </pre>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageSource messageSource;

    /**
     * Gets an internationalized message for the current locale.
     *
     * <p>
     * Uses the current request locale from LocaleContextHolder. Resolves message from messages.properties (English) or
     * messages_fr.properties (French) etc.
     *
     * @param key the message key (e.g., "exception.substance.not.found.by.id")
     * @param args optional message arguments for parameter substitution
     * @return the resolved message text in the current locale, or the key if message not found
     */
    public String getMessage(String key, Object... args) {
        Locale currentLocale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, args, key, currentLocale);
    }

    /**
     * Gets an internationalized message for a specific locale.
     *
     * <p>
     * Explicitly specifies the locale to use for message resolution. Useful for scenarios where you need a message in a
     * non-current locale.
     *
     * @param key the message key
     * @param locale the locale to use for resolution
     * @param args optional message arguments for parameter substitution
     * @return the resolved message text in the specified locale, or the key if message not found
     */
    public String getMessage(String key, Locale locale, Object... args) {
        return messageSource.getMessage(key, args, key, locale);
    }

    /**
     * Gets an internationalized error message for the current locale.
     *
     * <p>
     * Specifically for error response messages. Resolves from messages.properties files.
     *
     * @param key the error message key (e.g., "error.detail.validation.failed")
     * @param args optional arguments for parameter substitution
     * @return the resolved error message text, or the key if message not found
     */
    public String getErrorMessage(String key, Object... args) {
        return getMessage(key, args);
    }
}
