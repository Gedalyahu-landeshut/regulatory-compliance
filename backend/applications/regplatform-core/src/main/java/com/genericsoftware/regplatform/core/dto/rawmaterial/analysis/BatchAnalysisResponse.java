package com.genericsoftware.regplatform.core.dto.rawmaterial.analysis;

import com.genericsoftware.regplatform.core.domain.rawmaterial.BatchAnalysisVerdict;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for one dated analysis event on a batch (MP-689).
 *
 * <p>
 * Three fields carry a nullability the client must handle, each for a stated reason:
 * <ul>
 * <li><strong>{@code specVersionId} is nullable.</strong> The foreign key is {@code ON DELETE SET NULL}, so deleting a
 * raw material or a specification version leaves the analysis intact with its pin cleared. Such an analysis is
 * read-only — the client should offer <em>Cancel</em> but not <em>Edit</em>, and the server refuses the update with a
 * 409 regardless. {@code specVersionNumber} stays non-null and is what the UI renders.</li>
 * <li><strong>{@code typeLabel} accompanies {@code type}.</strong> {@code batch_analysis_type} is admin-managed, so a
 * customer-created third type must render its server-projected label rather than being looked up in a two-key map and
 * coming out blank. Same shape as {@code BatchResponse.statusLabel}.</li>
 * <li><strong>{@code createdBy} / {@code modifiedBy} are nullable.</strong> The auditing listener deliberately leaves
 * them null for system operations.</li>
 * </ul>
 *
 * <p>
 * {@code rows} is ordered {@code specified DESC, analysisDefinitionName} — a child collection has no inherent order,
 * and this keeps specified parameters above hand-added ones, which is the only grouping the design conveys.
 *
 * @since 4.5
 */
public record BatchAnalysisResponse(UUID id, UUID batchId, LocalDate analysisDate, String performedBy, String type,
        String typeLabel, UUID specVersionId, Integer specVersionNumber, BatchAnalysisVerdict verdict,
        Boolean cancelled, String cancellationReason, List<BatchAnalysisRowResponse> rows, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
