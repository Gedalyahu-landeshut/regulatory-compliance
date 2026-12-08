package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.dto.inventory.inci.CreateInciRequest;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciResponse;
import com.genericsoftware.regplatform.core.dto.inventory.inci.UpdateInciRequest;
import java.util.List;

public final class InciMapper {

    private InciMapper() {
    }

    public static Inci toEntity(CreateInciRequest request) {
        return Inci.builder().name(request.name().toUpperCase()).annexReference(request.annexReference())
                .usMonograph(request.usMonograph()).euInventorySource(request.euInventorySource())
                .usInventorySource(request.usInventorySource()).comment(request.comment()).build();
    }

    public static InciResponse toResponse(Inci entity) {
        return new InciResponse(entity.getId(), entity.getName(), entity.getAnnexReference(), entity.getUsMonograph(),
                entity.getEuInventorySource(), entity.getUsInventorySource(), entity.getComment(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<InciResponse> toResponseList(List<Inci> entities) {
        return entities.stream().map(InciMapper::toResponse).toList();
    }

    public static Inci updateEntity(Inci entity, UpdateInciRequest request) {
        request.name().ifPresent(name -> entity.setName(name.toUpperCase()));
        request.annexReference().ifPresent(entity::setAnnexReference);
        request.usMonograph().ifPresent(entity::setUsMonograph);
        request.euInventorySource().ifPresent(entity::setEuInventorySource);
        request.usInventorySource().ifPresent(entity::setUsInventorySource);
        request.comment().ifPresent(entity::setComment);
        return entity;
    }
}
