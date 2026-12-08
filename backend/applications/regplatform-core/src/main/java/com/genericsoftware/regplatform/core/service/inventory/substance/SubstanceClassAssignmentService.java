package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceClassAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceClassAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceClassRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing substance class assignments with one-to-one relationship.
 *
 * <p>
 * Each substance can have at most one class assignment. Assigning a new class replaces any existing one.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceClassAssignmentService {

    private final SubstanceClassAssignmentRepository classAssignmentRepository;
    private final SubstanceRepository substanceRepository;
    private final SubstanceClassRepository classRepository;

    /**
     * Assigns a class to a substance (one-to-one relationship). If an assignment already exists for this substance, it
     * will be replaced with the new class.
     *
     * @param substanceId the substance ID
     * @param classId the class ID
     * @return the class assignment response
     * @throws ResourceNotFoundException if substance or class not found
     */
    public SubstanceClassAssignmentResponse assignClass(UUID substanceId, UUID classId) {
        log.info("Assigning class {} to substance {}", classId, substanceId);

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Verify class exists
        SubstanceClass substanceClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.class.not.found.by.id", classId));
        if (!substanceClass.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", substanceClass.getName());
        }

        // Delete existing assignment if present (enforce one-to-one)
        classAssignmentRepository.findBySubstanceId(substanceId).ifPresent(existing -> {
            log.debug("Replacing existing class assignment for substance {}", substanceId);
            classAssignmentRepository.delete(existing);
        });

        // Create new assignment
        SubstanceClassAssignment assignment =
                SubstanceClassAssignment.builder().substance(substance).substanceClass(substanceClass).build();

        SubstanceClassAssignment saved = classAssignmentRepository.save(assignment);
        log.info("Successfully assigned class {} to substance {}", classId, substanceId);

        return SubstanceClassAssignmentMapper.toResponse(saved);
    }

    /**
     * Retrieves the class assignment for a substance.
     *
     * @param substanceId the substance ID
     * @return the class assignment
     * @throws ResourceNotFoundException if substance not found or has no class assignment
     */
    @Transactional(readOnly = true)
    public SubstanceClassAssignmentResponse getClassBySubstance(UUID substanceId) {
        log.debug("Retrieving class assignment for substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Find assignment
        SubstanceClassAssignment assignment = classAssignmentRepository.findBySubstanceId(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.class.not.found", substanceId));

        return SubstanceClassAssignmentMapper.toResponse(assignment);
    }

    /**
     * Updates the class assignment for a substance (replaces with new one).
     *
     * @param substanceId the substance ID
     * @param classId the new class ID
     * @return the updated class assignment response
     * @throws ResourceNotFoundException if substance or class not found
     */
    public SubstanceClassAssignmentResponse updateClass(UUID substanceId, UUID classId) {
        log.info("Updating class for substance {}", substanceId);

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Verify new class exists
        SubstanceClass substanceClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.class.not.found.by.id", classId));
        if (!substanceClass.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", substanceClass.getName());
        }

        // Get existing assignment
        SubstanceClassAssignment existing = classAssignmentRepository.findBySubstanceId(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.class.not.found", substanceId));

        // Check if new class is same as existing (no change needed)
        if (existing.getSubstanceClass().getId().equals(classId)) {
            log.debug("Class already set to {} for substance {}", classId, substanceId);
            return SubstanceClassAssignmentMapper.toResponse(existing);
        }

        // Update with new class
        existing.setSubstanceClass(substanceClass);
        SubstanceClassAssignment saved = classAssignmentRepository.save(existing);
        log.info("Successfully updated class for substance {}", substanceId);

        return SubstanceClassAssignmentMapper.toResponse(saved);
    }

    /**
     * Removes the class assignment from a substance.
     *
     * @param substanceId the substance ID
     * @throws ResourceNotFoundException if substance not found or has no class assignment
     */
    public void removeClass(UUID substanceId) {
        log.info("Removing class from substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Find and delete assignment
        SubstanceClassAssignment assignment = classAssignmentRepository.findBySubstanceId(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.class.not.found", substanceId));

        classAssignmentRepository.delete(assignment);
        log.info("Successfully removed class from substance {}", substanceId);
    }
}
