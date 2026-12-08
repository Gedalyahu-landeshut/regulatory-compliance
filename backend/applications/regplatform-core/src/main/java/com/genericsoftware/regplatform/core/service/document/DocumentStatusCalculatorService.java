package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Service for calculating document status based on expiration dates.
 *
 * <p>
 * This service provides centralized logic for determining document status (ACTIVE, EXPIRED, EXPIRING_SOON, MISSING)
 * based on the expiration date. The expiration warning threshold is configurable via the
 * <code>app.document.expiration-warning-days</code> property.
 * </p>
 *
 * <p>
 * Status Calculation Rules:
 * </p>
 * <ul>
 * <li>No expiration date → ACTIVE (valid indefinitely)</li>
 * <li>Expiration date before today → EXPIRED</li>
 * <li>Expiration date within warning threshold → EXPIRING_SOON</li>
 * <li>Expiration date beyond threshold → ACTIVE</li>
 * </ul>
 *
 * @since 1.0
 */
@Service
@Slf4j
public class DocumentStatusCalculatorService {

    @Value("${app.document.expiration-warning-days:30}")
    private int expirationWarningDays;

    /**
     * Calculates the document status based on its expiration date.
     *
     * @param expirationDate the expiration date of the document (can be null for indefinite documents)
     * @return the calculated DocumentStatus
     */
    public DocumentStatus calculateStatus(LocalDate expirationDate) {
        if (expirationDate == null) {
            return DocumentStatus.ACTIVE;
        }

        LocalDate today = DateTimeUtils.today();
        LocalDate warningThreshold = today.plusDays(expirationWarningDays);

        if (expirationDate.isBefore(today)) {
            return DocumentStatus.EXPIRED;
        } else if (expirationDate.isBefore(warningThreshold) || expirationDate.isEqual(warningThreshold)) {
            return DocumentStatus.EXPIRING_SOON;
        } else {
            return DocumentStatus.ACTIVE;
        }
    }

    /**
     * Gets the configured expiration warning threshold in days.
     *
     * @return number of days before expiration to mark as EXPIRING_SOON
     */
    public int getExpirationWarningDays() {
        return expirationWarningDays;
    }
}
