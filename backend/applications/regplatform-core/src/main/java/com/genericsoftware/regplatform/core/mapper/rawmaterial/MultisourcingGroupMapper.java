package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateMultisourcingGroupIdentityRequest;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCatalogRow;
import com.genericsoftware.regplatform.core.util.TextNormalization;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Static mapper between {@link MultisourcingGroup} and its DTOs.
 *
 * <p>
 * Also owns the Group Code and free-text <strong>normalisation</strong>, because it is a pure transformation that both
 * writes need and that the duplicate-code probe has to apply to its parameter before comparing.
 *
 * <p>
 * <strong>The trim is wider than {@link String#strip()}, deliberately.</strong> {@code strip()} is defined by
 * {@link Character#isWhitespace(char)}, which is <em>false</em> for U+00A0, U+2007 and U+202F — all three of which the
 * client's JS {@code trim()} removes. Trimming with {@code strip()} would therefore let a code led by a no-break space
 * survive, satisfy {@code chk_multisourcing_group_code_trimmed}, and land beside an existing {@code MSG-1} as a second
 * row with the same user-visible code. The trim here covers
 * {@code Character.isWhitespace(c) || Character.isSpaceChar(c)}, which is every Unicode space separator as well.
 *
 * @see MultisourcingGroupResponse
 * @since 1.0
 */
public final class MultisourcingGroupMapper {

    /**
     * Substituted for a null {@code createdBy}. See {@link #toResponse(MultisourcingGroup, long)}.
     *
     * <p>
     * Deliberately <strong>not</strong> {@code "system"}, which is {@code SecurityContextHelper.DEFAULT_SYSTEM_USER} —
     * the value a genuine unattended write records. Reusing it would make a fabricated author byte-identical to a real
     * system write, so nobody reading the row later could tell which of the two they were looking at. {@code "unknown"}
     * is written by nothing else and says exactly what is true: the column was NULL and this response is not allowed to
     * say so.
     */
    private static final String UNKNOWN_CREATED_BY = "unknown";

    /**
     * Substituted for a null {@code createdDate}. See {@link #toResponse(MultisourcingGroup, long)}.
     */
    private static final ZonedDateTime UNKNOWN_CREATED_DATE = ZonedDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);

    private MultisourcingGroupMapper() {
        // Utility class
    }

    /**
     * Normalises a Group Code: the wide trim described on this class, then {@code null} when nothing is left.
     *
     * <p>
     * Returning {@code null} rather than an empty string is what lets the caller refuse a code that passed
     * {@code @NotBlank} — which is also defined by {@code isWhitespace} — but is empty once the Unicode space
     * separators are removed.
     *
     * @param code the raw Group Code, possibly null
     * @return the trimmed code, or null when it is null or holds nothing but spaces
     */
    public static String normalizeCode(String code) {
        return normalizeOptionalText(code);
    }

    /**
     * Normalises an optional free-text field: the wide trim, then {@code null} when nothing is left. Delegates to
     * {@link TextNormalization#trimToNull(String)}, which is where the trim lives.
     *
     * <p>
     * Blank becoming {@code null} is the stored form of "cleared" (AC-E3): the field renders as nothing in its place,
     * exactly as leaving it empty at creation does.
     *
     * @param text the raw text, possibly null
     * @return the trimmed text, or null when it is null or blank
     */
    public static String normalizeOptionalText(String text) {
        return TextNormalization.trimToNull(text);
    }

    /**
     * Builds the group row of a create request. The member row and the identity rows are the service's, in the same
     * transaction.
     *
     * <p>
     * {@code active} is left to the entity's {@code @Builder.Default} of {@code true}: a new group is active, and
     * nothing but the last-member-left deactivation ever writes that column.
     *
     * @param request the create request; its code, name and comment are normalised here
     * @return the unsaved group entity
     */
    public static MultisourcingGroup toEntity(CreateMultisourcingGroupRequest request) {
        return MultisourcingGroup.builder().code(normalizeCode(request.code()))
                .name(normalizeOptionalText(request.name())).comment(normalizeOptionalText(request.comment())).build();
    }

    /**
     * Applies an identity edit: Group Code, Group Name and Comment, and nothing else.
     *
     * <p>
     * All three are assigned <strong>unconditionally</strong> — this record follows the clearable-field carve-out, not
     * the house {@code Optional.ifPresent} partial-update contract, so an absent or null {@code name} or
     * {@code comment} stores {@code NULL} rather than leaving the column untouched. {@code code} cannot be cleared: the
     * caller refuses a blank one before reaching here.
     *
     * <p>
     * The group's composition identity rows, its member list and its {@code active} flag are never touched, which is
     * what makes editing a retired group from the catalog safe.
     *
     * @param entity the group to edit, modified in place
     * @param request the identity edit
     */
    public static void updateEntity(MultisourcingGroup entity, UpdateMultisourcingGroupIdentityRequest request) {
        entity.setCode(normalizeCode(request.code()));
        entity.setName(normalizeOptionalText(request.name()));
        entity.setComment(normalizeOptionalText(request.comment()));
    }

    /**
     * Maps a group and its read-time member count to the full response.
     *
     * <p>
     * <strong>{@code createdDate} and {@code createdBy} are never emitted as null.</strong> The columns are nullable —
     * {@code SystemAwareAuditingEntityListener} leaves the audit fields NULL for system operations — while the approved
     * client contract declares both non-optional. Every group this feature creates comes from an authenticated user
     * action, so both are populated in practice; a row that somehow lacks them gets a recognisable substitute rather
     * than a null the client is not typed for. {@code modifiedDate} and {@code modifiedBy} are left as they are: the
     * contract permits them to be absent.
     *
     * @param entity the group
     * @param memberCount the number of members, counted at read time
     * @return the response
     */
    public static MultisourcingGroupResponse toResponse(MultisourcingGroup entity, long memberCount) {
        return new MultisourcingGroupResponse(entity.getId(), entity.getCode(), entity.getName(), entity.getComment(),
                entity.getActive(), memberCount, createdDateOrSubstitute(entity.getCreatedDate()),
                entity.getModifiedDate(), createdByOrSubstitute(entity.getCreatedBy()), entity.getModifiedBy());
    }

    /**
     * Maps one All-groups catalog row — the group's columns and its member count, read in a single query — to the same
     * response the single-group reads return, with the same never-null audit guarantee.
     *
     * @param row the catalog projection
     * @return the response
     */
    public static MultisourcingGroupResponse toResponse(MultisourcingGroupCatalogRow row) {
        return new MultisourcingGroupResponse(row.id(), row.code(), row.name(), row.comment(), row.active(),
                row.memberCount() == null ? 0L : row.memberCount(), createdDateOrSubstitute(row.createdDate()),
                row.modifiedDate(), createdByOrSubstitute(row.createdBy()), row.modifiedBy());
    }

    /**
     * Maps a group and its read-time member count to a candidate-list row.
     *
     * @param entity the group
     * @param memberCount the number of members, counted at read time
     * @return the summary response
     */
    public static MultisourcingGroupSummaryResponse toSummaryResponse(MultisourcingGroup entity, long memberCount) {
        return new MultisourcingGroupSummaryResponse(entity.getId(), entity.getCode(), entity.getName(),
                entity.getComment(), memberCount);
    }

    private static ZonedDateTime createdDateOrSubstitute(ZonedDateTime createdDate) {
        return createdDate == null ? UNKNOWN_CREATED_DATE : createdDate;
    }

    private static String createdByOrSubstitute(String createdBy) {
        return createdBy == null ? UNKNOWN_CREATED_BY : createdBy;
    }
}
