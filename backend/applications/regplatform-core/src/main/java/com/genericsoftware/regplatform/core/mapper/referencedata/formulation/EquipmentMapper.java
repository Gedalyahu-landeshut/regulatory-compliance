package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentRequest;
import com.genericsoftware.regplatform.core.util.TextNormalization;

import java.util.List;

/**
 * Static utility mapper for equipment.
 *
 * <p>
 * The type and the site are relations the service must resolve first (so an unknown id is a precise 404), so they are
 * passed in already loaded. Name and description are trimmed here; a blank description is stored as {@code null}.
 *
 * @since 1.0
 */
public final class EquipmentMapper {

    private EquipmentMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Builds an unsaved entity from a create request; a {@code null} active flag means active.
     *
     * @param request the create request
     * @param equipmentType the resolved equipment type
     * @param site the resolved site
     * @return the entity
     */
    public static Equipment toEntity(CreateEquipmentRequest request, EquipmentType equipmentType, Site site) {
        return Equipment.builder().name(TextNormalization.trimToNull(request.name()))
                .description(TextNormalization.trimToNull(request.description())).equipmentType(equipmentType)
                .site(site).active(!Boolean.FALSE.equals(request.active())).build();
    }

    /**
     * Maps an entity to its response, resolving the type and site names the admin list shows.
     *
     * @param entity the equipment, with its type and site loaded
     * @return the response
     */
    public static EquipmentResponse toResponse(Equipment entity) {
        EquipmentType type = entity.getEquipmentType();
        Site site = entity.getSite();
        return new EquipmentResponse(entity.getId(), entity.getName(), entity.getDescription(), type.getId(),
                type.getName(), site.getId(), site.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<EquipmentResponse> toResponseList(List<Equipment> entities) {
        return entities.stream().map(EquipmentMapper::toResponse).toList();
    }

    /**
     * Applies the fields present in the request. An omitted field, or one sent as null, leaves the entity untouched,
     * except that a present blank description clears the description.
     *
     * <p>
     * The type and site are not read from the request here: the service resolves them and passes them in, or passes
     * {@code null} to leave the current one.
     *
     * @param request the update request
     * @param entity the entity to modify in place
     * @param equipmentType the resolved new type, or {@code null} to keep the current one
     * @param site the resolved new site, or {@code null} to keep the current one
     */
    public static void updateEntity(UpdateEquipmentRequest request, Equipment entity, EquipmentType equipmentType,
            Site site) {
        request.name().map(TextNormalization::trimToNull).ifPresent(entity::setName);
        request.description().ifPresent(text -> entity.setDescription(TextNormalization.trimToNull(text)));
        if (equipmentType != null) {
            entity.setEquipmentType(equipmentType);
        }
        if (site != null) {
            entity.setSite(site);
        }
        request.active().ifPresent(entity::setActive);
    }
}
