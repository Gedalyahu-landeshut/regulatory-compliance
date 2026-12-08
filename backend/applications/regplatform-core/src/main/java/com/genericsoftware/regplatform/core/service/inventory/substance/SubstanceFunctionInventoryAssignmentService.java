package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceFunctionInventoryAssignment;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunctionInventory;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceFunctionInventoryAssignmentRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionInventoryAssignmentResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceFunctionInventoryAssignmentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionInventoryAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceFunctionInventoryRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing substance function inventory assignments (many-to-many relationships).
 *
 * <p>
 * A substance can be in multiple official regulatory function inventories. This service handles creating, retrieving,
 * and removing these assignments.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceFunctionInventoryAssignmentService {

    private final SubstanceFunctionInventoryAssignmentRepository assignmentRepository;
    private final SubstanceRepository substanceRepository;
    private final SubstanceFunctionInventoryRepository inventoryRepository;
    private final SubstanceFunctionInventoryAssignmentMapper mapper;

    /**
     * Update function inventory assignments for a substance.
     *
     * <p>
     * Replaces the complete list of function inventories assigned to a substance. The request contains the desired
     * final state. The method calculates the difference and performs both add and remove operations as needed.
     *
     * @param substanceId the substance ID
     * @param request the update request containing the complete desired list of inventory IDs
     * @return list of final substance function inventory assignment responses after update
     * @throws ResourceNotFoundException if substance or any inventory not found
     */
    public List<SubstanceFunctionInventoryAssignmentResponse> updateAll(UUID substanceId,
            UpdateSubstanceFunctionInventoryAssignmentRequest request) {
        log.info("Updating function inventory assignments for substance {} to: {}", substanceId,
                request.inventoryIds());

        // Verify substance exists
        Substance substance = substanceRepository.findById(substanceId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId));

        // Get current assignments
        List<SubstanceFunctionInventoryAssignment> currentAssignments =
                assignmentRepository.findBySubstanceId(substanceId);
        Set<UUID> currentInventoryIds = new HashSet<>();
        currentAssignments
                .forEach(assignment -> currentInventoryIds.add(assignment.getSubstanceFunctionInventory().getId()));

        // Calculate diff
        Set<UUID> desiredInventoryIds = new HashSet<>(request.inventoryIds());
        Set<UUID> toAdd = new HashSet<>(desiredInventoryIds);
        toAdd.removeAll(currentInventoryIds);
        Set<UUID> toRemove = new HashSet<>(currentInventoryIds);
        toRemove.removeAll(desiredInventoryIds);

        // Remove assignments no longer needed
        if (!toRemove.isEmpty()) {
            log.debug("Removing {} assignments from substance {}", toRemove.size(), substanceId);
            toRemove.forEach(inventoryId -> assignmentRepository
                    .deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId));
        }

        // Add new assignments
        if (!toAdd.isEmpty()) {
            log.debug("Adding {} assignments to substance {}", toAdd.size(), substanceId);
            List<SubstanceFunctionInventoryAssignment> newAssignments = toAdd.stream().map(inventoryId -> {
                // Verify inventory exists
                SubstanceFunctionInventory inventory = inventoryRepository.findById(inventoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("exception.function.inventory.not.found.by.id",
                                inventoryId));
                if (!inventory.getActive()) {
                    throw new BusinessRuleException("exception.reference.data.inactive", inventory.getName());
                }

                return SubstanceFunctionInventoryAssignment.builder().substance(substance)
                        .substanceFunctionInventory(inventory).build();
            }).toList();

            assignmentRepository.saveAll(newAssignments);
        }

        // Return final state
        List<SubstanceFunctionInventoryAssignment> finalAssignments =
                assignmentRepository.findBySubstanceId(substanceId);
        log.debug("Final assignment state for substance {} contains {} inventories", substanceId,
                finalAssignments.size());

        return mapper.toResponseList(finalAssignments);
    }

    /**
     * Get all function inventory assignments for a substance.
     *
     * @param substanceId the substance ID
     * @return list of function inventory assignments for the substance
     * @throws ResourceNotFoundException if substance not found
     */
    @Transactional(readOnly = true)
    public List<SubstanceFunctionInventoryAssignmentResponse> getAll(UUID substanceId) {
        log.debug("Getting function inventory assignments for substance: {}", substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        List<SubstanceFunctionInventoryAssignment> assignments = assignmentRepository.findBySubstanceId(substanceId);
        return mapper.toResponseList(assignments);
    }

    /**
     * Delete a function inventory assignment from a substance.
     *
     * @param substanceId the substance ID
     * @param inventoryId the function inventory ID to remove
     * @throws ResourceNotFoundException if substance not found or inventory not assigned to substance
     */
    public void delete(UUID substanceId, UUID inventoryId) {
        log.info("Removing function inventory {} from substance: {}", inventoryId, substanceId);

        // Verify substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Check if assignment exists
        if (!assignmentRepository.existsBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId)) {
            throw new ResourceNotFoundException("exception.substance.function.inventory.assignment.not.found");
        }

        assignmentRepository.deleteBySubstanceIdAndSubstanceFunctionInventoryId(substanceId, inventoryId);
        log.debug("Removed function inventory {} from substance: {}", inventoryId, substanceId);
    }
}
