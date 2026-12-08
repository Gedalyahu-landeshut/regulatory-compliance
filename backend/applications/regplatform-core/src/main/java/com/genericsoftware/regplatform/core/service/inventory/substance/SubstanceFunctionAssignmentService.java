package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunction;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing substance function assignments (one-to-one relationships).
 *
 * <p>
 * Each substance has exactly one primary function from a defined list. This service handles assigning, retrieving, and
 * removing function assignments.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceFunctionAssignmentService {

    private final SubstanceFunctionAssignmentRepository assignmentRepository;
    private final SubstanceRepository substanceRepository;
    private final SubstanceFunctionRepository functionRepository;
    private final SubstanceFunctionAssignmentMapper mapper;

    /**
     * Assign or update the function for a substance.
     *
     * @param substanceId the substance ID
     * @param functionId the function ID to assign
     * @return the substance function assignment response
     * @throws ResourceNotFoundException if substance or function not found
     */
    public SubstanceFunctionResponse assignFunction(UUID substanceId, UUID functionId) {
        log.info("Assigning function {} to substance {}", functionId, substanceId);

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Verify function exists
        SubstanceFunction function = functionRepository.findById(functionId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.function.not.found.by.id", functionId));
        if (!function.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", function.getName());
        }

        // Check if assignment already exists and update or create
        Optional<SubstanceFunctionAssignment> existing = assignmentRepository.findBySubstanceId(substanceId);

        SubstanceFunctionAssignment assignment;
        if (existing.isPresent()) {
            // Update existing assignment
            assignment = existing.get();
            assignment.setSubstanceFunction(function);
            log.debug("Updating function assignment for substance {}", substanceId);
        } else {
            // Create new assignment
            assignment = SubstanceFunctionAssignment.builder().substance(substance).substanceFunction(function).build();
            log.debug("Creating new function assignment for substance {}", substanceId);
        }

        SubstanceFunctionAssignment saved = assignmentRepository.save(assignment);
        log.info("Function {} assigned to substance {}", functionId, substanceId);

        return mapper.toResponse(saved);
    }

    /**
     * Get the function assignment for a substance.
     *
     * @param substanceId the substance ID
     * @return the substance function assignment response
     * @throws ResourceNotFoundException if substance not found or has no function assigned
     */
    @Transactional(readOnly = true)
    public SubstanceFunctionResponse getFunction(UUID substanceId) {
        log.debug("Getting function assignment for substance: {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        SubstanceFunctionAssignment assignment = assignmentRepository.findBySubstanceId(substanceId).orElseThrow(
                () -> new ResourceNotFoundException("exception.substance.function.not.assigned", substanceId));

        return mapper.toResponse(assignment);
    }

    /**
     * Delete the function assignment for a substance.
     *
     * @param substanceId the substance ID
     * @throws ResourceNotFoundException if substance not found or has no function assigned
     */
    public void deleteFunction(UUID substanceId) {
        log.info("Removing function assignment from substance: {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Check if assignment exists
        if (!assignmentRepository.existsBySubstanceId(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.function.not.assigned", substanceId);
        }

        assignmentRepository.deleteBySubstanceId(substanceId);
        log.info("Function assignment removed from substance: {}", substanceId);
    }
}
