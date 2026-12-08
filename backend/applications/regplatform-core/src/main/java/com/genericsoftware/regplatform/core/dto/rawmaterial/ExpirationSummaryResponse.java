package com.genericsoftware.regplatform.core.dto.rawmaterial;

/**
 * Response DTO for document expiration summary.
 *
 * @param totalDocuments total number of documents
 * @param expiredCount number of expired documents
 * @param expiringSoonCount number of documents expiring soon
 * @param activeCount number of active documents
 * @param thresholdDays the threshold in days for "expiring soon"
 * @since 1.0
 */
public record ExpirationSummaryResponse(long totalDocuments, long expiredCount, long expiringSoonCount,
        long activeCount, int thresholdDays) {
}
