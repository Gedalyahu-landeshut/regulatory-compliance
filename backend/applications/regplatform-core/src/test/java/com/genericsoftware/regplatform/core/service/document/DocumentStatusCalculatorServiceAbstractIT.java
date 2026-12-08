package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

/**
 * Abstract base class for DocumentStatusCalculatorService integration tests.
 *
 * <p>
 * Contains all test logic for status calculation. Concrete implementations (H2 and PostgreSQL) extend this class and
 * provide only database-specific annotations.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("DocumentStatusCalculatorService Integration Tests")
abstract class DocumentStatusCalculatorServiceAbstractIT {

    @Autowired
    protected DocumentStatusCalculatorService service;

    @Test
    @DisplayName("calculateStatus correctly identifies active documents beyond warning threshold")
    void calculateStatus_identifiesActive_whenBeyondThreshold() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 30);

            LocalDate futureDate = fixedToday.plusDays(45);
            DocumentStatus status = service.calculateStatus(futureDate);

            assertThat(status).isEqualTo(DocumentStatus.ACTIVE);
        }
    }

    @Test
    @DisplayName("calculateStatus correctly identifies expiring soon documents within threshold")
    void calculateStatus_identifiesExpiringSoon_withinThreshold() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 30);

            LocalDate soonDate = fixedToday.plusDays(15);
            DocumentStatus status = service.calculateStatus(soonDate);

            assertThat(status).isEqualTo(DocumentStatus.EXPIRING_SOON);
        }
    }

    @Test
    @DisplayName("calculateStatus correctly identifies expired documents")
    void calculateStatus_identifiesExpired_whenPastDate() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);

            LocalDate pastDate = fixedToday.minusDays(10);
            DocumentStatus status = service.calculateStatus(pastDate);

            assertThat(status).isEqualTo(DocumentStatus.EXPIRED);
        }
    }

    @Test
    @DisplayName("calculateStatus correctly identifies active documents with null expiration")
    void calculateStatus_identifiesActive_withNullExpiration() {
        DocumentStatus status = service.calculateStatus(null);

        assertThat(status).isEqualTo(DocumentStatus.ACTIVE);
    }

    @Test
    @DisplayName("getExpirationWarningDays returns configured default value")
    void getExpirationWarningDays_returnsDefaultValue() {
        int days = service.getExpirationWarningDays();

        assertThat(days).isEqualTo(30);
    }

    @Test
    @DisplayName("calculateStatus respects custom warning threshold configuration")
    void calculateStatus_respectsCustomThreshold() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 7);

            LocalDate withinCustomThreshold = fixedToday.plusDays(5);
            DocumentStatus statusWithin = service.calculateStatus(withinCustomThreshold);

            LocalDate beyondCustomThreshold = fixedToday.plusDays(15);
            DocumentStatus statusBeyond = service.calculateStatus(beyondCustomThreshold);

            assertThat(statusWithin).isEqualTo(DocumentStatus.EXPIRING_SOON);
            assertThat(statusBeyond).isEqualTo(DocumentStatus.ACTIVE);
        }
    }

    @Test
    @DisplayName("calculateStatus handles boundary date at start of warning threshold")
    void calculateStatus_handlesBoundaryAtThresholdStart() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 30);

            LocalDate exactThreshold = fixedToday.plusDays(30);
            DocumentStatus status = service.calculateStatus(exactThreshold);

            assertThat(status).isEqualTo(DocumentStatus.EXPIRING_SOON);
        }
    }

    @Test
    @DisplayName("calculateStatus handles boundary date just beyond warning threshold")
    void calculateStatus_handlesBoundaryJustBeyondThreshold() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 30);

            LocalDate justBeyond = fixedToday.plusDays(31);
            DocumentStatus status = service.calculateStatus(justBeyond);

            assertThat(status).isEqualTo(DocumentStatus.ACTIVE);
        }
    }
}
