package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

/**
 * Unit tests for DocumentStatusCalculatorService.
 *
 * <p>
 * Tests status calculation logic for all document status scenarios: - ACTIVE: No expiration date or far in the future -
 * EXPIRING_SOON: Within warning threshold - EXPIRED: Before today
 * </p>
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DocumentStatusCalculatorService")
class DocumentStatusCalculatorServiceTest {

    private DocumentStatusCalculatorService service;

    @BeforeEach
    void setUp() {
        service = new DocumentStatusCalculatorService();
        // Set default value for expirationWarningDays (normally set by @Value)
        ReflectionTestUtils.setField(service, "expirationWarningDays", 30);
    }

    @Test
    @DisplayName("calculateStatus returns ACTIVE when expirationDate is null")
    void calculateStatus_returnsActive_whenNullDate() {
        DocumentStatus status = service.calculateStatus(null);

        assertThat(status).isEqualTo(DocumentStatus.ACTIVE);
    }

    @Test
    @DisplayName("calculateStatus returns EXPIRED when expirationDate is far in the past")
    void calculateStatus_returnsExpired_whenDateFarInPast() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);

            LocalDate farPastDate = fixedToday.minusYears(1);
            DocumentStatus status = service.calculateStatus(farPastDate);
            assertThat(status).isEqualTo(DocumentStatus.EXPIRED);
        }
    }

    @Test
    @DisplayName("calculateStatus returns EXPIRING_SOON when expirationDate is within warning threshold")
    void calculateStatus_returnsExpiringSoon_whenDateWithinThreshold() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 30);

            LocalDate soonDate = fixedToday.plusDays(15); // 15 days from now (within 30 days)
            DocumentStatus status = service.calculateStatus(soonDate);
            assertThat(status).isEqualTo(DocumentStatus.EXPIRING_SOON);
        }
    }

    @Test
    @DisplayName("calculateStatus returns EXPIRING_SOON when expirationDate equals warning threshold")
    void calculateStatus_returnsExpiringSoon_whenDateEqualsThreshold() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 30);

            LocalDate exactThreshold = fixedToday.plusDays(30); // Exactly 30 days from now
            DocumentStatus status = service.calculateStatus(exactThreshold);
            assertThat(status).isEqualTo(DocumentStatus.EXPIRING_SOON);
        }
    }

    @Test
    @DisplayName("calculateStatus returns ACTIVE when expirationDate is beyond warning threshold")
    void calculateStatus_returnsActive_whenDateBeyondThreshold() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 30);

            LocalDate farFutureDate = fixedToday.plusDays(60); // 60 days from now (beyond 30 days)
            DocumentStatus status = service.calculateStatus(farFutureDate);
            assertThat(status).isEqualTo(DocumentStatus.ACTIVE);
        }
    }

    @Test
    @DisplayName("calculateStatus respects custom expiration warning days configuration")
    void calculateStatus_respectsCustomWarningDays() {
        LocalDate fixedToday = LocalDate.of(2025, 1, 1);
        try (var mockedStatic = mockStatic(DateTimeUtils.class)) {
            mockedStatic.when(DateTimeUtils::today).thenReturn(fixedToday);
            ReflectionTestUtils.setField(service, "expirationWarningDays", 7);

            LocalDate withinCustomThreshold = fixedToday.plusDays(5); // 5 days from now (within 7 days)
            DocumentStatus status = service.calculateStatus(withinCustomThreshold);
            assertThat(status).isEqualTo(DocumentStatus.EXPIRING_SOON);
        }
    }

    @Test
    @DisplayName("getExpirationWarningDays returns configured value")
    void getExpirationWarningDays_returnsConfiguredValue() {
        ReflectionTestUtils.setField(service, "expirationWarningDays", 45);

        int days = service.getExpirationWarningDays();

        assertThat(days).isEqualTo(45);
    }

}
