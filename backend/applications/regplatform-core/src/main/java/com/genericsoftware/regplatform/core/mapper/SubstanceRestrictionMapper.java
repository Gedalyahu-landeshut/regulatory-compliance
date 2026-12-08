package com.genericsoftware.regplatform.core.mapper;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.CreateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.UpdateSubstanceRestrictionRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.shared.CountryMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper utility for converting between SubstanceRestriction domain objects and DTOs.
 *
 * <p>
 * Provides static methods for bidirectional mapping. Handles creation, update, and response transformations while
 * preserving data integrity and relationships.
 *
 * @since 1.0
 */
public final class SubstanceRestrictionMapper {

    private SubstanceRestrictionMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts a creation request DTO to domain entity.
     *
     * @param request the creation request with restriction data
     * @param substance the substance entity this restriction applies to
     * @param country the country entity
     * @param substanceApplicationsAndUses the list of application entities
     * @return new entity with provided values, ready for persistence
     */
    public static SubstanceRestriction toEntity(CreateSubstanceRestrictionRequest request, Substance substance,
            Country country, List<SubstanceApplicationAndUse> substanceApplicationsAndUses) {
        return SubstanceRestriction.builder().substance(substance).country(country)
                .substanceRestrictionType(request.substanceRestrictionType())
                .maximumPercentage(request.maximumPercentage())
                .substanceApplicationsAndUses(
                        substanceApplicationsAndUses != null ? new ArrayList<>(substanceApplicationsAndUses)
                                : new ArrayList<>())
                .applicationAndUseNotes(request.applicationAndUseNotes()).observations(request.observations())
                .internalComment(request.internalComment()).labelingRequirements(request.labelingRequirements())
                .regulatoryReference(request.regulatoryReference()).dateOfRevision(request.dateOfRevision())
                .source(request.source()).regulatoryCategory(request.regulatoryCategory())
                .safetyConcern(request.safetyConcern()).initialListingDate(request.initialListingDate())
                .allowedUntil(request.allowedUntil()).build();
    }

    /**
     * Converts a domain entity to response DTO.
     *
     * <p>
     * Includes all audit fields and nested objects (country, substanceApplicationsAndUses) for complete representation.
     *
     * @param entity the domain entity
     * @return response DTO with complete entity data
     */
    public static SubstanceRestrictionResponse toResponse(SubstanceRestriction entity) {
        String substanceName = entity.getSubstance().getEuName() != null ? entity.getSubstance().getEuName().getName()
                : (entity.getSubstance().getUsName() != null ? entity.getSubstance().getUsName().getName() : "Unknown");

        return new SubstanceRestrictionResponse(entity.getId(), entity.getSubstance().getId(), substanceName,
                CountryMapper.toResponse(entity.getCountry()), entity.getSubstanceRestrictionType(),
                entity.getMaximumPercentage(),
                ApplicationMapper.toResponseList(entity.getSubstanceApplicationsAndUses()),
                entity.getApplicationAndUseNotes(), entity.getObservations(), entity.getInternalComment(),
                entity.getLabelingRequirements(), entity.getRegulatoryReference(), entity.getDateOfRevision(),
                entity.getSource(), entity.getRegulatoryCategory(), entity.getSafetyConcern(),
                entity.getInitialListingDate(), entity.getAllowedUntil(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of entities to response DTOs.
     *
     * @param entities the domain entities
     * @return list of response DTOs
     */
    public static List<SubstanceRestrictionResponse> toResponseList(List<SubstanceRestriction> entities) {
        return entities.stream().map(SubstanceRestrictionMapper::toResponse).toList();
    }

    /**
     * Updates domain entity with values from update request.
     *
     * <p>
     * Applies optional field updates. Only provided fields are modified, allowing partial updates.
     *
     * @param entity the entity to update
     * @param request the update request with new values
     * @param country the new country entity (if country code was updated)
     * @param substanceApplicationsAndUses the new list of substanceApplicationsAndUses (if application IDs were
     * updated)
     * @return the updated entity
     */
    public static SubstanceRestriction updateEntity(SubstanceRestriction entity,
            UpdateSubstanceRestrictionRequest request, Country country,
            List<SubstanceApplicationAndUse> substanceApplicationsAndUses) {
        if (country != null) {
            entity.setCountry(country);
        }

        request.substanceRestrictionType().ifPresent(entity::setSubstanceRestrictionType);
        request.maximumPercentage().ifPresent(entity::setMaximumPercentage);

        if (substanceApplicationsAndUses != null) {
            entity.getSubstanceApplicationsAndUses().clear();
            entity.getSubstanceApplicationsAndUses().addAll(substanceApplicationsAndUses);
        }

        request.applicationAndUseNotes().ifPresent(entity::setApplicationAndUseNotes);
        request.observations().ifPresent(entity::setObservations);
        request.internalComment().ifPresent(entity::setInternalComment);
        request.labelingRequirements().ifPresent(entity::setLabelingRequirements);
        request.regulatoryReference().ifPresent(entity::setRegulatoryReference);
        request.dateOfRevision().ifPresent(entity::setDateOfRevision);
        request.source().ifPresent(entity::setSource);
        request.regulatoryCategory().ifPresent(entity::setRegulatoryCategory);
        request.safetyConcern().ifPresent(entity::setSafetyConcern);
        request.initialListingDate().ifPresent(entity::setInitialListingDate);
        request.allowedUntil().ifPresent(entity::setAllowedUntil);

        return entity;
    }
}
