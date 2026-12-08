package com.genericsoftware.regplatform.core.dto.rawmaterial.analysis;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for releasing a batch despite a non-conformity (MP-689 AC8), {@code PATCH
 * /v1/batches/{batchId}/concession}.
 *
 * <p>
 * The reason is mandatory and must be non-blank: a release under concession is a documented QC decision, so the
 * justification is persisted on the batch rather than left in free-text notes. Concession is an attribute of the batch,
 * not a fifth status — {@code batch_status} gains no row and the status filter's options are unchanged.
 *
 * <p>
 * The endpoint performs the release itself: it moves the batch to {@code RELEASED} in the same transaction that sets
 * the flag, because "released under concession while still in quarantine" is not a state the feature has any meaning
 * for.
 *
 * @param reason why the batch was released despite the non-conformity; required, stored trimmed
 * @since 4.5
 */
public record ReleaseUnderConcessionRequest(
        @NotBlank(message = "{validation.batch.concession.reason.required}") String reason) {
}
