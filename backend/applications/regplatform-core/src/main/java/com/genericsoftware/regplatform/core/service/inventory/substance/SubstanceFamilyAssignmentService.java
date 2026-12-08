package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFamilyAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFamily;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFamilyAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFamilyAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFamilyAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFamilyRepository;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing substance family assignments.
 *
 * <p>
 * Handles business logic for assigning families to substances. Supports many-to-many relationship: each substance can
 * have multiple family assignments. Updates are handled via diff logic to determine which assignments to add and which
 * to delete.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SubstanceFamilyAssignmentService {

    private final SubstanceFamilyAssignmentRepository substanceFamilyAssignmentRepository;
    private final SubstanceRepository substanceRepository;
    private final SubstanceFamilyRepository substanceFamilyRepository;

    /**
     * Updates family assignments for a substance using diff logic.
     *
     * <p>
     * Receives the complete list of family IDs that should be assigned to the substance. Calculates the diff between
     * existing and new assignments to determine which to add and which to delete.
     *
     * @param substanceId the substance ID
     * @param familyIds the complete list of family IDs to assign
     * @return list of all family assignment responses after update
     * @throws ResourceNotFoundException if substance or any family not found
     */
    public List<SubstanceFamilyAssignmentResponse> updateFamilyAssignments(UUID substanceId, List<UUID> familyIds) {
        log.info("Updating family assignments for substance {} with {} families", substanceId, familyIds.size());

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Verify all families exist
        List<SubstanceFamily> families = substanceFamilyRepository.findAllById(familyIds);
        if (families.size() != familyIds.size()) {
            Set<UUID> foundIds = families.stream().map(SubstanceFamily::getId).collect(Collectors.toSet());
            Set<UUID> missingIds = familyIds.stream().filter(id -> !foundIds.contains(id)).collect(Collectors.toSet());
            throw new ResourceNotFoundException("exception.substance.family.not.found.by.id",
                    missingIds.iterator().next());
        }

        // Verify all families are active
        List<SubstanceFamily> inactiveFamilies = families.stream().filter(f -> !f.getActive()).toList();
        if (!inactiveFamilies.isEmpty()) {
            throw new BusinessRuleException("exception.reference.data.inactive", inactiveFamilies.get(0).getName());
        }

        // Get existing assignments
        List<SubstanceFamilyAssignment> existingAssignments =
                substanceFamilyAssignmentRepository.findBySubstanceId(substanceId);
        Set<UUID> existingFamilyIds =
                existingAssignments.stream().map(a -> a.getSubstanceFamily().getId()).collect(Collectors.toSet());

        // Calculate diff
        Set<UUID> newFamilyIds = Set.copyOf(familyIds);
        Set<UUID> toAdd =
                newFamilyIds.stream().filter(id -> !existingFamilyIds.contains(id)).collect(Collectors.toSet());
        Set<UUID> toDelete =
                existingFamilyIds.stream().filter(id -> !newFamilyIds.contains(id)).collect(Collectors.toSet());

        log.debug("Substance {}: Adding {} families, deleting {} families", substanceId, toAdd.size(), toDelete.size());

        // Delete assignments no longer in the list
        toDelete.forEach(familyId -> {
            log.debug("Deleting family assignment: substance={}, family={}", substanceId, familyId);
            substanceFamilyAssignmentRepository.deleteBySubstanceIdAndSubstanceFamilyId(substanceId, familyId);
        });

        // Add new assignments
        toAdd.forEach(familyId -> {
            SubstanceFamily family =
                    families.stream().filter(f -> f.getId().equals(familyId)).findFirst().orElseThrow();
            SubstanceFamilyAssignment newAssignment =
                    SubstanceFamilyAssignment.builder().substance(substance).substanceFamily(family).build();
            substanceFamilyAssignmentRepository.save(newAssignment);
            log.debug("Added family assignment: substance={}, family={}", substanceId, familyId);
        });

        // Return all current assignments
        List<SubstanceFamilyAssignment> updatedAssignments =
                substanceFamilyAssignmentRepository.findBySubstanceId(substanceId);
        log.info("Successfully updated family assignments for substance {}: {} total families", substanceId,
                updatedAssignments.size());

        return updatedAssignments.stream().map(SubstanceFamilyAssignmentMapper::toResponse).toList();
    }

    /**
     * Retrieves all family assignments for a substance.
     *
     * @param substanceId the substance ID
     * @return list of family assignment responses (may be empty)
     * @throws ResourceNotFoundException if substance not found
     */
    @Transactional(readOnly = true)
    public List<SubstanceFamilyAssignmentResponse> getFamiliesBySubstance(UUID substanceId) {
        log.debug("Retrieving family assignments for substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        List<SubstanceFamilyAssignment> assignments =
                substanceFamilyAssignmentRepository.findBySubstanceId(substanceId);
        return assignments.stream().map(SubstanceFamilyAssignmentMapper::toResponse).toList();
    }

    /**
     * Removes all family assignments from a substance.
     *
     * @param substanceId the substance ID
     * @throws ResourceNotFoundException if substance not found
     */
    public void removeFamilies(UUID substanceId) {
        log.info("Removing all family assignments from substance {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        substanceFamilyAssignmentRepository.deleteBySubstanceId(substanceId);
        log.info("Successfully removed all family assignments from substance {}", substanceId);
    }
}
