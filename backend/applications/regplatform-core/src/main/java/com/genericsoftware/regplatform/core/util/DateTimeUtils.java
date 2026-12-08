package com.genericsoftware.regplatform.core.util;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Static utility for date and time operations.
 *
 * <p>
 * This utility class centralizes all date/time now() calls, allowing tests to mock current date/time using Mockito's
 * MockedStatic without reflection. This ensures consistent behavior across all date-dependent operations.
 * </p>
 *
 * <p>
 * Usage in production code:
 * </p>
 *
 * <pre>
 * {@code
 * public void processDocument() {
 *     LocalDate today = DateTimeUtils.today();
 *     ZonedDateTime now = DateTimeUtils.nowUtc();
 *     // Use for date calculations
 * }
 * }
 * </pre>
 *
 * <p>
 * Usage in tests with Mockito:
 * </p>
 *
 * <pre>
 * {@code
 * try (MockedStatic<DateTimeUtils> mockedStatic = mockStatic(DateTimeUtils.class)) {
 *     mockedStatic.when(DateTimeUtils::today).thenReturn(LocalDate.of(2025, 1, 1));
 *     mockedStatic.when(DateTimeUtils::nowUtc).thenReturn(ZonedDateTime.of(2025, 1, 1, 10, 0, 0, 0, ZoneId.of("UTC")));
 *     // Test code here will see the fixed date/time
 * }
 * }
 * </pre>
 *
 * @since 1.0
 */
public final class DateTimeUtils {

    private DateTimeUtils() {
        // Prevent instantiation
    }

    /**
     * Gets the current date.
     *
     * @return the current date
     */
    public static LocalDate today() {
        return LocalDate.now();
    }

    /**
     * Gets the current date-time in UTC timezone.
     *
     * @return the current date-time in UTC
     */
    public static ZonedDateTime nowUtc() {
        return ZonedDateTime.now(ZoneId.of("UTC"));
    }
}
