package com.genericsoftware.regplatform.core.service.project;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import com.genericsoftware.regplatform.core.dto.project.ProjectCodeSuggestionResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulationProductTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for suggesting a Project Code on New Project modal open (MP-607).
 *
 * <p>
 * Suggestion logic: base is 'PRJ' + a 4-digit sequential number (floor 5235, i.e. one past the mock's seed floor of
 * 5234), incremented past the highest existing project code number; if a {@code FormulationProductType} with a galenic
 * code is selected, that code is appended (e.g. "PRJ5235MA"). This is a pure read with no side effects - the user may
 * freely edit the suggestion before saving, and {@code ProjectService#create} re-validates uniqueness at actual
 * creation time regardless (race-safe).
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ProjectCodeService {

    private static final String CODE_PREFIX = "PRJ";
    private static final int CODE_NUMBER_FLOOR = 5235;
    private static final Pattern CODE_NUMBER_PATTERN = Pattern.compile("^PRJ(\\d{4})");

    private final ProjectRepository projectRepository;
    private final FormulationProductTypeRepository formulationProductTypeRepository;

    /**
     * Suggests a new, currently-unused Project Code.
     *
     * @param formulationProductTypeId the selected product type, or null if none is selected yet
     * @return the suggested code
     * @throws ResourceNotFoundException if formulationProductTypeId is provided but does not exist
     */
    public ProjectCodeSuggestionResponse suggestCode(UUID formulationProductTypeId) {
        int nextNumber = findNextSequentialNumber();
        String galenicCode = resolveGalenicCode(formulationProductTypeId);
        String code = CODE_PREFIX + String.format("%04d", nextNumber) + (galenicCode != null ? galenicCode : "");
        log.debug("Suggested project code: {}", code);
        return new ProjectCodeSuggestionResponse(code);
    }

    private int findNextSequentialNumber() {
        List<String> existingCodes = projectRepository.findCodesByCodeStartingWithIgnoreCase(CODE_PREFIX);
        int maxExisting = existingCodes.stream().map(this::extractCodeNumber).filter(number -> number != null)
                .max(Integer::compareTo).orElse(CODE_NUMBER_FLOOR - 1);
        return Math.max(maxExisting + 1, CODE_NUMBER_FLOOR);
    }

    private Integer extractCodeNumber(String code) {
        Matcher matcher = CODE_NUMBER_PATTERN.matcher(code.toUpperCase());
        if (!matcher.find()) {
            return null;
        }
        return Integer.parseInt(matcher.group(1));
    }

    private String resolveGalenicCode(UUID formulationProductTypeId) {
        if (formulationProductTypeId == null) {
            return null;
        }
        FormulationProductType productType = formulationProductTypeRepository.findById(formulationProductTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.formulation.product.type.not.found.by.id",
                        formulationProductTypeId));
        return productType.getGalenicCode();
    }
}
