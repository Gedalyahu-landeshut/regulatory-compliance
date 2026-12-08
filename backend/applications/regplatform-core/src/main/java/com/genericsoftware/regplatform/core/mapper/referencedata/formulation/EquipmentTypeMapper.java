package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.util.TextNormalization;

import java.util.List;

/**
 * Static utility mapper for equipment types.
 *
 * <p>
 * Names are trimmed here with {@link TextNormalization#trimToNull(String)}, so the stored value is the one the service
 * checked for uniqueness.
 *
 * @since 1.0
 */
public final class EquipmentTypeMapper {

    private EquipmentTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Builds an unsaved entity from a create request; a {@code null} active flag means active.
     *
     * @param request the create request
     * @return the entity
     */
    public static EquipmentType toEntity(CreateEquipmentTypeRequest request) {
        return EquipmentType.builder().name(TextNormalization.trimToNull(request.name()))
                .active(!Boolean.FALSE.equals(request.active())).build();
    }

    public static EquipmentTypeResponse toResponse(EquipmentType entity) {
        return new EquipmentTypeResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<EquipmentTypeResponse> toResponseList(List<EquipmentType> entities) {
        return entities.stream().map(EquipmentTypeMapper::toResponse).toList();
    }

    /**
     * Applies the fields present in the request. An omitted field, or one sent as null, leaves the entity untouched.
     *
     * @param request the update request
     * @param entity the entity to modify in place
     */
    public static void updateEntity(UpdateEquipmentTypeRequest request, EquipmentType entity) {
        request.name().map(TextNormalization::trimToNull).ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
