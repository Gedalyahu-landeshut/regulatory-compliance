package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulationProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulationProductTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulationProductTypeRequest;

import java.util.List;

/**
 * Static utility mapper for FormulationProductType entity.
 *
 * @since 1.0
 */
public final class FormulationProductTypeMapper {

    private FormulationProductTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static FormulationProductType toEntity(CreateFormulationProductTypeRequest request) {
        return FormulationProductType.builder().name(request.name()).galenicCode(request.galenicCode()).build();
    }

    public static FormulationProductTypeResponse toResponse(FormulationProductType entity) {
        return new FormulationProductTypeResponse(entity.getId(), entity.getName(), entity.getGalenicCode(),
                entity.getActive(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    public static List<FormulationProductTypeResponse> toResponseList(List<FormulationProductType> entities) {
        return entities.stream().map(FormulationProductTypeMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateFormulationProductTypeRequest request, FormulationProductType entity) {
        request.name().ifPresent(entity::setName);
        request.galenicCode().ifPresent(entity::setGalenicCode);
        request.active().ifPresent(entity::setActive);
    }
}
