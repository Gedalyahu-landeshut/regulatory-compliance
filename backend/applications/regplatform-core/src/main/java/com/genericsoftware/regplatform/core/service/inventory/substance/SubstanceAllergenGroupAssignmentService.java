package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAllergenGroupAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAllergenGroup;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAllergenGroupAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAllergenGroupAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAllergenGroupAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAllergenGroupRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing substance allergen group assignments.
 *
 * <p>
 * Handles business logic for assigning allergen groups to substances. Enforces a one-to-one relationship: each
 * substance can have at most one allergen group assignment. Assigning a new allergen group replaces any existing
 * assignment.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SubstanceAllergenGroupAssignmentService {

    private final SubstanceAllergenGroupAssignmentRepository substanceAllergenGroupAssignmentRepository;
    private final SubstanceRepository substanceRepository;
    private final SubstanceAllergenGroupRepository allergenGroupRepository;

    /**
     * Assigns an allergen group to a substance (one-to-one relationship). If an assignment already exists for this
     * substance, it will be replaced with the new allergen group.
     *
     * @param substanceId the substance ID
     * @param groupId the allergen group ID
     * @return the allergen group assignment response
     * @throws ResourceNotFoundException if substance or allergen group not found
     */
    public SubstanceAllergenGroupAssignmentResponse assignAllergenGroup(UUID substanceId, UUID groupId) {
        log.info("Assigning allergen group {} to substance {}", groupId, substanceId);

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Verify allergen group exists
        SubstanceAllergenGroup allergenGroup = allergenGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.allergen.group.not.found.by.id", groupId));
        if (!allergenGroup.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", allergenGroup.getName());
        }

        // Delete existing assignment if present (enforce one-to-one)
        substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId).ifPresent(existing -> {
            log.debug("Replacing existing allergen group assignment for substance {}", substanceId);
            substanceAllergenGroupAssignmentRepository.delete(existing);
        });

        // Create new assignment
        SubstanceAllergenGroupAssignment assignment =
                SubstanceAllergenGroupAssignment.builder().substance(substance).allergenGroup(allergenGroup).build();
        SubstanceAllergenGroupAssignment saved = substanceAllergenGroupAssignmentRepository.save(assignment);

        log.info("Successfully assigned allergen group {} to substance {}", groupId, substanceId);
        return SubstanceAllergenGroupAssignmentMapper.toResponse(saved);
    }

    /**
     * Retrieves the allergen group assignment for a substance.
     *
     * @param substanceId the substance ID
     * @return the allergen group assignment
     * @throws ResourceNotFoundException if substance not found or has no allergen group assignment
     */
    @Transactional(readOnly = true)
    public SubstanceAllergenGroupAssignmentResponse getAllergenGroupBySubstance(UUID substanceId) {
        log.debug("Retrieving allergen group assignment for substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Find assignment
        SubstanceAllergenGroupAssignment assignment =
                substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId).orElseThrow(
                        () -> new ResourceNotFoundException("exception.substance.allergen.group.assignment.not.found",
                                substanceId));

        return SubstanceAllergenGroupAssignmentMapper.toResponse(assignment);
    }

    /**
     * Removes the allergen group assignment from a substance.
     *
     * @param substanceId the substance ID
     * @throws ResourceNotFoundException if substance not found or has no assignment
     */
    public void removeAllergenGroup(UUID substanceId) {
        log.info("Removing allergen group from substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Find and delete assignment
        SubstanceAllergenGroupAssignment assignment =
                substanceAllergenGroupAssignmentRepository.findBySubstanceId(substanceId).orElseThrow(
                        () -> new ResourceNotFoundException("exception.substance.allergen.group.assignment.not.found",
                                substanceId));

        substanceAllergenGroupAssignmentRepository.delete(assignment);
        log.info("Successfully removed allergen group from substance {}", substanceId);
    }
}
