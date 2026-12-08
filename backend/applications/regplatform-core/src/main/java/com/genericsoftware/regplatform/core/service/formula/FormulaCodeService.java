package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCodeAvailabilityResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCodeSuggestionResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Service for suggesting a Formula Code and reporting whether one is free (MP-682).
 *
 * <p>
 * Suggestion rule, taken from the client-side implementation this replaces: the code is
 * <code>${variantCode}.${NN}</code> where {@code NN} is the lowest positive integer not already used by a formula under
 * that variant code, zero-padded to two digits - e.g. {@code PRJ5234MA-1.04} (§2.1). A gap is filled rather than
 * skipped: with {@code .01} and {@code .03} taken, the suggestion is {@code .02}.
 *
 * <p>
 * The scan covers EVERY formula sharing the prefix, not one page of them. The previous client-side version filtered an
 * in-memory list of at most 500 rows, which would start suggesting a taken code once the table outgrew that window.
 *
 * <p>
 * Both methods are pure reads and reserve nothing. The user may edit a suggestion before saving, and
 * {@link FormulaService#create} re-validates uniqueness at creation time - so a code reported available here can still
 * be refused with 409 if another request takes it first. That is deliberate: nothing serialises the check against the
 * later save, so {@code create} remains the only authority.
 *
 * @see FormulaService
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class FormulaCodeService {

    /**
     * Separator between a variant code and the formula's two-digit sequence, e.g. {@code PRJ5234MA-1} + {@code .04}.
     */
    private static final String CODE_SEPARATOR = ".";

    /** Lowest sequence number a suggestion may use; numbering starts at 1, rendered {@code 01}. */
    private static final int FIRST_SEQUENCE_NUMBER = 1;

    /** Zero-padded two-digit rendering of the sequence number, so {@code 4} becomes {@code "04"}. */
    private static final String SEQUENCE_FORMAT = "%02d";

    /**
     * A suffix that is a run of digits and nothing else. {@code PRJ-1.4b} and {@code PRJ-1.04.1} therefore do not
     * occupy a number, matching the client rule this replaces. The length is capped at nine digits so the match itself
     * guarantees {@link Integer#parseInt(String)} cannot overflow; a longer run of digits is treated as not a sequence
     * number, which is correct - no suggestion this service ever produces is that long.
     */
    private static final Pattern SEQUENCE_SUFFIX_PATTERN = Pattern.compile("^\\d{1,9}$");

    private final FormulaRepository formulaRepository;
    private final VariantRepository variantRepository;

    /**
     * Suggests the next unused code under a Variant.
     *
     * <p>
     * Example: a Variant coded {@code PRJ5234MA-1} whose formulas are {@code PRJ5234MA-1.01} and {@code PRJ5234MA-1.03}
     * yields {@code PRJ5234MA-1.02} - the gap, not {@code .04}. A Variant with no formula at all yields
     * {@code PRJ5234MA-1.01}.
     *
     * @param variantId the parent Variant whose code prefixes the suggestion
     * @return the suggested code, which is not reserved
     * @throws ResourceNotFoundException if no Variant has that id
     */
    public FormulaCodeSuggestionResponse suggestCode(UUID variantId) {
        Variant variant = variantRepository.findById(variantId).orElseThrow(() -> {
            log.warn("Variant not found with ID: {}", variantId);
            return new ResourceNotFoundException("exception.variant.not.found.by.id", variantId);
        });

        String prefix = variant.getCode() + CODE_SEPARATOR;
        int next = findLowestFreeSequenceNumber(prefix);
        String code = prefix + String.format(SEQUENCE_FORMAT, next);

        log.debug("Suggested formula code {} for variant {}", code, variantId);
        return new FormulaCodeSuggestionResponse(code);
    }

    /**
     * Reports whether a formula code is currently unused, case-insensitively.
     *
     * @param code the candidate code
     * @return the availability answer, echoing the submitted code
     */
    public FormulaCodeAvailabilityResponse isCodeAvailable(String code) {
        boolean available = !formulaRepository.existsByCodeIgnoreCase(code);
        log.debug("Formula code '{}' availability: {}", code, available);
        return new FormulaCodeAvailabilityResponse(code, available);
    }

    /**
     * Finds the lowest positive integer whose zero-padded form is not already taken under the prefix.
     *
     * <p>
     * The prefix match is case-insensitive so a variant renamed in a different case cannot make a taken number look
     * free; the suffix must be digits only, so codes a user typed by hand ({@code .04-bis}) claim no number.
     *
     * @param prefix the variant code plus separator, e.g. {@code "PRJ5234MA-1."}
     * @return the lowest free sequence number, at least {@link #FIRST_SEQUENCE_NUMBER}
     */
    private int findLowestFreeSequenceNumber(String prefix) {
        List<String> existingCodes = formulaRepository.findCodesByCodeStartingWithIgnoreCase(prefix);
        Set<Integer> used = new HashSet<>();

        for (String existing : existingCodes) {
            String suffix = existing.substring(prefix.length());
            if (SEQUENCE_SUFFIX_PATTERN.matcher(suffix).matches()) {
                used.add(Integer.parseInt(suffix));
            }
        }

        int candidate = FIRST_SEQUENCE_NUMBER;
        while (used.contains(candidate)) {
            candidate++;
        }
        return candidate;
    }
}
